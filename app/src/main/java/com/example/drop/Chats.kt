package com.example.drop

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// ---- TUNING KNOBS ----
private const val CHAT_KEEP_LINES = 20          // how many messages Drop remembers per conversation (the newest)
private const val CHAT_KEEP_CHATS = 40          // how many conversations Drop remembers
private const val SAME_MESSAGE_MS = 120_000L    // the same text from the same person this close together counts as one message
private const val AVATAR_SIZE = 128             // sharpness of the sender's photo (pixels)
private const val JUST_SENT_MS = 10_000L        // after you reply, the chat stays this long even if the app clears its notification

private const val CHAT_TAG = "DropTest"

// One message in a chat.
data class ChatLine(
    val text: String,
    val time: Long,        // when it was sent (milliseconds, like System.currentTimeMillis())
    val sender: String,    // who sent it ("" for you)
    val fromMe: Boolean
)

// A chat, as the drop shows it.
data class Chat(
    val key: String,          // the notification's key (the same as the drop's Note.key)
    val pkg: String,
    val app: String,          // "Messages", "Discord", ...
    val title: String,        // the person, or the group's name
    val avatar: ImageBitmap?, // their photo (or the group's), if the app gave one
    val group: Boolean,       // a group chat: each message shows who sent it
    val lines: List<ChatLine>,
    val canReply: Boolean,
    val canMarkRead: Boolean
)

object Chats {
    // Every chat that's in the notification shade right now, by key.
    val all = MutableStateFlow<Map<String, Chat>>(emptyMap())
    // Replies you've sent that the app hasn't shown in its notification yet ("sending...").
    val pending = MutableStateFlow<Map<String, List<String>>>(emptyMap())

    // The notification's own buttons. (Kept here, not in Chat, so Chat can be compared.)
    private val replyActions = HashMap<String, Notification.Action>()
    private val readActions = HashMap<String, Notification.Action>()
    private val openIntents = HashMap<String, PendingIntent>()
    private val sentAt = HashMap<String, Long>()
    // Which conversation each notification is ("app|conversation").
    private val convoOf = HashMap<String, String>()

    // ---- The remembered history, by conversation ----
    private val history = LinkedHashMap<String, List<ChatLine>>()
    private var historyLoaded = false
    private var historyFile: File? = null

    private fun sameMessage(a: ChatLine, b: ChatLine) =
        a.fromMe == b.fromMe && a.text.trim() == b.text.trim() &&
                kotlin.math.abs(a.time - b.time) < SAME_MESSAGE_MS

    // What Drop remembered, plus anything new from the notification (no doubles), oldest first.
    private fun merge(old: List<ChatLine>, new: List<ChatLine>): List<ChatLine> {
        val out = ArrayList(old)
        for (line in new) {
            val i = out.indexOfFirst { sameMessage(it, line) }
            if (i >= 0) out[i] = line else out.add(line)   // the app's copy wins (right time)
        }
        out.sortBy { it.time }
        return out.takeLast(CHAT_KEEP_LINES)
    }

    private fun remember(context: Context, convo: String, lines: List<ChatLine>) {
        loadHistory(context)
        history.remove(convo)
        history[convo] = lines                       // newest conversation goes last
        while (history.size > CHAT_KEEP_CHATS) history.remove(history.keys.first())
        saveHistory()
    }

