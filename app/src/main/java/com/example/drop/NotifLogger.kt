package com.example.drop

import android.app.Notification
import android.app.NotificationManager
import android.graphics.drawable.BitmapDrawable
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

private const val TAG = "DropTest"

// One drop as the drop sees it. "key" is a unique id for it, so we can tell when the same one
// is updated or removed. alertId = which alert it is (see Alerts.kt). value = the live number
// or name for the pill, like "85%" (empty = use the alert's sample).
data class Note(
    val key: String,
    val app: String,
    val title: String,
    val message: String,
    val alertId: String = NOTIFICATIONS,
    val value: String = ""
)

// The kinds of news that reach the drop.
sealed interface DropEvent {
    data class Posted(val note: Note) : DropEvent     // a notification or alert arrived (or changed)
    data class Removed(val key: String) : DropEvent   // it was cleared, or the thing it was about ended
    object DismissTop : DropEvent                     // the Dismiss button in the Drop app
    object TapOutside : DropEvent                     // a tap outside the drop's window
    data class ReplyClosed(val key: String, val sent: String?) : DropEvent   // the reply box closed (sent = what you sent, null = cancelled)
}

// The mailbox between the listener, the app screen and the drop.
object DropFeed {
    // If nothing is listening, the news is simply dropped.
    val events = MutableSharedFlow<DropEvent>(extraBufferCapacity = 32)

    // true while Android has the listener connected.
    val connected = MutableStateFlow(false)
}

class NotificationLogger : NotificationListenerService() {

    // The drop that floats over other apps. Lives as long as the listener is connected.
    private var overlay: DropOverlay? = null
    // Battery, Wi-Fi, Bluetooth and the rest. Also lives as long as the listener.
    private var systemAlerts: SystemAlerts? = null
    // What's playing (Spotify and other players). Also lives as long as the listener.
    private var mediaWatcher: MediaWatcher? = null

    override fun onListenerConnected() {
        DropFeed.connected.value = true
        Log.i(TAG, "CONNECTED: the listener has notification access and is running")
        DropSettings.load(this)
        Alerts.load(this)
        if (overlay == null) {
            overlay = DropOverlay(this).also { it.start() }
        }
        if (systemAlerts == null) {
            systemAlerts = SystemAlerts(this).also { it.start() }
        }
        if (mediaWatcher == null) {
            mediaWatcher = MediaWatcher(this).also { it.start() }
        }
        // The media watcher can ask for another look at the music apps' notifications.
        NowPlaying.rescanNotifications = {
            try {
                activeNotifications?.forEach { noteMediaArt(it) }
            } catch (e: Exception) {
                // Not connected right now.
            }
        }
    }

    override fun onListenerDisconnected() {
        DropFeed.connected.value = false
        Log.i(TAG, "DISCONNECTED: the listener lost access or was stopped")
        stopAll()
    }

    override fun onDestroy() {
        stopAll()
        super.onDestroy()
    }

    private fun stopAll() {
        NowPlaying.rescanNotifications = null
        mediaWatcher?.stop()
        mediaWatcher = null
        systemAlerts?.stop()
        systemAlerts = null
        overlay?.stop()
        overlay = null
    }

    // Runs every time any app posts (or updates) a notification.
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        // A music app's notification: keep its cover picture for the player.
        noteMediaArt(sbn)

        // A ringing alarm is "ongoing", so check for it before the filter skips it.
        if (isRingingAlarm(sbn)) {
            showAlarm(sbn, title, text)
            return
        }

        val reason = skipReason(sbn, title, text)
        if (reason != null) {
            // A chat already on the drop that updates quietly (like after you reply): keep it current.
            if (Chats.has(sbn.key)) Chats.read(this, sbn, appName(sbn.packageName))
            Log.i(TAG, "SKIPPED from ${sbn.packageName} because: $reason")
            return
        }

        val name = appName(sbn.packageName)
        val importance = importanceOf(sbn)
        DropSettings.noteApp(sbn.packageName, name, importance)
        // A message? Read the conversation for the chat card (Chats.kt).
        Chats.read(this, sbn, name)

