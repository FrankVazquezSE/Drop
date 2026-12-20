package com.example.drop

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---- What "Expand" can be ----
const val EXPAND_NEVER = 0       // stays a small pill
const val EXPAND_ON_TAP = 1      // small pill, tap it to open the card
const val EXPAND_RIGHT_AWAY = 2  // opens straight into the card (like notifications today)

// "Close after" goes from 1 to this many seconds. One more step on the slider means "Never".
const val CLOSE_AFTER_MAX = 15

// The id of the alert for ordinary notifications (the drop you already have).
const val NOTIFICATIONS = "notifications"
// The id of the music alert.
const val MEDIA = "media"

// The colors you can pick on an alert's page.
val ACCENTS: List<Long> = listOf(
    0xFFFFFFFF, 0xFF8FD0FF, 0xFF7FA8FF, 0xFFB9A3FF, 0xFFFF9BD2,
    0xFFFF8A80, 0xFFFFAA6B, 0xFFFFD479, 0xFFC6F27A, 0xFF7CE0B5
)

// An extra number some alerts have, like "Warn below 20%" for Low battery.
class ExtraSetting(
    val label: String,   // on the alert's page
    val short: String,   // in the list, e.g. "below"
    val unit: String,
    val default: Int,
    val min: Int,
    val max: Int
)

// One kind of alert.
class AlertDef(
    val id: String,                 // its name in the saved settings (don't change it later)
    val title: String,
    val icons: List<ImageVector>,   // the icons you can choose from; the first is the default
    val word: String,               // a short word that can sit on the pill, e.g. "Charging"
    val value: String,              // a sample value for the preview, e.g. "85%"
    val line: String,               // sample text for the open card
    val on: Boolean = true,         // switched on to start with?
    val seconds: Int = 4,           // "Close after" to start with (0 = never)
    val expand: Int = EXPAND_ON_TAP,
    val accent: Long = 0xFF8FD0FF,
    val extra: ExtraSetting? = null,
    val around: Boolean = false,    // small pill around the camera (true) or hanging below (false)
    val left: String = "icon0",     // left side of the pill to start with
    val right: String = "value",    // right side of the pill to start with
    val extraSlots: List<String> = emptyList(),  // more choices for the sides, like "art"
    val closeOutside: Boolean = false,           // "Close on: Tap outside" to start with (STEP 20: off)
    val blurb: String? = null,      // replaces the timing under the name in the list
    val note: String? = null        // a remark at the top of its page
)

// A group of alerts in the list on Home.
class AlertGroup(val title: String, val icon: ImageVector, val alerts: List<AlertDef>)

// How you've set up one alert.
data class AlertStyle(
    val on: Boolean,
    val seconds: Int,           // 0 = stays until you close it
    val left: String,           // what sits left of the pill: "icon0", "icon1", ..., "value", "word", "none"
    val right: String,          // the same for the right
    val shape: Int,             // which DropShape the icon sits in
    val expand: Int,            // EXPAND_NEVER, EXPAND_ON_TAP or EXPAND_RIGHT_AWAY
    val closeTapOutside: Boolean,
    val closeSwipeUp: Boolean,
    val accent: Long,           // the color, as 0xAARRGGBB
    val extra: Int,             // the ExtraSetting's number, if the alert has one
    val around: Boolean         // small pill: around the camera (true) or hanging below it (false)
)

object Alerts {

