package com.example.drop

import android.content.ComponentName
import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.Rating
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import java.net.HttpURLConnection
import java.net.URL

// ---- TUNING KNOBS ----
private const val PAUSED_HIDE_SECONDS = 2    // paused (or stopped) this long: the drop goes away.
// A short wait, so skipping to the next song doesn't flicker it.
private const val ART_SIZE = 256             // cover art is shrunk to this many pixels (saves memory)

private const val MEDIA_TAG = "DropTest"

// Repeat: off, the whole playlist, or this one song again and again.
const val REPEAT_OFF = 0
const val REPEAT_ALL = 1
const val REPEAT_ONE = 2

// Words that give away what an app's own button does (matched in its name or its id).
private val LIKE_WORDS = listOf("like", "heart", "favorite", "favourite", "collection", "save", "library", "thumbs_up", "thumb up")
private val UNLIKE_WORDS = listOf("remove", "unlike", "unsave", "un-like", "undo", "saved", "liked")
private val SHUFFLE_WORDS = listOf("shuffle")
private val REPEAT_WORDS = listOf("repeat", "loop")

// The commands most music apps understand for shuffle and repeat (from Android's media library).
private const val COMPAT_SHUFFLE = "android.support.v4.media.session.action.SET_SHUFFLE_MODE"
private const val COMPAT_SHUFFLE_ARG = "android.support.v4.media.session.action.ARGUMENT_SHUFFLE_MODE"
private const val COMPAT_REPEAT = "android.support.v4.media.session.action.SET_REPEAT_MODE"
private const val COMPAT_REPEAT_ARG = "android.support.v4.media.session.action.ARGUMENT_REPEAT_MODE"

// One song (or video, or podcast) that's playing or paused.
data class Track(
    val title: String,
    val artist: String,
    val album: String,
    val app: String,           // "Spotify"
    val pkg: String,           // "com.spotify.music"
    val art: ImageBitmap?,     // cover art, if we found one
    val artFromNotification: Boolean,  // the art came from the app's notification (it may update)
    val playing: Boolean,
    val position: Long,        // where it was (milliseconds) at the moment "positionAt"
    val positionAt: Long,      // SystemClock.elapsedRealtime() when that was measured
    val speed: Float,          // 1 = normal speed
    val duration: Long         // song length in milliseconds (0 = unknown)
) {
    // Where the song is now, counting on from the last report while it plays.
    fun positionNow(now: Long = SystemClock.elapsedRealtime()): Long {
        if (!playing) return position
        val p = position + ((now - positionAt) * speed).toLong()
        return if (duration > 0) p.coerceIn(0, duration) else p.coerceAtLeast(0)
    }

    // The same song? (Used for cover art and lyrics.)
    val id: String get() = "$pkg|$title|$artist"
}

// What's playing right now, and the buttons, for the drop and the app.
object NowPlaying {
    val track = MutableStateFlow<Track?>(null)
    var controller: MediaController? = null

    // The heart, shuffle and repeat as the drop shows them.
    val liked = MutableStateFlow(false)
    val shuffle = MutableStateFlow(false)
    val repeat = MutableStateFlow(REPEAT_OFF)

    // Cover art from music apps' notifications, by app (some apps only put it there).
    // Each picture is kept with the song title the notification showed, so a picture from the
    // song before is never put on the next one.
    private val notificationArt = HashMap<String, Pair<String, ImageBitmap>>()
    // Set by the listener: looks at the music app's notification again (after a quick skip,
    // the new song's picture is sometimes already there before Drop asks).
    var rescanNotifications: (() -> Unit)? = null

    fun playPause() {
        val c = controller ?: return
        if (c.playbackState?.state == PlaybackState.STATE_PLAYING) {
            c.transportControls.pause()
        } else {
            c.transportControls.play()
        }
    }

    fun next() {
        controller?.transportControls?.skipToNext()
    }

    fun previous() {
        controller?.transportControls?.skipToPrevious()
    }

