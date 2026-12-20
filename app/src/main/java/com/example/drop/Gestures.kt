package com.example.drop// STEP 31 (Iteration 31): the touch spot uses the line-up saved for the screen it's on
// (DropSettings.lineUpFor) and no longer switches the app's line-up arrows to another screen.
// Cover or inner is told apart by the screen's shape (DropSettings.screenFor(w, h)).
//
// STEP 21: camera gestures work with the phone turned sideways. The spot now finds the camera
// on whichever edge it's on (before, it only looked at the top edge, so sideways it guessed).
// Swipes turn with the phone: "Swipe down" is always a pull away from the camera, the same
// move as with the phone upright (GESTURES_TURN_WITH_PHONE). Sideways the drop comes from the
// top centre and doesn't cover the camera, so the gestures keep working while it shows, even
// with "While the drop is showing" off. The spot also asks Android not to treat a swipe that
// starts on it as "Back" (the camera sits right in the Back swipe area at the screen's edge).
// Part 2: sideways, the music pill sits on the camera at the side. While it does, a touch on
// the camera is for the pill (like upright), unless "While the drop is showing" is on.
// Needs the step 21 DropOverlay.kt.
//
// STEP 16: "While the drop is showing" now really works. The drop's own touch window used to
// sit on top of the camera spot and took the touches, so the gestures never heard them. Now the
// drop hands any touch that starts on the camera straight over to the gestures (needs the
// step 16 DropOverlay.kt). Nothing is taken off and put back on screen any more.
// Also: the spot could stay hidden after Accessibility restarted while the drop showed. Fixed
// in DropOverlay.kt too. Logcat (DropTest) now says when the spot is on the camera or hidden.
//
// STEP 14: on the unfolded screen, a gesture's choices open beside the list instead of on
// their own page (MainActivity v19 does the layout; this file just allows it).
//
// STEP 13, PART 3: "While the drop is showing" is a switch on the Gestures tab (off at first).
//
// STEP 13, PART 2: gestures can work all the time, also while the drop or the music pill shows.
// The touch spot is lifted above the drop each time the drop appears, so the camera itself
// always belongs to the gestures (the rest of the pill and card still work as before).
//
// STEP 13: gestures on the camera (NEW FILE).
//
// HOW TO USE THIS FILE
// Right-click the folder that has MainActivity.kt > New > Kotlin Class/File > File, name it
// Gestures, press Enter. Keep the "package" line it makes and paste everything below it.
//
// HOW IT WORKS
// - While the drop is resting (nothing showing), an invisible touch spot sits on the camera.
//   It belongs to Drop's Accessibility service, so it sits above the status bar and can do
//   things like take a screenshot or pull down the notification shade.
// - It tells a tap, double tap, long press and a swipe left, right or down apart, and does
//   whatever you picked for that gesture on the Gestures tab.
// - While the drop is showing (a notification, the music pill), the spot steps aside so
//   your taps reach the drop like before. With "While the drop is showing" switched on
//   (Gestures tab), a touch that starts on the camera goes to the gestures instead.
//
// TUNING KNOBS
// - OVER_DROP_DEFAULT: whether "While the drop is showing" starts on or off on a new install.
// - SPOT_PADDING: how far the touch spot reaches past the camera on each side (dp).
// - SHOW_SPOT: true paints the spot lilac so you can see where it is. Handy for checking it
//   sits on the camera; set it back to false after.
// - SWIPE_MIN: how far your finger has to move to count as a swipe (dp).
// - LONG_PRESS_MS: how long to hold for a long press.
// - PREVIEW_STEP_MS: how long the Gestures tab's preview shows each gesture.
// - DOUBLE_TAP_MS: how long Drop waits for a second tap. (If Double tap is set to Nothing,
//   a tap works straight away without waiting.)

import android.accessibilityservice.AccessibilityService
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.abs
import kotlin.math.hypot

private const val OVER_DROP_DEFAULT = false
private const val SPOT_PADDING = 14        // dp
private const val SHOW_SPOT = false
private const val SWIPE_MIN = 36           // dp
// STEP 21: true = swipes turn with the phone (sideways, "down" means away from the camera).
// false = swipes go by the screen as you see it.
private const val GESTURES_TURN_WITH_PHONE = true
private val REPLACE_DELAYS_MS = listOf(300L, 900L)   // STEP 21: find the camera again as the screen settles
private const val MOVE_SLOP = 12           // dp: smaller moves still count as a tap
private const val LONG_PRESS_MS = 450L
private const val DOUBLE_TAP_MS = 280L
private const val TAG = "DropTest"
private const val PREVIEW_STEP_MS = 2500L
   // how long the preview shows each gesture

// ---------------------------------------------------------------------------------------
// What a gesture can do, and which gestures there are
// ---------------------------------------------------------------------------------------