    // ---- The groups on Home, in order ----
    val groups: List<AlertGroup> = listOf(
        AlertGroup(
            "Battery & power", Icons.Rounded.Bolt, listOf(
                AlertDef(
                    "charging_started", "Charging started",
                    listOf(Icons.Rounded.BatteryChargingFull, Icons.Rounded.Bolt, Icons.Rounded.Power),
                    word = "Charging", value = "85%", line = "Charging · 85%", accent = 0xFFC6F27A
                ),
                AlertDef(
                    "charging_stopped", "Charging stopped",
                    listOf(Icons.Rounded.PowerOff, Icons.Rounded.BatteryStd, Icons.Rounded.Power),
                    word = "Unplugged", value = "85%", line = "Unplugged at 85%", accent = 0xFFFFAA6B
                ),
                AlertDef(
                    "battery_full", "Battery full",
                    listOf(Icons.Rounded.BatteryFull, Icons.Rounded.BatteryChargingFull),
                    word = "Full", value = "100%", line = "Battery full, you can unplug",
                    on = false, accent = 0xFFC6F27A
                ),
                AlertDef(
                    "low_battery", "Low battery",
                    listOf(Icons.Rounded.BatteryAlert, Icons.Rounded.BatteryStd),
                    word = "Low", value = "15%", line = "Battery low · 15%", accent = 0xFFFF8A80,
                    extra = ExtraSetting("Warn below", "below", "%", 20, 5, 50)
                ),
                AlertDef(
                    "battery_saver", "Battery saver",
                    listOf(Icons.Rounded.BatterySaver, Icons.Rounded.Eco),
                    word = "Saver", value = "On", line = "Battery saver turned on", accent = 0xFFFFD479
                )
            )
        ),
        AlertGroup(
            "Network & signal", Icons.Rounded.Wifi, listOf(
                AlertDef(
                    "wifi_connected", "Wi-Fi connected",
                    listOf(Icons.Rounded.Wifi, Icons.Rounded.SignalWifi4Bar),
                    word = "Wi-Fi", value = "On", line = "Connected to Wi-Fi"
                ),
                AlertDef(
                    "wifi_disconnected", "Wi-Fi disconnected",
                    listOf(Icons.Rounded.WifiOff, Icons.Rounded.SignalWifiOff),
                    word = "Wi-Fi", value = "Off", line = "Wi-Fi disconnected", accent = 0xFFFFAA6B
                ),
                AlertDef(
                    "airplane_on", "Airplane mode on",
                    listOf(Icons.Rounded.AirplanemodeActive, Icons.Rounded.FlightTakeoff),
                    word = "Airplane", value = "On", line = "Airplane mode on", on = false
                ),
                AlertDef(
                    "airplane_off", "Airplane mode off",
                    listOf(Icons.Rounded.AirplanemodeInactive, Icons.Rounded.FlightLand),
                    word = "Airplane", value = "Off", line = "Airplane mode off", on = false
                ),
                AlertDef(
                    "hotspot_on", "Hotspot on",
                    listOf(Icons.Rounded.WifiTethering, Icons.Rounded.Router),
                    word = "Hotspot", value = "On", line = "Hotspot turned on", on = false
                ),
                AlertDef(
                    "hotspot_off", "Hotspot off",
                    listOf(Icons.Rounded.PortableWifiOff, Icons.Rounded.WifiTethering),
                    word = "Hotspot", value = "Off", line = "Hotspot turned off", on = false
                ),
                AlertDef(
                    "vpn_on", "VPN on",
                    listOf(Icons.Rounded.VpnKey, Icons.Rounded.VpnLock, Icons.Rounded.Shield),
                    word = "VPN", value = "On", line = "VPN connected", on = false
                ),
                AlertDef(
                    "vpn_off", "VPN off",
                    listOf(Icons.Rounded.LockOpen, Icons.Rounded.VpnKey),
                    word = "VPN", value = "Off", line = "VPN disconnected", on = false
                ),
                AlertDef(
                    "no_signal", "No signal",
                    listOf(Icons.Rounded.SignalCellularOff, Icons.Rounded.SignalCellularConnectedNoInternet0Bar),
                    word = "No signal", value = "0 bars", line = "No mobile signal", accent = 0xFFFF8A80
                )
            )
        ),
        AlertGroup(
            "Bluetooth & USB", Icons.Rounded.Bluetooth, listOf(
                AlertDef(
                    "bt_connected", "Bluetooth connected",
                    listOf(Icons.Rounded.BluetoothConnected, Icons.Rounded.Bluetooth, Icons.Rounded.Headphones),
                    word = "Connected", value = "Buds", line = "Galaxy Buds connected", accent = 0xFF7FA8FF
                ),
                AlertDef(
                    "bt_disconnected", "Bluetooth disconnected",
                    listOf(Icons.Rounded.BluetoothDisabled, Icons.Rounded.Bluetooth),
                    word = "Disconnected", value = "Buds", line = "Galaxy Buds disconnected"
                ),
                AlertDef(
                    "usb_connected", "USB device connected",
                    listOf(Icons.Rounded.Usb, Icons.Rounded.Cable),
                    word = "USB", value = "Connected", line = "USB device connected", accent = 0xFF7CE0B5
                ),
                AlertDef(
                    "usb_disconnected", "USB device disconnected",
                    listOf(Icons.Rounded.Usb, Icons.Rounded.Cable),
                    word = "USB", value = "Removed", line = "USB device disconnected"
                ),
                AlertDef(
                    "usb_mode", "USB mode changed",
                    listOf(Icons.Rounded.Usb, Icons.Rounded.Cable),
                    word = "USB", value = "Files", line = "USB mode: File transfer"
                )
            )
        ),
        AlertGroup(
            "Sound & display", Icons.Rounded.VolumeUp, listOf(
                AlertDef(
                    "volume", "Volume changed",
                    listOf(Icons.Rounded.VolumeUp, Icons.Rounded.VolumeDown, Icons.Rounded.MusicNote),
                    word = "Volume", value = "60%", line = "Media volume 60%", seconds = 3
                ),
                AlertDef(
                    "ring_mode", "Ring mode changed",
                    listOf(Icons.Rounded.Vibration, Icons.Rounded.NotificationsActive, Icons.Rounded.NotificationsOff),
                    word = "Vibrate", value = "Vibrate", line = "Ring mode: Vibrate"
                ),
                AlertDef(
                    "dnd", "Do Not Disturb",
                    listOf(Icons.Rounded.DoNotDisturbOn, Icons.Rounded.NightsStay),
                    word = "DND", value = "On", line = "Do Not Disturb is on", seconds = 2,
                    accent = 0xFFB9A3FF
                ),
                AlertDef(
                    "alarm", "Alarm ringing",
                    listOf(Icons.Rounded.Alarm, Icons.Rounded.AccessAlarm),
                    word = "Alarm", value = "7:00", line = "Alarm ringing", on = false,
                    seconds = 0, expand = EXPAND_RIGHT_AWAY, accent = 0xFFFFD479
                ),
                AlertDef(
                    "flashlight", "Flashlight on",
                    listOf(Icons.Rounded.FlashlightOn, Icons.Rounded.FlashOn, Icons.Rounded.Highlight),
                    word = "Torch", value = "On", line = "Flashlight on", seconds = 2, accent = 0xFFFFD479,
                    around = true
                ),
                AlertDef(
                    "brightness", "Brightness changed",
                    listOf(Icons.Rounded.Brightness6, Icons.Rounded.BrightnessHigh, Icons.Rounded.WbSunny),
                    word = "Bright", value = "70%", line = "Brightness 70%", on = false, seconds = 2
                ),
                AlertDef(
                    "rotation_lock", "Rotation lock",
                    listOf(Icons.Rounded.ScreenLockRotation, Icons.Rounded.ScreenRotation),
                    word = "Rotation", value = "Locked", line = "Auto-rotate off", seconds = 2
                )
            )
        ),
        AlertGroup(
            "Privacy", Icons.Rounded.Shield, listOf(
                AlertDef(
                    "camera_in_use", "Camera in use",
                    listOf(Icons.Rounded.Videocam, Icons.Rounded.CameraAlt),
                    word = "Camera", value = "In use", line = "An app is using the camera",
                    on = false, accent = 0xFF7CE0B5
                ),
                AlertDef(
                    "mic_in_use", "Microphone in use",
                    listOf(Icons.Rounded.Mic, Icons.Rounded.KeyboardVoice),
                    word = "Mic", value = "In use", line = "An app is using the microphone",
                    on = false, accent = 0xFFFFAA6B
                )
            )
        ),
        AlertGroup(
            "Apps", Icons.Rounded.Apps, listOf(
                AlertDef(
                    "app_installed", "App installed",
                    listOf(Icons.Rounded.GetApp, Icons.Rounded.Apps),
                    word = "Installed", value = "New", line = "Installed: Spotify", on = false
                ),
                AlertDef(
                    "app_updated", "App updated",
                    listOf(Icons.Rounded.Update, Icons.Rounded.SystemUpdate),
                    word = "Updated", value = "Spotify", line = "Updated: Spotify", on = false
                ),
                AlertDef(
                    "app_removed", "App removed",
                    listOf(Icons.Rounded.Delete, Icons.Rounded.Apps),
                    word = "Removed", value = "App", line = "Removed: Spotify", on = false
                )
            )
        )
    )