    // Opens the music app (its "now playing" screen if it has one), like tapping its notification.
    fun openApp(context: Context) {
        val c = controller ?: return
        val session = c.sessionActivity
        if (session != null) {
            try {
                if (Build.VERSION.SDK_INT >= 34) {
                    // Android 14+ asks the sender to say it's fine to open an app from here.
                    val options = android.app.ActivityOptions.makeBasic()
                        .setPendingIntentBackgroundActivityStartMode(
                            android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                        )
                    session.send(context, 0, null, null, null, null, options.toBundle())
                } else {
                    session.send()
                }
                return
            } catch (e: Exception) {
                Log.i(MEDIA_TAG, "MEDIA: couldn't open the player screen, opening the app instead: $e")
            }
        }
        val launch = context.packageManager.getLaunchIntentForPackage(c.packageName) ?: return
        try {
            context.startActivity(launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Log.i(MEDIA_TAG, "MEDIA: couldn't open ${c.packageName}: $e")
        }
    }

    // Jumps to a spot in the song (milliseconds). The bar moves straight away.
    fun seekTo(ms: Long) {
        val c = controller ?: return
        c.transportControls.seekTo(ms)
        val t = track.value ?: return
        track.value = t.copy(position = ms, positionAt = SystemClock.elapsedRealtime())
    }

    fun toggleLike() {
        val c = controller ?: return
        val want = !liked.value
        val action = findAction(c, LIKE_WORDS)
        when {
            action != null -> {
                c.transportControls.sendCustomAction(action.action, action.extras ?: Bundle())
                Log.i(MEDIA_TAG, "MEDIA: pressed the app's own button \"${action.name}\" for like")
            }
            c.ratingType == Rating.RATING_HEART -> {
                c.transportControls.setRating(Rating.newHeartRating(want))
                Log.i(MEDIA_TAG, "MEDIA: like = $want (heart rating)")
            }
            c.ratingType == Rating.RATING_THUMB_UP_DOWN -> {
                c.transportControls.setRating(
                    if (want) Rating.newThumbRating(true) else Rating.newUnratedRating(Rating.RATING_THUMB_UP_DOWN)
                )
                Log.i(MEDIA_TAG, "MEDIA: like = $want (thumbs)")
            }
            else -> {
                c.transportControls.setRating(Rating.newHeartRating(want))
                Log.i(MEDIA_TAG, "MEDIA: like = $want (no like button found, tried a heart rating)")
            }
        }
        liked.value = want
    }

    fun toggleShuffle() {
        val c = controller ?: return
        val want = !shuffle.value
        val action = findAction(c, SHUFFLE_WORDS)
        if (action != null) {
            c.transportControls.sendCustomAction(action.action, action.extras ?: Bundle())
            Log.i(MEDIA_TAG, "MEDIA: pressed the app's own button \"${action.name}\" for shuffle")
        } else {
            // 0 = no shuffle, 1 = shuffle everything
            c.transportControls.sendCustomAction(COMPAT_SHUFFLE, Bundle().apply { putInt(COMPAT_SHUFFLE_ARG, if (want) 1 else 0) })
            Log.i(MEDIA_TAG, "MEDIA: shuffle = $want")
        }
        shuffle.value = want
    }

    // Off -> repeat the playlist -> repeat this song -> off.
    fun cycleRepeat() {
        val c = controller ?: return
        val want = when (repeat.value) {
            REPEAT_OFF -> REPEAT_ALL
            REPEAT_ALL -> REPEAT_ONE
            else -> REPEAT_OFF
        }
        val action = findAction(c, REPEAT_WORDS)
        if (action != null) {
            c.transportControls.sendCustomAction(action.action, action.extras ?: Bundle())
            Log.i(MEDIA_TAG, "MEDIA: pressed the app's own button \"${action.name}\" for repeat")
        } else {
            // The media library counts 0 = off, 1 = this song, 2 = everything.
            val mode = when (want) {
                REPEAT_ONE -> 1
                REPEAT_ALL -> 2
                else -> 0
            }
            c.transportControls.sendCustomAction(COMPAT_REPEAT, Bundle().apply { putInt(COMPAT_REPEAT_ARG, mode) })
            Log.i(MEDIA_TAG, "MEDIA: repeat mode = $want")
        }
        repeat.value = want
    }

    // Called by the listener when a music app's notification shows a picture.
    fun noteNotificationArt(pkg: String, songTitle: String, bitmap: Bitmap) {
        // (Every time: when you skip, the app first shows the new title with the OLD picture,
        // then updates the picture a moment later under the same title. Before, that second
        // update was skipped as "nothing new", so the old or missing cover stuck.)
        val art = shrinkArt(bitmap)
        if (art == null) {
            Log.i(MEDIA_TAG, "MEDIA: the notification's picture couldn't be used (${bitmap.width} x ${bitmap.height})")
            return
        }
        notificationArt[pkg] = songTitle to art
        val t = track.value
        when {
            t == null -> Log.i(MEDIA_TAG, "MEDIA: cover kept for later (nothing playing yet)")
            t.pkg != pkg -> Log.i(MEDIA_TAG, "MEDIA: cover kept for $pkg (the drop is following ${t.pkg})")
            !sameTitle(songTitle, t.title) ->
                Log.i(MEDIA_TAG, "MEDIA: cover for \"$songTitle\" kept, but \"${t.title}\" is playing")
            t.art == null || t.artFromNotification -> {
                val first = t.art == null
                track.value = t.copy(art = art, artFromNotification = true)
                if (first) Log.i(MEDIA_TAG, "MEDIA: cover added to \"${t.title}\"")
            }
            else -> {}   // the song's own info has a cover: that one wins
        }
    }

    // The notification's picture for this song, if it's for this song.
    fun notificationArtFor(pkg: String, songTitle: String): ImageBitmap? {
        val kept = notificationArt[pkg] ?: return null
        return if (sameTitle(kept.first, songTitle)) kept.second else null
    }

    // Notification titles can be the song title, or blank on some apps (then anything goes).
    private fun sameTitle(a: String, b: String): Boolean =
        a.isBlank() || b.isBlank() || a.trim().equals(b.trim(), ignoreCase = true)

    // The app's own button whose name or id has one of these words in it.
    private fun findAction(c: MediaController, words: List<String>): PlaybackState.CustomAction? =
        c.playbackState?.customActions?.firstOrNull { a ->
            val text = (a.action + " " + a.name).lowercase()
            words.any { it in text }
        }

    // Reads the heart from the app's buttons, if it gives it away:
    // a button called "Remove from Liked Songs" means the song is liked.
    fun likedFromApp(c: MediaController): Boolean? {
        val a = findAction(c, LIKE_WORDS) ?: return null
        val name = a.name.toString().lowercase()
        return UNLIKE_WORDS.any { it in name } && !name.startsWith("add") && !name.startsWith("save")
    }
}

// Shrinks a picture to ART_SIZE, cut to a square from its middle.
fun shrinkArt(b: Bitmap): ImageBitmap? = try {
    // Some phones hand over "hardware" pictures that can't be resized directly.
    val soft = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && b.config == Bitmap.Config.HARDWARE) {
        b.copy(Bitmap.Config.ARGB_8888, false)
    } else b
    val side = minOf(soft.width, soft.height)
    val square = if (soft.width != soft.height) {
        Bitmap.createBitmap(soft, (soft.width - side) / 2, (soft.height - side) / 2, side, side)
    } else soft
    Bitmap.createScaledBitmap(square, ART_SIZE, ART_SIZE, true).asImageBitmap()
} catch (e: Exception) {
    Log.i(MEDIA_TAG, "MEDIA: couldn't shrink the cover art: $e")
    null
}