// The groups of actions, shown as chips on a gesture's page.
enum class ActionGroup(val label: String, val icon: ImageVector) {
    MEDIA("Media", Icons.Rounded.MusicNote),
    APPS("Apps", Icons.Rounded.Apps),
    NAVIGATION("Navigation", Icons.Rounded.Smartphone),
    SYSTEM("System", Icons.Rounded.Settings),
    CONTROLS("Controls", Icons.Rounded.Tune)
}

// Everything a gesture can do (besides opening an app, which is saved as "app:<package>").
// help = the grey line under the name on the picker page.
enum class GestureAction(val label: String, val icon: ImageVector, val group: ActionGroup?, val help: String = "") {
    NONE("Nothing", Icons.Rounded.Block, null, "Ignore this gesture"),

    PLAY_PAUSE("Play / pause", Icons.Rounded.PlayArrow, ActionGroup.MEDIA, "Whatever is playing"),
    NEXT_TRACK("Next track", Icons.Rounded.SkipNext, ActionGroup.MEDIA),
    PREVIOUS_TRACK("Previous track", Icons.Rounded.SkipPrevious, ActionGroup.MEDIA),
    VOLUME_UP("Volume up", Icons.Rounded.VolumeUp, ActionGroup.MEDIA, "Media volume"),
    VOLUME_DOWN("Volume down", Icons.Rounded.VolumeDown, ActionGroup.MEDIA, "Media volume"),
    MUTE("Mute", Icons.Rounded.VolumeOff, ActionGroup.MEDIA, "Media volume off and back on"),

    BACK("Back", Icons.Rounded.ArrowBack, ActionGroup.NAVIGATION),
    HOME("Home", Icons.Rounded.Home, ActionGroup.NAVIGATION),
    RECENTS("Recent apps", Icons.Rounded.History, ActionGroup.NAVIGATION),
    SPLIT_SCREEN("Split screen", Icons.Rounded.VerticalSplit, ActionGroup.NAVIGATION, "Puts this app on one half"),

    SCREENSHOT("Screenshot", Icons.Rounded.Screenshot, ActionGroup.SYSTEM),
    CAMERA("Open camera", Icons.Rounded.PhotoCamera, ActionGroup.SYSTEM),
    LOCK("Lock screen", Icons.Rounded.Lock, ActionGroup.SYSTEM),
    SHADE("Notification shade", Icons.Rounded.KeyboardArrowDown, ActionGroup.SYSTEM),
    QUICK_SETTINGS("Quick settings", Icons.Rounded.ToggleOn, ActionGroup.SYSTEM),
    POWER_MENU("Power menu", Icons.Rounded.PowerSettingsNew, ActionGroup.SYSTEM),
    SYSTEM_SETTINGS("System settings", Icons.Rounded.Settings, ActionGroup.SYSTEM),
    DROP_SETTINGS("Drop settings", Icons.Rounded.Tune, ActionGroup.SYSTEM, "This app"),

    FLASHLIGHT("Flashlight", Icons.Rounded.FlashOn, ActionGroup.CONTROLS, "On / off"),
    RING_MODE("Ringer mode", Icons.Rounded.Vibration, ActionGroup.CONTROLS, "Cycles sound, vibrate, silent"),
    DND("Do Not Disturb", Icons.Rounded.DoNotDisturbOn, ActionGroup.CONTROLS, "On / off"),
    VOLUME_PANEL("Volume slider", Icons.Rounded.Tune, ActionGroup.CONTROLS, "Shows the volume slider"),
    WIFI("Wi-Fi", Icons.Rounded.Wifi, ActionGroup.CONTROLS, "Opens the Wi-Fi panel"),
    INTERNET("Internet", Icons.Rounded.SignalCellularAlt, ActionGroup.CONTROLS, "Opens mobile data and Wi-Fi"),
    BLUETOOTH("Bluetooth", Icons.Rounded.Bluetooth, ActionGroup.CONTROLS, "Opens Bluetooth settings")
}

// default = what each gesture does until you change it.
enum class GestureKind(val key: String, val label: String, val icon: ImageVector, val default: GestureAction) {
    TAP("tap", "Tap", Icons.Rounded.TouchApp, GestureAction.SCREENSHOT),
    DOUBLE_TAP("double_tap", "Double tap", Icons.Rounded.Gesture, GestureAction.CAMERA),
    LONG_PRESS("long_press", "Long press", Icons.Rounded.PanTool, GestureAction.DROP_SETTINGS),
    SWIPE_LEFT("swipe_left", "Swipe left", Icons.Rounded.ArrowBack, GestureAction.FLASHLIGHT),
    SWIPE_RIGHT("swipe_right", "Swipe right", Icons.Rounded.ArrowForward, GestureAction.SYSTEM_SETTINGS),
    SWIPE_DOWN("swipe_down", "Swipe down", Icons.Rounded.ArrowDownward, GestureAction.RING_MODE)
}