    // ---- The section under the groups ----
    val more: List<AlertDef> = listOf(
        AlertDef(
            "media", "Media & music",
            listOf(
                Icons.Rounded.MusicNote, Icons.Rounded.GraphicEq, Icons.Rounded.Album,
                Icons.Rounded.Headphones, Icons.Rounded.PlayArrow
            ),
            word = "Playing", value = "Spotify", line = "Sample artist · Spotify",
            seconds = 0, accent = 0xFFFFFFFF, around = true,
            left = "art", right = "bars", extraSlots = listOf("art", "bars"), closeOutside = false,
            blurb = "Control whatever's playing",
            note = "Shows while music plays in any app, and goes away a moment after it stops. " +
                    "Tap the pill (or pull it down) to open the player: like, shuffle, previous, " +
                    "play/pause, next, repeat, and tap the bar to jump. Pull the player down for the " +
                    "lyrics. Push it up, or tap it, to fold it back."
        ),
        AlertDef(
            "live_updates", "Live updates",
            listOf(Icons.Rounded.DirectionsCar, Icons.Rounded.Timer, Icons.Rounded.LocalShipping),
            word = "Arriving", value = "5 min", line = "Your ride arrives in 5 min",
            seconds = 0, blurb = "Track anything in progress",
            note = "Coming after media: timers, rides and deliveries that update while they run."
        ),
        AlertDef(
            NOTIFICATIONS, "Notifications",
            listOf(Icons.Rounded.Notifications, Icons.Rounded.Chat, Icons.Rounded.Email),
            word = "Discord", value = "+2", line = "New message from Ezra",
            seconds = 5, expand = EXPAND_RIGHT_AWAY,
            blurb = "Peek at new notifications",
            note = "This is the drop you already have. With Expand on Right away the card keeps its " +
                    "step 5 look; Never or On tap gives notifications the small pill first."
        )
    )