        val note = Note(
            key = sbn.key,
            app = name,
            title = title,
            message = text
        )
        Log.i(TAG, "SHOWING from ${sbn.packageName} | title=\"$title\" | text=\"$text\"")
        DropFeed.events.tryEmit(DropEvent.Posted(note))
    }

    // Runs when a notification is swiped away, tapped, or cleared (here or on another device).
    // (For an alarm, that's when you stop or snooze it.)
    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // Just after you reply, some apps clear their notification: the drop keeps the chat
        // a moment so you can see your reply go out.
        if (Chats.justSent(sbn.key)) return
        Chats.remove(sbn.key)
        DropFeed.events.tryEmit(DropEvent.Removed(sbn.key))
    }

    // Android re-rates notifications, for example after you turn an app's Pop-up off.
    // Update the "Samsung banners" list from the notifications that are in the shade now.
    override fun onNotificationRankingUpdate(rankingMap: NotificationListenerService.RankingMap) {
        val known = DropSettings.seenApps.value.map { it.pkg }.toSet()
        if (known.isEmpty()) return
        val active = try {
            activeNotifications
        } catch (e: Exception) {
            null
        } ?: return
        val ranking = NotificationListenerService.Ranking()
        for (sbn in active) {
            if (sbn.packageName !in known || sbn.isOngoing) continue
            if ((sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) continue
            if (rankingMap.getRanking(sbn.key, ranking)) {
                DropSettings.updateApp(sbn.packageName, ranking.importance)
            }
        }
    }

    // Music apps' notifications carry their media session. Their big picture is the cover.
    private fun noteMediaArt(sbn: StatusBarNotification) {
        val n = sbn.notification
        if (!n.extras.containsKey(Notification.EXTRA_MEDIA_SESSION)) return
        val icon = n.getLargeIcon() ?: return
        try {
            val drawable = icon.loadDrawable(this) ?: return
            val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: drawable.toBitmap()
            val song = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            NowPlaying.noteNotificationArt(sbn.packageName, song, bitmap)
        } catch (e: Exception) {
            Log.i(TAG, "MEDIA: couldn't read the cover from ${sbn.packageName}'s notification: $e")
        }
    }

    // A clock app's alarm that is ringing right now: category "alarm" with a full-screen screen
    // (the one with Stop and Snooze). "Upcoming alarm" reminders don't have a full-screen screen.
    private fun isRingingAlarm(sbn: StatusBarNotification): Boolean {
        val n = sbn.notification
        return n.category == Notification.CATEGORY_ALARM && n.fullScreenIntent != null
    }

    private fun showAlarm(sbn: StatusBarNotification, title: String, text: String) {
        if (!DropSettings.enabled.value || !Alerts.isOn("alarm")) {
            Log.i(TAG, "SKIPPED alarm from ${sbn.packageName} because: Alarm ringing is off (or Drop is paused)")
            return
        }
        val line = listOf(title, text).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Alarm ringing" }
        Log.i(TAG, "ALERT alarm | $line")
        DropFeed.events.tryEmit(
            DropEvent.Posted(
                Note(
                    key = sbn.key,   // the same key as the notification, so stopping the alarm removes it
                    app = appName(sbn.packageName),
                    title = "Alarm ringing",
                    message = line,
                    alertId = "alarm",
                    value = title.ifBlank { "Alarm" }
                )
            )
        )
    }

    // The filter. Returns why a notification should be skipped, or null to show it.
    private fun skipReason(sbn: StatusBarNotification, title: String, text: String): String? {
        val flags = sbn.notification.flags
        val importance = importanceOf(sbn)
        return when {
            sbn.isOngoing -> "ongoing"
            sbn.packageName == "com.android.systemui" -> "system UI"
            sbn.packageName == packageName -> "it's from Drop itself"
            (flags and Notification.FLAG_GROUP_SUMMARY) != 0 -> "group summary"
            title.isBlank() && text.isBlank() -> "no title or text"
            DropSettings.skipSilent.value && importance >= 0 &&
                    importance < NotificationManager.IMPORTANCE_DEFAULT -> "silent"
            !DropSettings.enabled.value -> "Drop is paused (switched off in the app)"
            !Alerts.isOn(NOTIFICATIONS) -> "Notifications is switched off on Drop's Home tab"
            else -> null
        }
    }

    // How loudly Android was told to show this notification. -1 means "couldn't tell".
    private fun importanceOf(sbn: StatusBarNotification): Int {
        val ranking = NotificationListenerService.Ranking()
        return if (currentRanking?.getRanking(sbn.key, ranking) == true) ranking.importance else -1
    }

    // Turns "com.discord" into "Discord" using the app's real name.
    private fun appName(pkg: String): String = try {
        val info = packageManager.getApplicationInfo(pkg, 0)
        packageManager.getApplicationLabel(info).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
}