private const val APP_PREFIX = "app:"

// What you picked, saved on the phone. Each choice is an action's name (like "SCREENSHOT")
// or "app:" and an app's package (like "app:com.spotify.music").
object Gestures {
    val enabled = MutableStateFlow(true)
    // true = gestures also work while the drop shows (the camera spot sits on top of the pill).
    val overDrop = MutableStateFlow(OVER_DROP_DEFAULT)
    val choices = MutableStateFlow(GestureKind.values().associateWith { it.default.name })
    // Set by DropOverlay: true while the drop is showing, so the touch spot steps aside.
    val dropShowing = MutableStateFlow(false)

    // STEP 16: where the camera spot is on the screen right now (null while it's hidden), and
    // what handles its touches. While the drop shows, the drop's touch window is on top of the
    // spot, so it passes any touch that starts here on to the gestures.
    @Volatile var spotBounds: android.graphics.Rect? = null
    var spotTouch: ((MotionEvent) -> Unit)? = null

    // true = a touch that starts at x, y (screen pixels) belongs to the gestures.
    // STEP 21: true while the phone is turned, so the drop sits at the top centre and not on
    // the camera. The gestures keep working while it shows then.
    @Volatile var spotBesideDrop = false
    // STEP 21 PART 2: set by DropOverlay: true while the music pill sits on the camera at the
    // side (sideways), so a touch there is for the pill, not the gestures (unless "While the
    // drop is showing" is on).
    @Volatile var musicOnCamera = false

    fun takesTouchAt(x: Float, y: Float): Boolean =
        enabled.value && (overDrop.value || (spotBesideDrop && !musicOnCamera)) && spotTouch != null &&
            spotBounds?.contains(x.toInt(), y.toInt()) == true

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("drop_gestures", Context.MODE_PRIVATE)

    fun load(context: Context) {
        val p = prefs(context)
        enabled.value = p.getBoolean("enabled", true)
        overDrop.value = p.getBoolean("over_drop", OVER_DROP_DEFAULT)
        choices.value = GestureKind.values().associateWith { kind -> p.getString(kind.key, null) ?: kind.default.name }
    }

    fun choiceFor(kind: GestureKind): String = choices.value[kind] ?: kind.default.name

    fun set(context: Context, kind: GestureKind, choice: String) {
        choices.value = choices.value + (kind to choice)
        prefs(context).edit().putString(kind.key, choice).apply()
    }

    fun setEnabled(context: Context, on: Boolean) {
        enabled.value = on
        prefs(context).edit().putBoolean("enabled", on).apply()
    }

    fun setOverDrop(context: Context, on: Boolean) {
        overDrop.value = on
        prefs(context).edit().putBoolean("over_drop", on).apply()
    }

    fun reset(context: Context) {
        val e = prefs(context).edit()
        for (kind in GestureKind.values()) e.remove(kind.key)
        e.apply()
        choices.value = GestureKind.values().associateWith { it.default.name }
    }

    // Helpers for showing a choice.
    fun appOf(choice: String): String? = if (choice.startsWith(APP_PREFIX)) choice.removePrefix(APP_PREFIX) else null
    fun actionOf(choice: String): GestureAction =
        if (appOf(choice) != null) GestureAction.NONE
        else GestureAction.values().firstOrNull { it.name == choice } ?: GestureAction.NONE
    fun isNothing(choice: String) = appOf(choice) == null && actionOf(choice) == GestureAction.NONE
    fun label(context: Context, choice: String): String {
        val pkg = appOf(choice) ?: return actionOf(choice).label
        return try {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        } catch (e: Exception) {
            pkg
        }
    }
    fun icon(choice: String): ImageVector = if (appOf(choice) != null) Icons.Rounded.Apps else actionOf(choice).icon
    fun app(choice: String) = APP_PREFIX + choice
}

// The apps with an icon in your app drawer (needs the <queries> lines in the manifest).
class LaunchableApp(val pkg: String, val label: String)