    val all: List<AlertDef> = groups.flatMap { it.alerts } + more

    fun def(id: String): AlertDef? = all.find { it.id == id }

    // ---- What you've chosen, kept in memory and saved on the phone ----
    private var prefs: SharedPreferences? = null
    val styles = MutableStateFlow<Map<String, AlertStyle>>(emptyMap())

    // Call DropSettings.load first (Notifications borrows "Stays open for" from it).
    fun load(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("drop_settings", Context.MODE_PRIVATE)
        prefs = p
        styles.value = all.associate { d ->
            d.id to (read(p.getString("alert_${d.id}", null), d) ?: defaults(d))
        }
        // One time only (step 7, part 2): Media & music gets the song's cover on the left,
        // opens on tap, stays while it plays, sits around the camera, and a tap elsewhere
        // doesn't hide it. Your other choices for it are kept.
        if (!p.getBoolean("media_v2", false)) {
            def(MEDIA)?.let { d ->
                update(d) {
                    it.copy(left = "art", expand = EXPAND_ON_TAP, seconds = 0, closeTapOutside = false, around = true)
                }
            }
            p.edit().putBoolean("media_v2", true).apply()
        }
        // One time only (step 20): "Close on: Tap outside" off for every alert.
        if (!p.getBoolean("outside_v1", false)) {
            for (d in all) {
                if (style(d).closeTapOutside) update(d) { it.copy(closeTapOutside = false) }
            }
            p.edit().putBoolean("outside_v1", true).apply()
        }
        // One time only (step 19): the still sound-wave icon on the right becomes the moving bars.
        if (!p.getBoolean("media_v3", false)) {
            def(MEDIA)?.let { d ->
                if (style(d).right == "icon1") update(d) { it.copy(right = "bars") }
            }
            p.edit().putBoolean("media_v3", true).apply()
        }
    }

    fun defaults(d: AlertDef) = AlertStyle(
        on = d.on,
        seconds = if (d.id == NOTIFICATIONS) DropSettings.showSeconds.value else d.seconds,
        left = d.left,
        right = d.right,
        shape = 0,
        expand = d.expand,
        closeTapOutside = d.closeOutside,
        closeSwipeUp = true,
        accent = d.accent,
        extra = d.extra?.default ?: 0,
        around = d.around
    )

    fun style(d: AlertDef): AlertStyle = styles.value[d.id] ?: defaults(d)

    fun isOn(id: String): Boolean = def(id)?.let { style(it).on } ?: false

    // Changes one alert's setup and saves it. Example: Alerts.update(d) { it.copy(on = false) }
    fun update(d: AlertDef, change: (AlertStyle) -> AlertStyle) {
        val new = change(style(d))
        styles.value = styles.value + (d.id to new)
        prefs?.edit()?.putString("alert_${d.id}", write(new))?.apply()
        // Notifications' "Close after" is the old "Stays open for" knob.
        if (d.id == NOTIFICATIONS) {
            DropSettings.set(DropSettings.showSeconds, if (new.seconds == 0) CLOSE_AFTER_MAX else new.seconds)
        }
    }

    fun reset(d: AlertDef) = update(d) { defaults(d) }