    private fun loadHistory(context: Context) {
        if (historyLoaded) return
        historyLoaded = true
        val file = File(context.filesDir, "chat_history.json")
        historyFile = file
        try {
            if (!file.exists()) return
            val root = JSONObject(file.readText())
            for (convo in root.keys()) {
                val arr = root.getJSONArray(convo)
                val lines = ArrayList<ChatLine>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    lines.add(ChatLine(o.getString("t"), o.getLong("w"), o.optString("s"), o.getBoolean("m")))
                }
                history[convo] = lines
            }
        } catch (e: Exception) {
            Log.i(CHAT_TAG, "CHAT: couldn't read the saved history: $e")
        }
    }

    private fun saveHistory() {
        val file = historyFile ?: return
        try {
            val root = JSONObject()
            for ((convo, lines) in history) {
                val arr = JSONArray()
                for (l in lines) {
                    arr.put(JSONObject().put("t", l.text).put("w", l.time).put("s", l.sender).put("m", l.fromMe))
                }
                root.put(convo, arr)
            }
            file.writeText(root.toString())
        } catch (e: Exception) {
            Log.i(CHAT_TAG, "CHAT: couldn't save the history: $e")
        }
    }

    fun has(key: String) = all.value.containsKey(key)

    // Reads a notification. Returns the chat, or null if it isn't a message.
    fun read(context: Context, sbn: StatusBarNotification, appName: String): Chat? {
        val n = sbn.notification
        val style = try {
            NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(n)
        } catch (e: Exception) {
            null
        }
        val reply = n.actions?.firstOrNull { a ->
            a.remoteInputs?.any { it.allowFreeFormInput } == true
        }
        val markRead = n.actions?.firstOrNull { a ->
            (Build.VERSION.SDK_INT >= 28 &&
                    a.semanticAction == Notification.Action.SEMANTIC_ACTION_MARK_AS_READ) ||
                    a.title?.toString()?.lowercase()?.contains("read") == true
        }
        val extras = n.extras
        val nTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val nText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        // Not a chat: no conversation inside, and nothing to reply with.
        if (style == null && reply == null) return null

        val lines = ArrayList<ChatLine>()
        var avatarIcon: androidx.core.graphics.drawable.IconCompat? = null
        var lastSender = ""
        if (style != null) {
            val me = style.user
            val messages = style.historicMessages + style.messages
            for (m in messages) {
                val text = m.text?.toString().orEmpty()
                if (text.isBlank()) continue
                val p = m.person
                val fromMe = p == null ||
                        (p.key != null && p.key == me.key) ||
                        (p.name != null && p.name.toString() == me.name?.toString())
                val sender = if (fromMe) "" else p?.name?.toString().orEmpty()
                lines.add(ChatLine(text, m.timestamp, sender, fromMe))
                if (!fromMe) {
                    lastSender = sender
                    p?.icon?.let { avatarIcon = it }
                }
            }
        }
        if (lines.isEmpty() && (nTitle.isNotBlank() || nText.isNotBlank())) {
            // An app without the conversation inside: the notification itself is the message.
            lines.add(ChatLine(nText.ifBlank { nTitle }, sbn.postTime, nTitle, false))
            lastSender = nTitle
        }
        if (lines.isEmpty()) return null
        lines.sortBy { it.time }

        val group = style?.isGroupConversation == true
        val title = (if (group) style?.conversationTitle?.toString() else null)
            ?.takeIf { it.isNotBlank() }
            ?: lastSender.ifBlank { nTitle }.ifBlank { appName }

        // The photo: the group's picture for a group, else the sender's own photo, else the
        // notification's big picture.
        val bitmap = try {
            val fromPerson = if (!group) avatarIcon?.loadDrawable(context) else null
            val drawable = fromPerson ?: n.getLargeIcon()?.loadDrawable(context)
            ?: avatarIcon?.loadDrawable(context)
            drawable?.let { (it as? BitmapDrawable)?.bitmap ?: it.toBitmap(AVATAR_SIZE, AVATAR_SIZE) }
        } catch (e: Exception) {
            Log.i(CHAT_TAG, "CHAT: couldn't load the photo from $appName: $e")
            null
        }
        val avatar = bitmap?.let {
            try {
                android.graphics.Bitmap.createScaledBitmap(it, AVATAR_SIZE, AVATAR_SIZE, true).asImageBitmap()
            } catch (e: Exception) {
                null
            }
        }

        // The conversation: the app's own id for it when it gives one, else its name.
        val convoName = (if (Build.VERSION.SDK_INT >= 29) n.shortcutId else null)
            ?.takeIf { it.isNotBlank() } ?: title
        val convo = sbn.packageName + "|" + convoName
        convoOf[sbn.key] = convo
        loadHistory(context)
        val seenBefore = history[convo].orEmpty()
        val merged = merge(seenBefore, lines)
        remember(context, convo, merged)

        val chat = Chat(
            key = sbn.key,
            pkg = sbn.packageName,
            app = appName,
            title = title,
            avatar = avatar,
            group = group,
            lines = merged,
            canReply = reply != null,
            canMarkRead = markRead != null
        )
        if (reply != null) replyActions[sbn.key] = reply else replyActions.remove(sbn.key)
        if (markRead != null) readActions[sbn.key] = markRead else readActions.remove(sbn.key)
        n.contentIntent?.let { openIntents[sbn.key] = it }
        all.value = all.value + (sbn.key to chat)

        // A reply you sent now shows in the app's own notification: it's no longer "sending".
        val waiting = pending.value[sbn.key]
        if (waiting != null) {
            val mine = merged.filter { it.fromMe }.map { it.text.trim() }.toSet()
            val left = waiting.filter { it.trim() !in mine }
            pending.value = if (left.isEmpty()) pending.value - sbn.key else pending.value + (sbn.key to left)
        }

        Log.i(
            CHAT_TAG,
            "CHAT from $appName | \"$title\" | ${lines.size} new + ${merged.size} remembered | photo: ${if (avatar != null) "yes" else "no"}" +
                    " | reply: ${if (reply != null) "yes" else "no"} | mark as read: ${if (markRead != null) "yes" else "no"}"
        )
        return chat
    }

    // The app cleared its notification. Just after you replied, the chat stays a moment longer
    // (some apps clear it when you reply), so the drop can still show what you sent.
    fun remove(key: String) {
        if (justSent(key)) return
        forget(key)
    }

    fun forget(key: String) {
        all.value = all.value - key
        pending.value = pending.value - key
        replyActions.remove(key)
        readActions.remove(key)
        openIntents.remove(key)
        sentAt.remove(key)
        convoOf.remove(key)
    }

    fun justSent(key: String): Boolean {
        val t = sentAt[key] ?: return false
        return SystemClock.elapsedRealtime() - t < JUST_SENT_MS
    }

    // Sends a reply through the notification's own Reply button.
    fun reply(context: Context, key: String, text: String): Boolean {
        val action = replyActions[key] ?: return false
        val inputs = action.remoteInputs ?: return false
        return try {
            val intent = Intent()
            val results = Bundle()
            for (input in inputs) results.putCharSequence(input.resultKey, text)
            RemoteInput.addResultsToIntent(inputs, intent, results)
            send(context, action.actionIntent, intent)
            sentAt[key] = SystemClock.elapsedRealtime()
            pending.value = pending.value + (key to (pending.value[key].orEmpty() + text))
            // Remember it, so it's in the history next time even if the app never shows it.
            convoOf[key]?.let { convo ->
                remember(context, convo, merge(history[convo].orEmpty(), listOf(ChatLine(text, System.currentTimeMillis(), "", true))))
            }
            Log.i(CHAT_TAG, "CHAT: reply sent")
            true
        } catch (e: Exception) {
            Log.i(CHAT_TAG, "CHAT: the app refused the reply: $e")
            false
        }
    }

    // Presses the notification's "Mark as read" button.
    fun markRead(context: Context, key: String): Boolean {
        val action = readActions[key] ?: return false
        return try {
            send(context, action.actionIntent, null)
            Log.i(CHAT_TAG, "CHAT: marked as read")
            true
        } catch (e: Exception) {
            Log.i(CHAT_TAG, "CHAT: couldn't mark as read: $e")
            false
        }
    }

    // Opens the chat in its app (what tapping the notification does).
    fun open(context: Context, key: String): Boolean {
        val pi = openIntents[key] ?: return false
        return try {
            send(context, pi, null)
            true
        } catch (e: Exception) {
            Log.i(CHAT_TAG, "CHAT: couldn't open the chat: $e")
            false
        }
    }

    private fun send(context: Context, pi: PendingIntent, fill: Intent?) {
        if (Build.VERSION.SDK_INT >= 34) {
            // Android 14+ asks the sender to say it's fine if this opens something.
            val options = android.app.ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(
                    android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                )
            pi.send(context, 0, fill, null, null, null, options.toBundle())
        } else {
            pi.send(context, 0, fill)
        }
    }
}