fun launchableApps(context: Context): List<LaunchableApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return try {
        pm.queryIntentActivities(intent, 0)
            .map { LaunchableApp(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .filter { it.pkg != context.packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    } catch (e: Exception) {
        emptyList()
    }
}

// ---------------------------------------------------------------------------------------
// Doing the actions
// ---------------------------------------------------------------------------------------

object GestureRunner {
    private var torchId: String? = null
    private var torchOn = false
    private var watchingTorch = false

    fun perform(service: AccessibilityService, choice: String) {
        val pkg = Gestures.appOf(choice)
        if (pkg != null) {
            Log.i(TAG, "GESTURE: open $pkg")
            val launch = service.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) open(service, launch)
            return
        }
        val action = Gestures.actionOf(choice)
        Log.i(TAG, "GESTURE: ${action.label}")
        val audio = service.getSystemService(AudioManager::class.java)
        when (action) {
            GestureAction.NONE -> {}
            GestureAction.PLAY_PAUSE -> mediaKey(audio, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            GestureAction.NEXT_TRACK -> mediaKey(audio, KeyEvent.KEYCODE_MEDIA_NEXT)
            GestureAction.PREVIOUS_TRACK -> mediaKey(audio, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            GestureAction.VOLUME_UP ->
                audio?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
            GestureAction.VOLUME_DOWN ->
                audio?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
            GestureAction.MUTE ->
                audio?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI)
            GestureAction.BACK -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
            GestureAction.HOME -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
            GestureAction.RECENTS -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
            GestureAction.SPLIT_SCREEN -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN)
            GestureAction.SCREENSHOT -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT)
            }
            GestureAction.CAMERA -> open(service, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
            GestureAction.LOCK -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
            }
            GestureAction.SHADE -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS)
            GestureAction.QUICK_SETTINGS -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS)
            GestureAction.POWER_MENU -> service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_POWER_DIALOG)
            GestureAction.SYSTEM_SETTINGS -> open(service, Intent(Settings.ACTION_SETTINGS))
            GestureAction.DROP_SETTINGS -> open(service, Intent(service, MainActivity::class.java))
            GestureAction.FLASHLIGHT -> toggleTorch(service)
            GestureAction.RING_MODE -> nextRingMode(service)
            GestureAction.DND -> toggleDnd(service)
            GestureAction.VOLUME_PANEL ->
                audio?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
            GestureAction.WIFI -> open(
                service,
                Intent(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_WIFI else Settings.ACTION_WIFI_SETTINGS)
            )
            GestureAction.INTERNET -> open(
                service,
                Intent(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_INTERNET_CONNECTIVITY else Settings.ACTION_WIRELESS_SETTINGS)
            )
            GestureAction.BLUETOOTH -> open(service, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }
    }

    private fun mediaKey(audio: AudioManager?, code: Int) {
        audio ?: return
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    // Do Not Disturb on or off. The first time, Android asks you to give Drop that access.
    private fun toggleDnd(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (!nm.isNotificationPolicyAccessGranted) {
            open(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            return
        }
        val on = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        nm.setInterruptionFilter(
            if (on) NotificationManager.INTERRUPTION_FILTER_ALL else NotificationManager.INTERRUPTION_FILTER_PRIORITY
        )
    }

    private fun open(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Log.i(TAG, "GESTURE: couldn't open that: $e")
        }
    }

    // Starts following the flashlight, so Drop knows whether it's on (you may switch it on
    // from quick settings too).
    fun watchTorch(context: Context) {
        if (watchingTorch) return
        val cam = context.getSystemService(CameraManager::class.java) ?: return
        val id = try {
            cam.cameraIdList.firstOrNull { id ->
                val c = cam.getCameraCharacteristics(id)
                c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    c.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            }
        } catch (e: Exception) {
            null
        } ?: return
        torchId = id
        cam.registerTorchCallback(object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == id) torchOn = enabled
            }
        }, Handler(Looper.getMainLooper()))
        watchingTorch = true
    }

    private fun toggleTorch(context: Context) {
        watchTorch(context)
        val id = torchId ?: return
        val cam = context.getSystemService(CameraManager::class.java) ?: return
        try {
            cam.setTorchMode(id, !torchOn)
        } catch (e: Exception) {
            // The camera app has the flash right now.
            Log.i(TAG, "GESTURE: couldn't switch the flashlight: $e")
        }
    }

    // Ring -> Vibrate -> Silent -> Ring. Silent needs Do Not Disturb access; without it,
    // this goes Ring <-> Vibrate.
    private fun nextRingMode(context: Context) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        val nm = context.getSystemService(NotificationManager::class.java)
        val canSilence = nm?.isNotificationPolicyAccessGranted == true
        val before = audio.ringerMode
        val next = when (before) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE ->
                if (canSilence) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        try {
            audio.ringerMode = next
            Log.i(TAG, "GESTURE: ringer $before -> $next, now ${audio.ringerMode} (0 silent, 1 vibrate, 2 sound)")
        } catch (e: SecurityException) {
            Log.i(TAG, "GESTURE: Android didn't allow changing the ring mode: $e")
        }
    }
}

// ---------------------------------------------------------------------------------------
// The invisible touch spot on the camera (made by DropAccessibility)
// ---------------------------------------------------------------------------------------