    // Saved as one line, e.g. "1;4;icon0;value;0;1;1;1;ffc6f27a;20;0"
    private fun write(s: AlertStyle): String = listOf(
        if (s.on) "1" else "0", s.seconds, s.left, s.right, s.shape, s.expand,
        if (s.closeTapOutside) "1" else "0", if (s.closeSwipeUp) "1" else "0",
        s.accent.toString(16), s.extra, if (s.around) "1" else "0"
    ).joinToString(";")

    private fun read(line: String?, d: AlertDef): AlertStyle? {
        val parts = line?.split(';') ?: return null
        // Lines saved before part 3 have 10 parts (no "around"): they get the alert's default.
        if (parts.size != 10 && parts.size != 11) return null
        val base = defaults(d)
        return AlertStyle(
            on = parts[0] == "1",
            seconds = parts[1].toIntOrNull()?.coerceIn(0, CLOSE_AFTER_MAX) ?: base.seconds,
            left = parts[2],
            right = parts[3],
            shape = parts[4].toIntOrNull() ?: 0,
            expand = parts[5].toIntOrNull()?.coerceIn(EXPAND_NEVER, EXPAND_RIGHT_AWAY) ?: base.expand,
            closeTapOutside = parts[6] == "1",
            closeSwipeUp = parts[7] == "1",
            accent = parts[8].toLongOrNull(16) ?: base.accent,
            extra = parts[9].toIntOrNull() ?: base.extra,
            around = if (parts.size == 11) parts[10] == "1" else base.around
        )
    }
}

// What can sit on each side of the pill, for one alert: its icons, then the value, a word, or nothing.
fun slotChoices(d: AlertDef): List<String> =
    d.extraSlots + d.icons.indices.map { "icon$it" } + listOf("value", "word", "none")

// ---------------------------------------------------------------------------------------
// Shapes the icon can sit in. Each one is drawn to fill a box of the given size.
// ---------------------------------------------------------------------------------------
enum class DropShape(val label: String) {
    CIRCLE("Circle"),
    DROP("Drop"),
    ROUNDED("Rounded"),
    SQUARE("Square"),
    LEAF("Leaf"),
    FLOWER("Flower"),
    PENTAGON("Pentagon"),
    DIAMOND("Diamond")
}

fun shapeOf(index: Int): DropShape = DropShape.values().getOrElse(index) { DropShape.CIRCLE }

fun shapePath(shape: DropShape, size: Size): Path {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(w, h) / 2f
    val path = Path()
    when (shape) {
        DropShape.CIRCLE -> path.addOval(Rect(cx - r, cy - r, cx + r, cy + r))
        DropShape.ROUNDED -> path.addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(minOf(w, h) * 0.32f)))
        DropShape.SQUARE -> path.addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(minOf(w, h) * 0.12f)))
        DropShape.LEAF -> path.addRoundRect(
            RoundRect(
                left = 0f, top = 0f, right = w, bottom = h,
                topLeftCornerRadius = CornerRadius(w * 0.5f, h * 0.5f),
                topRightCornerRadius = CornerRadius(w * 0.12f, h * 0.12f),
                bottomRightCornerRadius = CornerRadius(w * 0.5f, h * 0.5f),
                bottomLeftCornerRadius = CornerRadius(w * 0.12f, h * 0.12f)
            )
        )
        DropShape.DROP -> {
            // A teardrop: point at the top, round at the bottom. Like a drop of Drop.
            val steps = 48
            for (i in 0..steps) {
                val t = (2.0 * PI * i / steps).toFloat()
                val x = cx + r * 1.25f * sin(t) * sin(t / 2f)
                val y = cy - r * cos(t)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        DropShape.FLOWER -> {
            // A circle with 8 soft bumps around the edge.
            val steps = 72
            for (i in 0..steps) {
                val t = (2.0 * PI * i / steps).toFloat()
                val rr = r * (0.88f + 0.12f * cos(8f * t))
                val x = cx + rr * cos(t)
                val y = cy + rr * sin(t)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        DropShape.PENTAGON -> polygon(path, 5, cx, cy, r)
        DropShape.DIAMOND -> polygon(path, 4, cx, cy, r)
    }
    return path
}

// A shape with "sides" straight sides and a point at the top.
private fun polygon(path: Path, sides: Int, cx: Float, cy: Float, r: Float) {
    for (i in 0 until sides) {
        val a = (-PI / 2 + 2 * PI * i / sides).toFloat()
        val x = cx + r * cos(a)
        val y = cy + r * sin(a)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}

// The same shapes for the app's screens (to clip a box into that shape).
fun DropShape.asShape(): Shape = GenericShape { size, _ -> addPath(shapePath(this@asShape, size)) }
