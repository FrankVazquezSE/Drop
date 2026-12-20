package com.example.drop

import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// ---- TUNING KNOBS ----
private const val LYRICS_TIMEOUT_MS = 8000      // give up on the lyrics site after this long
private const val LYRICS_SITE = "https://lrclib.net/api"

private const val LYRICS_TAG = "DropTest"

// One line of a song. time = when it's sung (milliseconds), or -1 if the lyrics aren't timed.
class LyricLine(val time: Long, val text: String)

// What the lyrics panel shows.
sealed interface LyricsState {
    object Idle : LyricsState                 // nothing asked for yet
    object Off : LyricsState                  // the Lyrics switch is off
    object Loading : LyricsState              // asking lrclib.net
    object Missing : LyricsState              // the site doesn't have this song
    object Failed : LyricsState               // no internet, or the site didn't answer
    class Found(val lines: List<LyricLine>, val synced: Boolean) : LyricsState
}

object Lyrics {
    val state = MutableStateFlow<LyricsState>(LyricsState.Idle)

    private val main = Handler(Looper.getMainLooper())
    private val cache = HashMap<String, LyricsState>()   // only touched on the main thread
    private var forSong = ""

    // Asks for this song's lyrics, unless we already have them (or are already asking).
    fun request(track: Track) {
        if (!DropSettings.lyrics.value) {
            forSong = ""
            state.value = LyricsState.Off
            return
        }
        val id = track.id
        if (id == forSong && state.value !is LyricsState.Failed) return
        forSong = id
        cache[id]?.let {
            state.value = it
            return
        }
        state.value = LyricsState.Loading
        Log.i(LYRICS_TAG, "LYRICS: asking lrclib.net for \"${track.title}\" by ${track.artist}")
        Thread {
            val result: LyricsState = try {
                fetch(track)
            } catch (e: Exception) {
                Log.i(LYRICS_TAG, "LYRICS: couldn't reach lrclib.net: $e")
                LyricsState.Failed
            }
            main.post {
                if (result !is LyricsState.Failed) cache[id] = result
                if (forSong == id) state.value = result
                Log.i(
                    LYRICS_TAG, "LYRICS: " + when (result) {
                        is LyricsState.Found -> "${result.lines.size} lines" + if (result.synced) ", timed" else ", not timed"
                        LyricsState.Missing -> "not found"
                        else -> "failed"
                    }
                )
            }
        }.start()
    }

    // Which line is being sung at this moment (index into lines), or -1 before the first.
    // Lyrics without times move along evenly with the song.
    fun currentLine(found: LyricsState.Found, positionMs: Long, durationMs: Long): Int {
        val lines = found.lines
        if (lines.isEmpty()) return -1
        if (!found.synced) {
            if (durationMs <= 0) return 0
            return ((positionMs.toFloat() / durationMs) * lines.size).toInt().coerceIn(0, lines.lastIndex)
        }
        var index = -1
        for (i in lines.indices) {
            if (lines[i].time <= positionMs) index = i else break
        }
        return index
    }

    // ---- Talking to lrclib.net (runs in the background) ----

    private fun fetch(t: Track): LyricsState {
        if (t.title.isBlank()) return LyricsState.Missing
        // 1. The exact song (name, artist, album and length must match).
        val exact = buildString {
            append("$LYRICS_SITE/get?track_name=").append(enc(t.title))
            append("&artist_name=").append(enc(t.artist))
            if (t.album.isNotBlank()) append("&album_name=").append(enc(t.album))
            if (t.duration > 0) append("&duration=").append(t.duration / 1000)
        }
        get(exact)?.let { body -> parse(JSONObject(body))?.let { return it } }

        // 2. Otherwise search by name and artist, and take the closest one with lyrics.
        val search = "$LYRICS_SITE/search?track_name=${enc(t.title)}&artist_name=${enc(t.artist)}"
        val body = get(search) ?: return LyricsState.Missing
        val list = JSONArray(body)
        val seconds = t.duration / 1000.0
        var best: LyricsState.Found? = null
        var bestScore = Double.MAX_VALUE
        for (i in 0 until list.length()) {
            val item = list.optJSONObject(i) ?: continue
            val found = parse(item) ?: continue
            // Prefer timed lyrics, then the closest length.
            val gap = if (seconds > 0) kotlin.math.abs(item.optDouble("duration", 0.0) - seconds) else 0.0
            val score = gap + if (found.synced) 0.0 else 1000.0
            if (score < bestScore) {
                bestScore = score
                best = found
            }
        }
        return best ?: LyricsState.Missing
    }

    private fun get(address: String): String? {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = LYRICS_TIMEOUT_MS
        connection.readTimeout = LYRICS_TIMEOUT_MS
        // lrclib.net asks apps to say who they are.
        connection.setRequestProperty("User-Agent", "Drop (Android notification app)")
        try {
            val code = connection.responseCode
            if (code == 404) return null
            if (code !in 200..299) throw IOException("lrclib.net answered $code")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    // One song from the site -> its lines, or null if it has no lyrics.
    private fun parse(o: JSONObject): LyricsState.Found? {
        if (o.optBoolean("instrumental", false)) {
            return LyricsState.Found(listOf(LyricLine(-1, "♪  Instrumental  ♪")), synced = false)
        }
        val synced = text(o, "syncedLyrics")
        if (synced.isNotBlank()) {
            val lines = parseTimed(synced)
            if (lines.isNotEmpty()) return LyricsState.Found(lines, synced = true)
        }
        val plain = text(o, "plainLyrics")
        if (plain.isNotBlank()) {
            val lines = plain.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { LyricLine(-1, it) }
            if (lines.isNotEmpty()) return LyricsState.Found(lines, synced = false)
        }
        return null
    }

    // "[01:23.45] some words" -> a line at 83450 ms. A line can have more than one time.
    private val timeTag = Regex("""\[(\d+):(\d+(?:\.\d+)?)]""")

    private fun parseTimed(lrc: String): List<LyricLine> {
        val out = ArrayList<LyricLine>()
        for (raw in lrc.lines()) {
            val tags = timeTag.findAll(raw).toList()
            if (tags.isEmpty()) continue
            val words = raw.substring(tags.last().range.last + 1).trim()
            for (tag in tags) {
                val minutes = tag.groupValues[1].toLongOrNull() ?: continue
                val secs = tag.groupValues[2].toDoubleOrNull() ?: continue
                // An empty timed line is a pause in the singing: show a little note there.
                out.add(LyricLine(minutes * 60_000 + (secs * 1000).toLong(), words.ifEmpty { "♪" }))
            }
        }
        return out.sortedBy { it.time }
    }

    // A text field that may be missing or null in the site's answer.
    private fun text(o: JSONObject, key: String): String =
        if (!o.has(key) || o.isNull(key)) "" else o.optString(key, "")

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")
}