class GestureSpot(private val service: AccessibilityService) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private val wm = service.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var spot: View? = null
    private var params: WindowManager.LayoutParams? = null
    private val density get() = service.resources.displayMetrics.density

    // Touch tracking.
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private var longFired = false
    private var waitingTap: Runnable? = null
    private val longPress = Runnable {
        longFired = true
        fire(GestureKind.LONG_PRESS)
    }

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {}
        override fun onDisplayRemoved(displayId: Int) {}
        override fun onDisplayChanged(displayId: Int) {
            // STEP 21: again a little later too, once the turned screen has settled.
            handler.removeCallbacks(placeNow)
            place()
            for (wait in REPLACE_DELAYS_MS) handler.postDelayed(placeNow, wait)
        }
    }
    private val placeNow = Runnable { place() }
    // STEP 21: how the phone is turned right now.
    private var rotation = Surface.ROTATION_0

    fun start() {
        GestureRunner.watchTorch(service)
        val view = object : View(service) {
            override fun onTouchEvent(event: MotionEvent): Boolean {
                touch(event)
                return true
            }
        }
        if (SHOW_SPOT) view.setBackgroundColor(0x66C3B1FF)
        val p = WindowManager.LayoutParams(
            1, 1,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) fitInsetsTypes = 0
            title = "Drop gestures"
        }
        try {
            wm.addView(view, p)
        } catch (e: Exception) {
            Log.i(TAG, "GESTURE: couldn't add the touch spot: $e")
            return
        }
        spot = view
        params = p
        service.getSystemService(DisplayManager::class.java)?.registerDisplayListener(displayListener, handler)
        // Put it right again whenever something it depends on changes.
        scope.launch {
            merge(
                Gestures.enabled, Gestures.dropShowing, Gestures.choices, Gestures.overDrop,
                DropSettings.lineUps   // STEP 31: both screens' saved line-ups
            ).collect { place() }
        }
        // STEP 16: touches the drop passes over (see Gestures.spotTouch).
        Gestures.spotTouch = passedTouch
        place()
    }

    private val passedTouch: (MotionEvent) -> Unit = { e -> touch(e) }

    fun stop() {
        if (Gestures.spotTouch === passedTouch) Gestures.spotTouch = null
        Gestures.spotBounds = null
        scope.cancel()
        handler.removeCallbacksAndMessages(null)
        service.getSystemService(DisplayManager::class.java)?.unregisterDisplayListener(displayListener)
        spot?.let {
            try {
                wm.removeView(it)
            } catch (e: Exception) {
                // Already gone.
            }
        }
        spot = null
        params = null
    }

    // Moves the spot onto the camera, or hides it while it shouldn't be there.
    fun place() {
        val v = spot ?: return
        val p = params ?: return
        val anything = Gestures.choices.value.values.any { !Gestures.isNothing(it) }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            hide(v, p)
            return
        }
        // STEP 21: turned, the drop comes from the top centre, so it never covers the camera.
        rotation = try {
            service.getSystemService(DisplayManager::class.java)
                ?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
        } catch (e: Exception) {
            null
        } ?: Surface.ROTATION_0
        Gestures.spotBesideDrop = rotation != Surface.ROTATION_0
        val wanted = Gestures.enabled.value && anything &&
            (Gestures.overDrop.value || Gestures.spotBesideDrop || !Gestures.dropShowing.value)
        if (!wanted) {
            hide(v, p)
            return
        }

        // Where's the camera? The same sums as the drop (DropOverlay's measureScreen).
        val metrics = wm.currentWindowMetrics
        val w = metrics.bounds.width().toFloat()
        val h = metrics.bounds.height().toFloat()
        val d = density
        // STEP 31: this screen's saved line-up, without touching the app's arrows.
        val lu = DropSettings.lineUpFor(DropSettings.screenFor(w, h))
        val sideways = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270
        // STEP 21: the camera hole on whichever edge it's on now.
        val hole = metrics.windowInsets.displayCutout?.boundingRects?.firstOrNull { !it.isEmpty }
        val statusBottom = metrics.windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top.toFloat()
        val upright = if (hole != null && !hole.isEmpty) {
            toUpright(androidx.compose.ui.geometry.Offset(hole.exactCenterX(), hole.exactCenterY()), rotation, w, h)
        } else {
            val y = if (rotation == Surface.ROTATION_0 && statusBottom > 0f) statusBottom / 2f else 14f * d
            androidx.compose.ui.geometry.Offset((if (sideways) h else w) / 2f, y)
        }
        val nudged = androidx.compose.ui.geometry.Offset(
            upright.x + lu.x * d,
            upright.y + lu.y * d
        )
        val cam = fromUpright(nudged, rotation, w, h)
        val camW = (if (sideways) lu.h else lu.w) * d
        val camH = (if (sideways) lu.w else lu.h) * d

        val pad = SPOT_PADDING * d
        p.width = (camW + 2 * pad).toInt()
        p.height = (camH + 2 * pad).toInt()
        p.x = (cam.x - p.width / 2f).toInt().coerceAtLeast(0)
        p.y = (cam.y - p.height / 2f).toInt().coerceAtLeast(0)
        p.flags = p.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
        v.visibility = View.VISIBLE
        // STEP 21: a swipe that starts on the spot is ours, not Android's "Back" swipe.
        v.systemGestureExclusionRects = listOf(android.graphics.Rect(0, 0, p.width, p.height))
        update(v, p)
        val bounds = android.graphics.Rect(p.x, p.y, p.x + p.width, p.y + p.height)
        if (Gestures.spotBounds != bounds) {
            Log.i(
                TAG,
                "GESTURE: spot on the camera" +
                    (if (Gestures.dropShowing.value) " (the drop is showing, it passes camera touches here)" else "")
            )
        }
        Gestures.spotBounds = bounds
    }

    private fun hide(v: View, p: WindowManager.LayoutParams) {
        handler.removeCallbacks(longPress)
        if (Gestures.spotBounds != null) {
            Log.i(
                TAG,
                "GESTURE: spot hidden (gestures on: ${Gestures.enabled.value}, drop showing: " +
                    "${Gestures.dropShowing.value}, while the drop is showing: ${Gestures.overDrop.value})"
            )
        }
        Gestures.spotBounds = null
        p.flags = p.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        v.visibility = View.GONE
        update(v, p)
    }

    private fun update(v: View, p: WindowManager.LayoutParams) {
        try {
            wm.updateViewLayout(v, p)
        } catch (e: Exception) {
            // Gone already.
        }
    }

    // Works out which gesture a touch was.
    private fun touch(e: MotionEvent) {
        val d = density
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = e.rawX
                downY = e.rawY
                moved = false
                longFired = false
                handler.postDelayed(longPress, LONG_PRESS_MS)
            }
            MotionEvent.ACTION_MOVE -> {
                if (!moved && hypot(e.rawX - downX, e.rawY - downY) > MOVE_SLOP * d) {
                    moved = true
                    handler.removeCallbacks(longPress)
                }
            }
            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(longPress)
                if (longFired) return
                val (dx, dy) = turnSwipe(e.rawX - downX, e.rawY - downY)
                if (hypot(dx, dy) > SWIPE_MIN * d) {
                    when {
                        abs(dx) > abs(dy) -> fire(if (dx < 0) GestureKind.SWIPE_LEFT else GestureKind.SWIPE_RIGHT)
                        dy > 0 -> fire(GestureKind.SWIPE_DOWN)
                    }
                } else if (!moved) {
                    tapped()
                }
            }
            MotionEvent.ACTION_CANCEL -> {
                // Android takes over a swipe down from the top of the screen (to pull down the
                // shade) and cancels our touch part-way. If it was heading down, count it.
                handler.removeCallbacks(longPress)
                if (longFired) return
                val (dx, dy) = turnSwipe(e.rawX - downX, e.rawY - downY)
                Log.i(TAG, "GESTURE: touch taken over by Android after ${(dy / d).toInt()} dp down")
                if (dy > MOVE_SLOP * d * 0.5f && dy > abs(dx)) fire(GestureKind.SWIPE_DOWN)
            }
        }
    }

    // STEP 21: a swipe as you see it -> the same swipe with the phone upright, so "down" is
    // always away from the camera.
    private fun turnSwipe(dx: Float, dy: Float): Pair<Float, Float> {
        if (!GESTURES_TURN_WITH_PHONE) return Pair(dx, dy)
        return when (rotation) {
            Surface.ROTATION_90 -> Pair(-dy, dx)
            Surface.ROTATION_180 -> Pair(-dx, -dy)
            Surface.ROTATION_270 -> Pair(dy, -dx)
            else -> Pair(dx, dy)
        }
    }

    // A tap: wait a moment in case a second one comes (only if Double tap does something).
    private fun tapped() {
        val waiting = waitingTap
        if (waiting != null) {
            handler.removeCallbacks(waiting)
            waitingTap = null
            fire(GestureKind.DOUBLE_TAP)
            return
        }
        if (Gestures.isNothing(Gestures.choiceFor(GestureKind.DOUBLE_TAP))) {
            fire(GestureKind.TAP)
            return
        }
        val single = Runnable {
            waitingTap = null
            fire(GestureKind.TAP)
        }
        waitingTap = single
        handler.postDelayed(single, DOUBLE_TAP_MS)
    }

    private fun fire(kind: GestureKind) {
        val choice = Gestures.choiceFor(kind)
        if (Gestures.isNothing(choice)) return
        spot?.performHapticFeedback(
            if (kind == GestureKind.LONG_PRESS) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.VIRTUAL_KEY
        )
        Log.i(TAG, "GESTURE: ${kind.label}")
        GestureRunner.perform(service, choice)
    }
}