class MediaWatcher(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var lastRescanAt = 0L
    private val component = ComponentName(context, NotificationLogger::class.java)
    private var manager: MediaSessionManager? = null
    private var current: MediaController? = null
    // The last song we sent to the drop, so pausing or seeking doesn't send it again.
    private var lastSent = ""
    // The song whose buttons we last wrote to Logcat, and whose picture we're fetching.
    private var lastLogged = ""
    private var artLoadingFor = ""

    private val sessionsChanged = MediaSessionManager.OnActiveSessionsChangedListener { list ->
        pick(list.orEmpty())
    }

    private val callback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = update()
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            // Another player started? Follow whichever one is playing.
            if (state?.state == PlaybackState.STATE_PLAYING) update() else pick(sessions())
        }
        override fun onSessionDestroyed() = pick(sessions())
    }

    // Looks at the music app's notification again, if the song still has no picture.
    private val rescan = Runnable {
        if (NowPlaying.track.value?.art == null) NowPlaying.rescanNotifications?.invoke()
    }

    // Paused long enough: take the drop away.
    private val hideWhenPaused = Runnable {
        DropFeed.events.tryEmit(DropEvent.Removed(MEDIA_KEY))
        lastSent = ""
    }

    fun start() {
        val m = context.getSystemService(MediaSessionManager::class.java) ?: return
        manager = m
        try {
            m.addOnActiveSessionsChangedListener(sessionsChanged, component, handler)
            pick(sessions())
            Log.i(MEDIA_TAG, "MEDIA: watching what's playing")
        } catch (e: SecurityException) {
            Log.i(MEDIA_TAG, "MEDIA: not allowed to see media sessions (is Notification access on?): $e")
        }
    }

    fun stop() {
        try {
            manager?.removeOnActiveSessionsChangedListener(sessionsChanged)
        } catch (e: Exception) {
            // Already gone.
        }
        current?.unregisterCallback(callback)
        current = null
        handler.removeCallbacks(hideWhenPaused)
        NowPlaying.controller = null
        NowPlaying.track.value = null
    }

    private fun sessions(): List<MediaController> = try {
        manager?.getActiveSessions(component).orEmpty()
    } catch (e: SecurityException) {
        emptyList()
    }

    // Follows the player that's playing (or the most recent one if none is).
    // STEP 24: sticks with the app it follows while that one has a song, and only moves to
    // another app that's actually playing a song.
    private fun pick(list: List<MediaController>) {
        val stay = list.firstOrNull { it.sessionToken == current?.sessionToken }
        val best = stay?.takeIf { isPlaying(it) && hasSong(it) }          // still playing: stay
            ?: list.firstOrNull { isPlaying(it) && hasSong(it) }          // another app playing a song
            ?: stay?.takeIf { hasSong(it) }                               // paused for a moment: stay
            ?: list.firstOrNull { isPlaying(it) }
            ?: stay
            ?: list.firstOrNull { hasSong(it) }
            ?: list.firstOrNull()
        if (best?.sessionToken != current?.sessionToken) {
            Log.i(
                MEDIA_TAG,
                "MEDIA: following ${best?.packageName ?: "nothing"} (was ${current?.packageName ?: "nothing"}), " +
                        "apps with media: ${list.joinToString { it.packageName }.ifBlank { "none" }}"
            )
            current?.unregisterCallback(callback)
            current = best
            best?.registerCallback(callback, handler)
            // A different app: its shuffle and repeat start as off on the drop.
            NowPlaying.shuffle.value = false
            NowPlaying.repeat.value = REPEAT_OFF
        }
        update()
    }

    private fun isPlaying(c: MediaController): Boolean =
        c.playbackState?.state == PlaybackState.STATE_PLAYING

    private fun hasSong(c: MediaController): Boolean {
        val m = c.metadata ?: return false
        val title = m.getString(MediaMetadata.METADATA_KEY_TITLE) ?: m.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        return !title.isNullOrBlank()
    }

    private fun update() {
        val c = current
        val meta = c?.metadata
        // STEP 24: an app with no song info: wait like a pause, instead of taking the pill away at once.
        if (c != null && meta == null) {
            NowPlaying.track.value = NowPlaying.track.value?.copy(playing = false)
            handler.removeCallbacks(hideWhenPaused)
            handler.postDelayed(hideWhenPaused, PAUSED_HIDE_SECONDS * 1000L)
            Log.i(MEDIA_TAG, "MEDIA: ${c.packageName} has no song info, the pill goes in $PAUSED_HIDE_SECONDS s unless music plays")
            return
        }
        if (c == null || meta == null) {
            NowPlaying.controller = null
            NowPlaying.track.value = null
            handler.removeCallbacks(hideWhenPaused)
            DropFeed.events.tryEmit(DropEvent.Removed(MEDIA_KEY))
            lastSent = ""
            return
        }
        val state = c.playbackState
        val playing = state?.state == PlaybackState.STATE_PLAYING
        // About to play: show the drop now instead of waiting for the music to actually start.
        val starting = state?.state in listOf(
            PlaybackState.STATE_BUFFERING, PlaybackState.STATE_CONNECTING,
            PlaybackState.STATE_SKIPPING_TO_NEXT, PlaybackState.STATE_SKIPPING_TO_PREVIOUS,
            PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM
        )
        val title = meta.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE) ?: ""
        val artist = meta.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE) ?: ""
        val album = meta.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        val pkg = c.packageName
        val old = NowPlaying.track.value
        val sameSong = old != null && old.pkg == pkg && old.title == title && old.artist == artist

        // Cover art, read fresh on EVERY update: the music app often sends the song's name first
        // and its picture a moment later, under the same song. Before, the first (empty or old)
        // picture was kept for the whole song. Only when nothing new comes, the last one stays.
        var art: ImageBitmap? = bitmapArt(meta)
        var fromNotification = false
        if (art == null) {
            art = NowPlaying.notificationArtFor(pkg, title)
            fromNotification = art != null
        }
        if (art == null && sameSong && old != null && old.art != null) {
            art = old.art
            fromNotification = old.artFromNotification
        }

        val track = Track(
            title = title,
            artist = artist,
            album = album,
            app = appName(pkg),
            pkg = pkg,
            art = art,
            artFromNotification = fromNotification,
            playing = playing,
            position = state?.position ?: 0L,
            positionAt = state?.lastPositionUpdateTime?.takeIf { it > 0 } ?: SystemClock.elapsedRealtime(),
            speed = state?.playbackSpeed?.takeIf { it > 0f } ?: 1f,
            duration = meta.getLong(MediaMetadata.METADATA_KEY_DURATION)
        )
        NowPlaying.controller = c
        NowPlaying.track.value = track

        // The heart: from the song's rating, or from the app's like button's name.
        val rating = meta.getRating(MediaMetadata.METADATA_KEY_USER_RATING)
        val likedNow = when {
            rating != null && rating.isRated && rating.ratingStyle == Rating.RATING_HEART -> rating.hasHeart()
            rating != null && rating.isRated && rating.ratingStyle == Rating.RATING_THUMB_UP_DOWN -> rating.isThumbUp
            else -> NowPlaying.likedFromApp(c)
        }
        if (likedNow != null) {
            NowPlaying.liked.value = likedNow
        } else if (!sameSong) {
            NowPlaying.liked.value = false
        }

        // No picture inside the song's info? Try its address instead (in the background).
        if (track.art == null || track.artFromNotification) loadArtFromAddress(meta, track)
        // A new song with no picture yet: look at the music app's notification now, and again
        // in a moment (after a quick skip, the app updates its notification a little later).
        // Still no picture on a later update of the same song: look again too.
        val now = SystemClock.elapsedRealtime()
        if (track.art == null && (!sameSong || now - lastRescanAt > 3000)) {
            lastRescanAt = now
            NowPlaying.rescanNotifications?.invoke()
            handler.removeCallbacks(rescan)
            handler.postDelayed(rescan, 700)
            handler.postDelayed(rescan, 2000)
        }

        if (track.id != lastLogged) {
            lastLogged = track.id
            val buttons = state?.customActions.orEmpty().joinToString { "${it.action} = \"${it.name}\"" }
            Log.i(MEDIA_TAG, "MEDIA buttons from ${track.app}: ${buttons.ifBlank { "(none)" }}; rating type ${c.ratingType}")
            val hasBitmap = listOf(
                MediaMetadata.METADATA_KEY_ALBUM_ART, MediaMetadata.METADATA_KEY_ART, MediaMetadata.METADATA_KEY_DISPLAY_ICON
            ).any { meta.getBitmap(it) != null }
            val address = meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
                ?: meta.getString(MediaMetadata.METADATA_KEY_ART_URI)
                ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
            Log.i(
                MEDIA_TAG,
                "MEDIA cover: picture in song info ${if (hasBitmap) "yes" else "no"}, " +
                        "address ${address ?: "none"}, " +
                        "from notification ${if (NowPlaying.notificationArtFor(pkg, title) != null) "yes" else "no"}"
            )
        }

        if (playing || starting) {
            handler.removeCallbacks(hideWhenPaused)
            // A new song, or playing again after a pause: drop it.
            if (track.id != lastSent) {
                lastSent = track.id
                send(track)
            }
        } else {
            handler.removeCallbacks(hideWhenPaused)
            handler.postDelayed(hideWhenPaused, PAUSED_HIDE_SECONDS * 1000L)
            Log.i(MEDIA_TAG, "MEDIA: paused (state ${state?.state}), the pill goes in $PAUSED_HIDE_SECONDS s unless it plays again")
        }
    }

    private fun send(track: Track) {
        if (track.title.isBlank()) return
        if (!DropSettings.enabled.value || !Alerts.isOn(MEDIA)) {
            Log.i(MEDIA_TAG, "MEDIA skipped: Media & music is off (or Drop is paused)")
            return
        }
        val line = listOf(track.artist, track.app).filter { it.isNotBlank() }.joinToString(" · ")
        Log.i(MEDIA_TAG, "MEDIA | ${track.title} | $line | cover: ${if (track.art != null) "yes" else "not yet"}")
        DropFeed.events.tryEmit(
            DropEvent.Posted(
                Note(MEDIA_KEY, track.app, track.title, line, alertId = MEDIA, value = track.app)
            )
        )
    }

    // The picture inside the song's info.
    private fun bitmapArt(meta: MediaMetadata): ImageBitmap? {
        val bitmap = meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
            ?: return null
        return shrinkArt(bitmap)
    }

    // The picture's address (a file in the app, or a web address). Loaded off the main thread,
    // then added to the song if it's still playing.
    private fun loadArtFromAddress(meta: MediaMetadata, track: Track) {
        val address = meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
            ?: meta.getString(MediaMetadata.METADATA_KEY_ART_URI)
            ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
            ?: return
        if (artLoadingFor == track.id) return
        artLoadingFor = track.id
        val resolver = context.contentResolver
        Thread {
            val bitmap = try {
                val uri = Uri.parse(address)
                when (uri.scheme) {
                    "http", "https" -> {
                        val connection = URL(address).openConnection() as HttpURLConnection
                        connection.connectTimeout = 6000
                        connection.readTimeout = 6000
                        try {
                            connection.inputStream.use { BitmapFactory.decodeStream(it) }
                        } finally {
                            connection.disconnect()
                        }
                    }
                    ContentResolver.SCHEME_CONTENT, ContentResolver.SCHEME_ANDROID_RESOURCE, ContentResolver.SCHEME_FILE ->
                        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    else -> null
                }
            } catch (e: Exception) {
                Log.i(MEDIA_TAG, "MEDIA: couldn't load the cover from its address: $e")
                null
            }
            val art = bitmap?.let { shrinkArt(it) }
            handler.post {
                val now = NowPlaying.track.value
                if (art != null && now != null && now.id == track.id && (now.art == null || now.artFromNotification)) {
                    NowPlaying.track.value = now.copy(art = art, artFromNotification = false)
                    Log.i(MEDIA_TAG, "MEDIA: cover loaded from its address")
                }
            }
        }.start()
    }

    private fun appName(pkg: String): String = try {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    } catch (e: Exception) {
        pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
}

// The key the media drop uses, so a new song replaces the old one instead of stacking.
const val MEDIA_KEY = "sys-media"