// ---------------------------------------------------------------------------------------
// The Gestures tab
// ---------------------------------------------------------------------------------------

@Composable
// selected = the gesture whose choices are open beside the list (unfolded screen only).
fun GesturesTab(onPick: (String) -> Unit, selected: String? = null) {
    val context = LocalContext.current
    val enabled by Gestures.enabled.collectAsState()
    val overDrop by Gestures.overDrop.collectAsState()
    val choices by Gestures.choices.collectAsState()
    val lifted by DropAccessibility.current.collectAsState()
    // The preview shows each gesture in turn.
    var shown by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(PREVIEW_STEP_MS)
            shown = (shown + 1) % GestureKind.values().size
        }
    }
    val shownKind = GestureKind.values()[shown]

    Page("Gestures", centered = false, subtitle = "What each touch on the camera does.") {
        if (lifted == null) {
            InkCard {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Accessibility, contentDescription = null, tint = Ink.warn)
                        Spacer(Modifier.width(10.dp))
                        Text("Needs Drop on in Accessibility", color = Ink.warn, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "Gestures work through Drop's Accessibility switch, like the drop sitting above the status bar.",
                        color = Ink.soft, fontSize = 13.sp
                    )
                    DropButton(
                        "Open Accessibility",
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (e: Exception) {
                                // No Accessibility page on this phone.
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        InkCard {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Camera gestures", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (enabled) "Touch the camera to use them." else "Off: the camera area is left alone.",
                        color = Ink.faint, fontSize = 13.sp
                    )
                }
                Switch(checked = enabled, onCheckedChange = { Gestures.setEnabled(context, it) }, colors = dropSwitchColors())
            }
            RowLine()
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("While the drop is showing", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (overDrop) {
                            "Gestures work any time. Tapping the camera in the middle of the music pill runs Tap; tap the sides of the pill to open the player."
                        } else {
                            "Gestures pause while a notification or the music pill shows, so the camera opens the drop like before."
                        },
                        color = Ink.faint, fontSize = 13.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = overDrop,
                    onCheckedChange = { Gestures.setOverDrop(context, it) },
                    enabled = enabled,
                    colors = dropSwitchColors()
                )
            }
        }

        SectionLabel("TOUCH & GESTURES")
        InkCard {
            GesturePreview(shownKind, choices[shownKind] ?: shownKind.default.name)
            for ((i, kind) in GestureKind.values().withIndex()) {
                if (i > 0) RowLine()
                GestureRow(kind, choices[kind] ?: kind.default.name, picked = kind.key == selected) { onPick(kind.key) }
            }
        }

        DropButton(
            "Reset gestures",
            onClick = { Gestures.reset(context) },
            icon = Icons.Rounded.RestartAlt,
            kind = ButtonKind.TONAL,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "The rest of the pill and the card always take taps like before.",
            color = Ink.faint, fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp)
        )
    }
}

// The picture on top: the gesture's name, the resting camera with the gesture's icon on it,
// and what it does.
@Composable
private fun GesturePreview(kind: GestureKind, choice: String) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 6.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .wallpaper(),
        contentAlignment = Alignment.TopCenter
    ) {
        // No fixed height: the box grows to fit, so big phone fonts don't squash the chip.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 16.dp, bottom = 20.dp)
        ) {
            Text(kind.label, color = Ink.onDropFaint, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(2.dp, Color(0xFFC3B1FF), CircleShape)
                )
                Icon(
                    kind.icon, contentDescription = null, tint = Color.White,
                    modifier = Modifier
                        .padding(start = 26.dp, top = 26.dp)
                        .size(26.dp)
                )
            }
            ChoiceChip(Gestures.icon(choice), Gestures.label(context, choice), dark = true, off = Gestures.isNothing(choice))
        }
    }
}

// One gesture: its icon, its name, what it does as a chip, and an arrow into its page.
@Composable
private fun GestureRow(kind: GestureKind, choice: String, picked: Boolean = false, onClick: () -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Lightly tinted while its choices are open on the right (unfolded screen).
            .background(if (picked) Ink.accent.copy(alpha = 0.10f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(kind.icon, Ink.accent)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(kind.label, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            ChoiceChip(Gestures.icon(choice), Gestures.label(context, choice), dark = false, off = Gestures.isNothing(choice))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Ink.faint)
    }
}

// "▣ Screenshot" in a rounded chip. dark = on the black preview.
@Composable
private fun ChoiceChip(icon: ImageVector, label: String, dark: Boolean, off: Boolean) {
    val color = if (off) (if (dark) Ink.onDropFaint else Ink.faint) else (if (dark) Color(0xFFC3B1FF) else Ink.accent)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (dark) Color.Black else color.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = color, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

// ---------------------------------------------------------------------------------------
// One gesture's page: search, the group chips, and the list to pick from
// ---------------------------------------------------------------------------------------

@Composable
// onBack = null on the unfolded screen, where the choices sit beside the list: no Back chip,
// and picking something just ticks it.
fun GesturePickerPage(kindKey: String, onBack: (() -> Unit)?) {
    val context = LocalContext.current
    val kind = GestureKind.values().firstOrNull { it.key == kindKey } ?: GestureKind.TAP
    val choices by Gestures.choices.collectAsState()
    val current = choices[kind] ?: kind.default.name
    var query by rememberSaveable { mutableStateOf("") }
    // Start on the group of what's picked now.
    var group by rememberSaveable {
        mutableStateOf(
            if (Gestures.appOf(current) != null) ActionGroup.APPS.name
            else (Gestures.actionOf(current).group ?: ActionGroup.SYSTEM).name
        )
    }
    val apps = remember { launchableApps(context) }

    fun pick(choice: String) {
        Gestures.set(context, kind, choice)
        onBack?.invoke()
    }

    Page(
        kind.label,
        centered = false,
        subtitle = "Choose what ${kind.label.lowercase()} on the camera does.",
        onBack = onBack,
        backLabel = "Gestures",
        bottomSpace = 40.dp
    ) {
        SearchField(query, onChange = { query = it })

        val searching = query.isNotBlank()
        if (!searching) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (g in ActionGroup.values()) {
                    GroupChip(g, on = g.name == group) { group = g.name }
                }
            }
        }

        // What to list: everything that matches the search, or this group.
        val q = query.trim().lowercase()
        val actions = GestureAction.values().filter { a ->
            if (searching) a.label.lowercase().contains(q) || a.help.lowercase().contains(q)
            else a.group?.name == group || a == GestureAction.NONE
        }.sortedBy { if (it == GestureAction.NONE) 1 else 0 }   // Nothing goes last
        val showApps = if (searching) apps.filter { it.label.lowercase().contains(q) }
        else if (group == ActionGroup.APPS.name) apps else emptyList()

        InkCard {
            var first = true
            for (a in actions) {
                if (!first) RowLine()
                first = false
                PickRow(
                    picked = current == a.name,
                    title = a.label,
                    help = a.help,
                    onClick = { pick(a.name) }
                ) { Icon(a.icon, contentDescription = null, tint = if (current == a.name) Ink.accent else Ink.soft, modifier = Modifier.size(24.dp)) }
            }
            for (app in showApps) {
                if (!first) RowLine()
                first = false
                val choice = Gestures.app(app.pkg)
                PickRow(
                    picked = current == choice,
                    title = app.label,
                    help = "Opens the app",
                    onClick = { pick(choice) }
                ) { PickAppIcon(app.pkg) }
            }
            if (first) {
                Text("Nothing matches \"$query\".", color = Ink.faint, fontSize = 14.sp, modifier = Modifier.padding(18.dp))
            }
        }
        if (!searching && group == ActionGroup.APPS.name && apps.isEmpty()) {
            Text(
                "No apps listed? Add the <queries> lines from the steps file to AndroidManifest.xml.",
                color = Ink.warn, fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

// The rounded search box.
@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(Ink.surface)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = Ink.faint)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text("Search actions and apps...", color = Ink.faint, fontSize = 16.sp)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(color = Ink.text, fontSize = 16.sp),
                cursorBrush = SolidColor(Ink.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                Icons.Rounded.Close, contentDescription = "Clear", tint = Ink.faint,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onChange("") }
                    .padding(4.dp)
            )
        }
    }
}

@Composable
private fun GroupChip(group: ActionGroup, on: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(50))
            .background(if (on) Ink.accent else Ink.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(group.icon, contentDescription = null, tint = if (on) Ink.onAccent else Ink.soft, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(group.label, color = if (on) Ink.onAccent else Ink.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

// One thing to pick: icon, name, grey line, and a tick if it's the one picked now.
@Composable
private fun PickRow(picked: Boolean, title: String, help: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (picked) Ink.accent.copy(alpha = 0.10f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title, color = if (picked) Ink.accent else Ink.text, fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (help.isNotEmpty()) Text(help, color = Ink.faint, fontSize = 13.sp)
        }
        if (picked) Icon(Icons.Rounded.CheckCircle, contentDescription = "Picked", tint = Ink.accent)
    }
}

@Composable
private fun PickAppIcon(pkg: String) {
    val context = LocalContext.current
    val icon = remember(pkg) {
        try {
            context.packageManager.getApplicationIcon(pkg).toBitmap(72, 72).asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
    if (icon != null) {
        Image(icon, contentDescription = null, modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)))
    } else {
        Icon(Icons.Rounded.Apps, contentDescription = null, tint = Ink.soft)
    }
}
