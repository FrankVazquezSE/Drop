package com.example.drop// STEP 31 (Iteration 31): checkScreen() tells cover from inner by the screen's shape
// (DropSettings.screenFor(width, height) in pixels), so the inner screen's line-up saves to
// the inner screen even with a bigger Screen zoom. Nothing else in this file changed.
//
// STEP 30 (version 30): the "Try Drop" tour. Setup has a new page after "Turn off Samsung's
// banners": eight little practice screens (tap, swipe, reply, music, second pill, camera
// gestures, Theme picks, sideways/unfolded). People who already finished setup see it once
// when they open the app after this update. Settings > More has "Replay the tour".
// The tour itself is in Tour.kt (new file). Also: SecondPillDrawing can be used by Tour.kt
// (it's no longer private) and takes an icon, a fill level and centerPill.
//
// STEP 28 (version 28): Theme > Card has a new "Drop style" choice, above Finish: Pour (the
// step 26 look, default) or From the camera (nothing above the camera; the drop buds out
// from under it). The upright Card preview shows the style you picked. Needs the step 28
// DropOverlay.kt.
// STEP 28c (version 28c): the picture at the top of Home (and setup's first page) shows the
// real drop: your Drop style, finish, card height and corners, Drop's logo, and the real
// arrival playing on a loop instead of the old bobbing pill on a thread. See DropStage.
// STEP 28b (version 28b): with From the camera, the upright preview shows the full round loop
// round the camera and the card sitting higher, like the real drop. Needs DropOverlay 28b.
//
// STEP 26k: the "Blue ring around the camera" switch is removed (setup page and Line up),
// and the previews no longer draw the ring.
// STEP 26e (version 27b): Line up has a 0.25 dp step too, for the liquid look's tight waist.
//
// STEP 26 (version 27): Theme > Card has a new "Finish" choice: Black gloss (default) or
// Smoked glass. The Card preview shows the new liquid look: upright, the card hangs under the
// camera from a waist that flows out of the top edge; sideways, it flows out of the top edge
// with curved shoulders. Needs the step 26 DropOverlay.kt.
//
// STEP 25 (version 26): Theme > Card has "Landscape card height" (the card that slides down
// with the phone sideways) under Card height. The Card preview shows both cards, upright (with
// the camera in its top) and sideways (flat top), and the words move to the middle of the space
// under the camera, going to one line when the card is very short, like the real drop.
// Needs the step 25 DropOverlay.kt.
//
// STEP 24 PART 2 (version 25): Line up has 0.5 dp, 1 dp and 10 dp steps. Needs the step 24 DropOverlay.kt.
//
// STEP 23 (version 24): card banners. Theme > Card has a new "Card animation" choice: Off,
// Ripple, Rain, Shimmer, Tide, Bubbles or Your own (a GIF or animated WebP you pick, with
// "Darken behind text"). The Card preview plays it; tap the preview to play it again.
// Needs CardBanner.kt (new) and the step 23 DropOverlay.kt.
//
// STEP 22 (version 23): the Theme tab is a grid of tiles, like Alerts on Home: App, Card,
// Stacking pill and Second pill. Tap a tile and it grows open in place with its preview and
// settings (the others shrink to chips); tap the black pill or ✕ to close it. "Line up with
// the camera" sits under the grid. "Keep text below the clock" moved into Card. Unfolded, the
// left pane is an App + Line up grid and the right pane the Card / Stacking pill / Second pill grid.
// Second pill now has: a live preview, 6 ring styles and 5 shapes to pick from picture chips,
// "Keep clear of the right side", and "Try it on the drop" (needs music playing).
// Knobs: THEME_TILE_HEIGHT, THEME_TILE_GAP, THEME_GROW_MS. Needs the step 22 DropOverlay.kt.
// (22c: the Fill ring's water moves in the previews too, PREVIEW_WAVE_MS.)
//
// STEP 21 (version 22): a "Sideways music reach" slider: how far the music pill and player reach
// past the camera when the phone is sideways. Also: Home's logo and every tab's title sit
// closer to the top (TOP_SPACE 86 dp, was 132). It's in the "Media, live updates & more" tile
// on Home (AlertScreens.kt). The "Blue ring around the camera" switch moved: it's now in the setup's
// line-up steps and in the "Line up with the camera" container on the Theme tab.
// Needs the step 21 DropOverlay.kt and AlertScreens.kt.
//
// STEP 16 (version 21): hold an arrow on the line-up pad and the drop keeps moving, faster
// the longer you hold, until you let go. Then it shows a sample where it landed. (If a sample
// is already showing, you can watch it move.) The camera size − / + buttons repeat too.
// A quick tap still moves it one step. Needs the step 16 Gestures.kt and DropOverlay.kt.
//
// STEP 15 (version 20): Google Play's "prominent disclosure" for Accessibility.
// - Every button that opens Accessibility settings (in setup, on Home and in Settings) first
//   shows a full screen that says why Drop uses Accessibility and what it doesn't do, with
//   "Agree" and "Not now". Accessibility settings only open after Agree.
// - Settings > About has a "Privacy policy" row that opens PRIVACY_POLICY_URL.
//
// STEP 14 (version 19c): with the open phone turned sideways, the side rail sits lower
// (below the crease, near your hands) instead of in the middle.
//
// STEP 14 (version 19b): setup is split in two on the unfolded screen too (what the page is
// about and Back / Next on the left, the buttons and controls on the right), and the last
// button on every page now stops above the phone's Back / Home buttons instead of behind them.
//
// STEP 14 (version 19): the unfolded inner screen.
// - On a wide screen (the inner screen), each tab is split into two panes at the hinge, so
//   nothing sits on the crease. Each pane scrolls on its own.
//   Home: the drop and status on the left, Alerts on the right (an alert opens on the right).
//   Theme: the app's look and lining up on the left, the drop's look on the right.
//   Gestures: the list on the left, the chosen gesture's choices on the right.
//   Apps: how-to on the left, your apps on the right. Settings: split in two.
// - The tab bar becomes a rail on the side at mid-height, where your thumb rests when you hold
//   the phone open. Theme > App > "Tabs when unfolded" puts it on the left or right edge.
// - On every screen, you can now scroll from anywhere, including the empty sides.
// The cover screen looks exactly like before. Needs the step 14 Gestures.kt.
//
// STEP 13 (version 18): a Gestures tab (the pages themselves are in Gestures.kt), and each
// gesture opens its own page to pick what it does.
//
// STEP 12 (version 17): every page title (and the line under it) is centred, and the app's
// background has the same soft glow at the top as the icon, in your app color.
//
// STEP 11 (version 16): Home starts with Drop's logo (the icon and the word "drop" side by
// side, centred) and "Notifications that fall from the camera." under it, instead of the
// plain title. Needs the new DropLogo.kt file.
//
// STEP 10, PART 2 (version 15b): the strip behind the phone's Back / Home buttons now
// follows the app's light or dark mode instead of staying white.
//
// STEP 10, PART 2 (version 15):
// - The second tab is now "Theme". At its top: Appearance (System / Dark / Light) and the app
//   color. The app follows the phone's dark mode unless you pick Dark or Light.
// - Card, Stacking pill and Second pill each have their own container with a live preview on
//   top that changes as you move the sliders and switches.
// Everything else is the same as version 14. Needs the step 10 part 2 AlertScreens.kt.
//
// STEP 10 (version 14): a new look for the app. Same pages and the same settings as
// version 13, just tidier:
// - Every page has a big title with a short line under it, and inner pages have a "‹ Back"
//   chip above the title.
// - Home starts with a card showing a little drop hanging from the camera, the on/off switch,
//   and Sample / Dismiss. The three permissions share one status card that shrinks to a
//   single green line when everything is on.
// - Lining up has an arrow pad with the camera in the middle (tap it for a sample), and
//   − / + buttons for the camera size.
// - Setup has a progress bar, a big icon on each page, the how-to text in its own card, and
//   wide Back / Next buttons.
// - Apps shows each app's icon (or its first letter if Android hides the icon from Drop).
//
// HOW TO USE THIS FILE
// 1. In MainActivity.kt, leave the first "package" line alone.
// 2. Delete everything below it and paste everything from this file.
//    (If Android Studio acts up when you paste, use Edit > Paste Special > Paste as Plain Text.)
// It needs the step 10 AlertScreens.kt too (that's where DropButton and the colors live).
//
// THE SCREENS
// The floating bar at the bottom has four tabs:
// - Home: the drop card, the status card, then the Alerts list (in AlertScreens.kt).
//   Tap an alert to open its own page.
// - Theme: light/dark and app color, lining up with the camera, and how the drop itself looks
//   (card, stacking pill, second pill), each with a preview.
// - Apps: the Samsung banners check.
// - Settings: stack size, silent notifications, permissions, reset, and run setup again.
// Setup is eight pages. The phone's Back button goes back a page.
//
// TUNING KNOBS
// - TOP_SPACE: empty space above the page title, so the drop doesn't cover anything.
// - BOTTOM_SPACE: empty space below the content, so the bottom bar doesn't cover it.
// - CONTENT_MAX_WIDTH: keeps things from stretching too wide.
// - WIDE_MIN_WIDTH / WIDE_MIN_HEIGHT: how big the screen must be (dp) for the two-pane layout.
//   The inner screen is about 880 dp wide; the cover screen about 410.
// - RAIL_HEIGHT: where the side rail sits. 0 = middle, -1 = top, 1 = bottom.
// - RAIL_HEIGHT_TURNED: the same, while the open phone is turned sideways. The crease then
//   runs across the middle, so the rail sits lower, below it, where your hands rest.
// - RAIL_BUTTON: the size of each round tab button on the rail.
// - HINGE_GAP: extra room on each side of the hinge, so nothing touches the crease.
// - FOLD_ANIMATION_MS: how long one fold/unfold animation loop takes in setup.
// - STAGE_REST_MS / STAGE_ARRIVE_MS / STAGE_HOLD_MS / STAGE_LEAVE_MS: the Home picture's loop (STEP 28c).
// - Colors: Ink and APP_COLORS at the top of AlertScreens.kt.
// - PREVIEW_LEVEL: how full the ring is in the second pill preview (0.6 = 60%).
// - HOLD_START_MS: how long to hold an arrow (or − / +) before it starts repeating.
// - HOLD_FIRST_GAP_MS / HOLD_FASTEST_MS: the time between steps when repeating starts, and
//   the shortest it gets. HOLD_SPEED_UP: how quickly it gets there (0.9 = each gap is 90% of
//   the one before; closer to 1 = speeds up more slowly).
// - HOLD_BOOST_AFTER / HOLD_BOOST_STEPS: after this many repeats, each step moves this many
//   dp at once (1 dp steps only), for long trips across the unfolded screen.

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.CropLandscape
import androidx.compose.material.icons.rounded.Adjust
import androidx.compose.material.icons.rounded.BatteryChargingFull
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Surface
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult   // STEP 23
import androidx.activity.result.contract.ActivityResultContracts     // STEP 23
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.key
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import android.view.HapticFeedbackConstants
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha   // STEP 28c
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity   // STEP 25
import androidx.compose.ui.text.SpanStyle   // STEP 25
import androidx.compose.ui.text.buildAnnotatedString   // STEP 25
import androidx.compose.ui.text.withStyle   // STEP 25
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.WindowCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val FOLD_ANIMATION_MS = 2800
private val TOP_SPACE = 86.dp        // STEP 21: was 132; every tab's title (and Home's logo) sits closer to the top
private val HOME_TOP_SPACE = TOP_SPACE  // STEP 21: Home's own space, if you want it different from the other tabs
private val BACK_TOP_SPACE = 86.dp   // STEP 21: pages with a Back chip keep where they were (the chip is in this space)
private val BOTTOM_SPACE = 120.dp
private val CONTENT_MAX_WIDTH = 560.dp
private const val PREVIEW_LEVEL = 0.68f
private const val HOLD_START_MS = 350L
private const val HOLD_FIRST_GAP_MS = 140f
private const val HOLD_FASTEST_MS = 35f
private const val HOLD_SPEED_UP = 0.9f
private const val HOLD_BOOST_AFTER = 30
private const val HOLD_BOOST_STEPS = 3
private const val WIDE_MIN_WIDTH = 600
private const val WIDE_MIN_HEIGHT = 480
private const val RAIL_HEIGHT = 0f
private const val RAIL_HEIGHT_TURNED = 0.85f
private val RAIL_BUTTON = 52.dp
private val HINGE_GAP = 14.dp
// Room kept free beside the rail (the rail plus a little gap).
private val RAIL_SPACE = RAIL_BUTTON + 12.dp + 14.dp + 10.dp
// Space under the content on the inner screen, where there's no bottom bar.
private val WIDE_BOTTOM_SPACE = 56.dp

// Which part of the screen a page is drawn in. FULL = the whole screen (the cover screen, and
// setup everywhere). LEFT / RIGHT = one pane of the unfolded screen.
enum class Pane { FULL, LEFT, RIGHT }
val LocalPane = compositionLocalOf { Pane.FULL }
// false while setup shows on the unfolded screen (no rail there, so no room kept for it).
val LocalHasRail = compositionLocalOf { true }

// Which edge the rail sits on when unfolded. Saved with the app's theme settings.
object WideLayout {
    var railRight by mutableStateOf(false)
        private set

    fun load(context: Context) {
        railRight = prefs(context).getBoolean("rail_right", false)
    }

    fun setRailRight(context: Context, right: Boolean) {
        railRight = right
        prefs(context).edit().putBoolean("rail_right", right).apply()
    }

    private fun prefs(context: Context) = context.getSharedPreferences("drop_app", Context.MODE_PRIVATE)
}

// The pages of the app. The first four are the tabs on the bottom bar.
private const val HOME = "home"
private const val LOOK = "look"
private const val APPS = "apps"
private const val SETTINGS = "settings"
private const val SETUP = "setup"
private const val LINE_UP = "line_up"
private const val ALERT = "alert"
private const val GESTURES = "gestures"
private const val GESTURE_PICK = "gesture_pick"
private const val TOUR = "tour"   // STEP 30: the tour on its own (after the update, or Replay the tour)
private val TABS = listOf(HOME, LOOK, GESTURES, APPS, SETTINGS)

// The setup pages, in order.
private const val SETUP_WELCOME = 0
private const val SETUP_ACCESS = 1
private const val SETUP_OVERLAY = 2
private const val SETUP_ACCESSIBILITY = 3
private const val SETUP_COVER = 4
private const val SETUP_INNER = 5
private const val SETUP_BANNERS = 6
private const val SETUP_TOUR = 7   // STEP 30
private const val SETUP_DONE = 8
private const val SETUP_PAGES = 9

// Drop's privacy policy (opened from Settings and from the Accessibility screen).
const val PRIVACY_POLICY_URL = "https://gist.github.com/FrankVazquezSE/c7ec3f99cd17bd127a765dcea366d0bb"

// Buttons that open the phone's Settings app (they live in MainActivity, which can open them).
class Openers(
    val notificationAccess: () -> Unit,
    val appearOnTop: () -> Unit,
    val accessibility: () -> Unit,
    val dropAppInfo: () -> Unit,
    val appNotifications: (String) -> Unit
)

class MainActivity : ComponentActivity() {
    // Both checked every time you come back to the app.
    private var accessOn by mutableStateOf(true)
    private var overlayOn by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DropSettings.load(this)
        Ink.load(this)      // dark or light, and the app color
        Gestures.load(this) // what each camera gesture does
        WideLayout.load(this) // which edge the tabs sit on when unfolded
        Alerts.load(this)   // after DropSettings: Notifications borrows "Stays open for" from it
        Tour.load(this)     // STEP 30: whether the tour has been seen
        val openers = Openers(
            notificationAccess = { openNotificationAccess() },
            appearOnTop = {
                open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    || open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
            },
            accessibility = { open(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            dropAppInfo = {
                open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            },
            appNotifications = { pkg -> openAppNotifications(pkg) }
        )
        setContent {
            DropApp(accessOn = accessOn, overlayOn = overlayOn, systemOpeners = openers)
        }
    }

    override fun onResume() {
        super.onResume()
        accessOn = NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)
        overlayOn = Settings.canDrawOverlays(this)
        Ink.refresh(this)
        checkScreen()
    }

    // In case Android keeps this screen open through a fold instead of restarting it.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Ink.refresh(this)   // in case the phone's dark mode changed
        checkScreen()
    }

    // Opens a Settings page. Returns false if this phone doesn't have that page.
    private fun open(intent: Intent): Boolean = try {
        startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }

    // Tries to open Drop's own Notification access switch. If the phone can't, opens the list
    // of all apps with notification access instead.
    private fun openNotificationAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val direct = Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
                Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                ComponentName(this, NotificationLogger::class.java).flattenToString()
            )
            if (open(direct)) return
        }
        open(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    // Opens another app's notification settings (where Samsung keeps its Pop-up switch).
    private fun openAppNotifications(pkg: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
            if (open(i)) return
        }
        open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))
    }

    // Works out whether Drop is open on the cover screen or the inner one, so the arrows save
    // to the right screen. (Folding or unfolding restarts this screen, so this runs again.)
    private fun checkScreen() {
        // STEP 31: the whole screen's size in pixels; its shape says cover or inner.
        val (w, h) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = windowManager.maximumWindowMetrics.bounds
            Pair(b.width().toFloat(), b.height().toFloat())
        } else {
            val dm = resources.displayMetrics
            Pair(dm.widthPixels.toFloat(), dm.heightPixels.toFloat())
        }
        DropSettings.useScreen(DropSettings.screenFor(w, h))
    }
}

// ---------------------------------------------------------------------------------------
// Sample drops
// ---------------------------------------------------------------------------------------

// Fake notifications for the "Sample" button.
private val sampleNotes = listOf(
    Note("", "Discord", "#lol-classic", "New message from Ezra"),
    Note("", "Messages", "Mom", "Are you streaming tonight?"),
    Note("", "Tesla", "", "Charging complete"),
    Note("", "Messages", "Sam", "Hey, are we still on for tonight? Let me know when you can"),
    Note("", "Spotify", "", "New music from your artists"),
    Note("", "Gmail", "Amazon", "Your order has shipped")
)

private fun show(note: Note) {
    DropFeed.events.tryEmit(DropEvent.Posted(note))
}

// Shows a drop with a message about the setting you just changed. stack = how many drops to
// show at once (more than 1 to see the pill).
private fun previewSetting(message: String, stack: Int = 1) {
    for (i in stack - 1 downTo 1) {
        show(Note("preview-$i", "Drop", "Settings", "Stacked sample $i"))
    }
    show(Note("preview-0", "Drop", "Settings", message))
}

// ---------------------------------------------------------------------------------------
// The app: picks which page to show
// ---------------------------------------------------------------------------------------

@Composable
fun DropApp(accessOn: Boolean, overlayOn: Boolean, systemOpeners: Openers) {
    // true while the "Drop uses Accessibility" screen is showing.
    var askAccessibility by rememberSaveable { mutableStateOf(false) }
    // The same buttons, except "open Accessibility" shows that screen first (Google Play asks
    // for this). Only its Agree button really opens Accessibility settings.
    val openers = remember(systemOpeners) {
        Openers(
            notificationAccess = systemOpeners.notificationAccess,
            appearOnTop = systemOpeners.appearOnTop,
            accessibility = { askAccessibility = true },
            dropAppInfo = systemOpeners.dropAppInfo,
            appNotifications = systemOpeners.appNotifications
        )
    }
    // Dark status bar icons on the light theme, light ones on the dark theme.
    val dark = Ink.dark
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            // Stop Android laying its own see-through grey/white layer behind the Back / Home
            // buttons. Drop paints that strip itself (see the bottom of DropApp).
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
                window.isStatusBarContrastEnforced = false
            }
            val bars = WindowCompat.getInsetsController(window, view)
            bars.isAppearanceLightStatusBars = !dark
            bars.isAppearanceLightNavigationBars = !dark
        }
    }

    // Drop's colors for the standard switches and sliders.
    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = Ink.accent,
                onPrimary = Ink.onAccent,
                background = Ink.bg,
                surface = Ink.surface,
                onSurface = Ink.text
            )
        } else {
            lightColorScheme(
                primary = Ink.accent,
                onPrimary = Ink.onAccent,
                background = Ink.bg,
                surface = Ink.surface,
                onSurface = Ink.text
            )
        }
    ) {
        val setupDone by DropSettings.setupDone.collectAsState()
        // rememberSaveable keeps the page when the phone folds or unfolds (the screen restarts).
        // STEP 30: after the update, people who already finished setup see the tour once.
        var page by rememberSaveable {
            mutableStateOf(
                when {
                    !DropSettings.setupDone.value -> SETUP
                    !Tour.seen.value -> TOUR
                    else -> HOME
                }
            )
        }
        var alertId by rememberSaveable { mutableStateOf("") }
        var gestureKey by rememberSaveable { mutableStateOf("") }
        // Saved on the phone, so setup carries on where it was even if Drop closes on a fold.
        val setupStep by DropSettings.setupStep.collectAsState()

        // The phone's Back button: back a setup page, back out of an inner page, or to Home.
        // On Home it closes the app.
        // Unfolded = a wide screen: two panes and the side rail. Folded = like before.
        val config = LocalConfiguration.current
        val wide = config.screenWidthDp >= WIDE_MIN_WIDTH && config.screenHeightDp >= WIDE_MIN_HEIGHT
        // An alert open in the right pane (unfolded): Back closes it first.
        val alertOpenBeside = wide && alertId.isNotEmpty() && (page == HOME || page == ALERT)
        val canGoBack = when {
            page == SETUP -> setupStep > SETUP_WELCOME || setupDone
            alertOpenBeside -> true
            page == HOME -> false
            else -> true
        }
        BackHandler(enabled = canGoBack) {
            if (page == ALERT || alertOpenBeside) {
                alertId = ""
                page = HOME
                return@BackHandler
            }
            page = when {
                page == SETUP && setupStep > SETUP_WELCOME -> {
                    DropSettings.setSetupStep(setupStep - 1)
                    SETUP
                }
                page == LINE_UP -> LOOK
                page == GESTURE_PICK -> GESTURES
                else -> HOME
            }
        }

        // Back on the Accessibility screen = Not now.
        BackHandler(enabled = askAccessibility) { askAccessibility = false }

        // The page as the unfolded screen shows it: inner pages open beside their list instead.
        val shown = if (wide) when (page) {
            ALERT -> HOME
            GESTURE_PICK -> GESTURES
            LINE_UP -> LOOK
            else -> page
        } else page
        val pickedGesture = gestureKey.ifEmpty { GestureKind.TAP.key }
        val runSetup = {
            DropSettings.setSetupStep(SETUP_WELCOME)
            page = SETUP
        }
        val runTour = { page = TOUR }   // STEP 30: Settings > Replay the tour

        Box(
            modifier = Modifier
                .fillMaxSize()
                .appBackground()
        ) {
            if (wide && page != SETUP && page != TOUR) {
                // ---- Unfolded: two panes that meet at the hinge ----
                Row(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        CompositionLocalProvider(LocalPane provides Pane.LEFT) {
                            when (shown) {
                                LOOK -> ThemeAppPage()
                                GESTURES -> GesturesTab(onPick = { gestureKey = it }, selected = pickedGesture)
                                APPS -> AppsHowToPage()
                                SETTINGS -> SettingsMainPage(accessOn, overlayOn, openers)
                                else -> HomeLeftPage(accessOn, overlayOn, openers)
                            }
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        CompositionLocalProvider(LocalPane provides Pane.RIGHT) {
                            when (shown) {
                                LOOK -> ThemeDropPage()
                                // key(...) starts the choices fresh for each gesture you tap.
                                GESTURES -> key(pickedGesture) { GesturePickerPage(pickedGesture, onBack = null) }
                                APPS -> AppsListPage(openers)
                                SETTINGS -> SettingsMorePage(onRunSetup = runSetup, onTour = runTour)
                                else -> if (alertId.isEmpty()) {
                                    AlertsPage(onOpen = { alertId = it })
                                } else {
                                    key(alertId) { AlertDetail(alertId, onBack = { alertId = "" }) }
                                }
                            }
                        }
                    }
                }
            } else {
                when (page) {
                    SETUP -> SetupPage(
                        step = setupStep,
                        accessOn = accessOn,
                        overlayOn = overlayOn,
                        openers = openers,
                        onStep = { DropSettings.setSetupStep(it) },
                        onFinish = {
                            DropSettings.setSetupDone(true)
                            DropSettings.setSetupStep(SETUP_WELCOME)
                            Tour.markSeen()   // STEP 30
                            page = HOME
                        }
                    )
                    // STEP 30: the tour on its own. Finishing, skipping or Back on the first
                    // lesson all go Home, and it won't show by itself again.
                    TOUR -> TourScreen(
                        inSetup = false,
                        onBack = {
                            Tour.markSeen()
                            page = HOME
                        },
                        onFinish = {
                            Tour.markSeen()
                            page = HOME
                        }
                    )
                    LINE_UP -> Page(
                        "Line up",
                        centered = false,
                        subtitle = "Move the drop onto the camera, then size it to cover the hole.",
                        onBack = { page = LOOK },
                        backLabel = "Theme",
                        bottomSpace = 40.dp
                    ) {
                        LineUpPanel()
                        DropButton("Done", onClick = { page = LOOK }, modifier = Modifier.fillMaxWidth())
                    }
                    ALERT -> AlertDetail(alertId, onBack = {
                        alertId = ""
                        page = HOME
                    })
                    GESTURES -> GesturesTab(onPick = { picked ->
                        gestureKey = picked
                        page = GESTURE_PICK
                    })
                    GESTURE_PICK -> GesturePickerPage(gestureKey, onBack = { page = GESTURES })
                    LOOK -> LookTab(onLineUp = { page = LINE_UP })
                    APPS -> AppsTab(openers)
                    SETTINGS -> SettingsTab(
                        accessOn = accessOn,
                        overlayOn = overlayOn,
                        openers = openers,
                        onRunSetup = runSetup,
                        onTour = runTour
                    )
                    else -> HomeTab(
                        accessOn = accessOn,
                        overlayOn = overlayOn,
                        openers = openers,
                        onOpenAlert = { id ->
                            alertId = id
                            page = ALERT
                        }
                    )
                }
            }

            // A solid strip behind the phone's Back / Home buttons, in the app's own color.
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsBottomHeight(WindowInsets.navigationBars)
                    .background(Ink.bg)
            )

            val tabs = dropTabs(HOME, LOOK, GESTURES, APPS, SETTINGS)
            // Turned sideways from how the screen normally sits (unfolded: the crease is then
            // across the middle instead of down it).
            val rotation = LocalView.current.display?.rotation ?: Surface.ROTATION_0
            val turned = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270
            if (wide && page != SETUP && page != TOUR) {
                // The rail on the side, at thumb height.
                DropNavRail(
                    tabs = tabs,
                    selected = shown,
                    onSelect = { page = it },
                    modifier = Modifier
                        .align(BiasAlignment(if (WideLayout.railRight) 1f else -1f, if (turned) RAIL_HEIGHT_TURNED else RAIL_HEIGHT))
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp)
                )
            } else if (page in TABS) {
                DropNavBar(
                    tabs = tabs,
                    selected = page,
                    onSelect = { page = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp)
                )
            }

            // On top of everything: why Drop uses Accessibility, before Android's page opens.
            if (askAccessibility) {
                AccessibilityDisclosure(
                    onAgree = {
                        askAccessibility = false
                        systemOpeners.accessibility()
                    },
                    onNotNow = { askAccessibility = false }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------
// "Drop uses Accessibility" (Google Play's prominent disclosure)
// ---------------------------------------------------------------------------------------

// Shown every time before Drop opens Accessibility settings. Nothing opens until Agree.
@Composable
fun AccessibilityDisclosure(onAgree: () -> Unit, onNotNow: () -> Unit) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.bg)
            // Stops taps reaching the page underneath.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Page(
            "Drop uses Accessibility",
            bottomSpace = 32.dp,
            header = { StepBadge(Icons.Rounded.Accessibility, Ink.accent) }
        ) {
            Info(
                "Drop uses Android's Accessibility service (the AccessibilityService API) for its " +
                    "main features. Here's exactly what it's used for:"
            )
            InkCard {
                WelcomeRow(
                    Icons.Rounded.Layers,
                    "Draw the drop on top",
                    "Shows the drop and its cards around the camera, above other apps and the status bar."
                )
                RowLine()
                WelcomeRow(
                    Icons.Rounded.MusicNote,
                    "The music player",
                    "Lets you tap play, pause and skip on the music player in the drop."
                )
                RowLine()
                WelcomeRow(
                    Icons.Rounded.TouchApp,
                    "Camera gestures",
                    "Notices taps and swipes on the camera area to run the actions you picked."
                )
            }
            InkCard {
                WelcomeRow(
                    Icons.Rounded.Lock,
                    "What Drop doesn't do",
                    "Drop doesn't read what's on your screen or what you type in other apps. " +
                        "Nothing it gets through Accessibility is collected, stored or shared. " +
                        "It all stays on your phone."
                )
            }
            Small(
                "Tap Agree to open Accessibility settings, then switch Drop on. You can turn it off " +
                    "any time in Settings > Accessibility > Installed apps > Drop. Without it, " +
                    "notifications still drop, but the music player buttons and camera gestures won't work."
            )
            DropButton("Agree", onClick = onAgree, modifier = Modifier.fillMaxWidth())
            DropButton("Not now", onClick = onNotNow, kind = ButtonKind.TONAL, modifier = Modifier.fillMaxWidth())
            DropButton(
                "Privacy policy",
                onClick = { openLink(context, PRIVACY_POLICY_URL) },
                kind = ButtonKind.QUIET,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// Opens a web address in the browser. Does nothing if there's no browser.
fun openLink(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
    }
}

// The tab bar standing up, for the side of the unfolded screen. Round buttons, the chosen one
// filled with your app color.
@Composable
fun DropNavRail(tabs: List<NavTab>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Ink.navBg)
            .border(1.dp, Ink.line, RoundedCornerShape(50))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (tab in tabs) {
            val on = tab.id == selected
            Box(
                modifier = Modifier
                    .size(RAIL_BUTTON)
                    .clip(CircleShape)
                    .background(if (on) Ink.accent else Color.Transparent)
                    .clickable { onSelect(tab.id) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    tab.icon,
                    contentDescription = tab.label,
                    tint = if (on) Ink.onAccent else Ink.faint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// A scrolling column with the page title, used by every page.
// centered = true for setup (everything in the middle), false for the tabs (left-aligned).
// subtitle = a grey line under the title. onBack = shows a "‹ backLabel" chip above the title.
// header = anything to show above the title (setup puts its progress bar and icon there).
// hero = shown instead of the title (Home puts the logo there).
@Composable
fun Page(
    title: String,
    centered: Boolean = true,
    bottomSpace: Dp = BOTTOM_SPACE,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backLabel: String = "Back",
    header: @Composable ColumnScope.() -> Unit = {},
    hero: (@Composable ColumnScope.() -> Unit)? = null,
    topSpace: Dp = TOP_SPACE,   // STEP 21: Home uses HOME_TOP_SPACE
    content: @Composable ColumnScope.() -> Unit
) {
    val pane = LocalPane.current
    val wide = pane != Pane.FULL
    // Room for the rail on its side, and a little room at the hinge.
    val hasRail = LocalHasRail.current
    val railLeft = hasRail && !WideLayout.railRight
    val railRight = hasRail && WideLayout.railRight
    val padStart = when (pane) {
        Pane.LEFT -> if (railLeft) RAIL_SPACE else 20.dp
        Pane.RIGHT -> HINGE_GAP
        Pane.FULL -> 0.dp
    }
    val padEnd = when (pane) {
        Pane.LEFT -> HINGE_GAP
        Pane.RIGHT -> if (railRight) RAIL_SPACE else 20.dp
        Pane.FULL -> 0.dp
    }
    // The scrolling part fills the whole screen (or pane), so you can scroll from the empty
    // sides too. The content inside stays at a comfortable width in the middle.
    Column(
        modifier = Modifier
            .fillMaxSize()
            // On the unfolded screen the glow is drawn once behind both panes instead.
            .then(if (wide) Modifier else Modifier.appBackground())
            // Stop above the phone's Back / Home buttons, so the last button isn't hidden
            // behind them.
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = padStart, end = padEnd),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = CONTENT_MAX_WIDTH)
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    // The back chip goes in the empty space, so the title stays where it was.
                    top = if (onBack != null) BACK_TOP_SPACE else topSpace,
                    // No bottom bar on the unfolded screen, so less room is needed there.
                    bottom = if (wide) minOf(bottomSpace, WIDE_BOTTOM_SPACE) else bottomSpace
                ),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onBack != null) BackChip(backLabel, onBack)
            header()
            // hero = something that takes the title's place (Home's logo).
            // The title is always centred, so your eyes don't jump from side to side.
            if (hero != null) hero() else Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Text(
                    title,
                    color = Ink.text,
                    fontSize = if (centered) 26.sp else 34.sp,
                    lineHeight = if (centered) 32.sp else 40.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (centered) 0.sp else (-0.5).sp,
                    textAlign = TextAlign.Center
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        subtitle,
                        color = Ink.faint,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            content()
        }
    }
}

// "‹ Alerts" above an inner page's title.
@Composable
private fun BackChip(label: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .background(Ink.surface)
            .clickable(onClick = onBack)
            .padding(start = 6.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = Ink.accent)
        Text(label, color = Ink.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Centred body text for setup.
@Composable
private fun Info(text: String, color: Color = Ink.soft) {
    Text(text, color = color, fontSize = 16.sp, lineHeight = 23.sp, textAlign = TextAlign.Center)
}

// Small grey centred text for setup.
@Composable
private fun Small(text: String) {
    Text(text, color = Ink.faint, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
}

// Grey help text for the left-aligned tabs.
@Composable
private fun Help(text: String) {
    Text(text, color = Ink.faint, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(start = 6.dp))
}

// A card with a light bulb and a few lines of "how to" text.
@Composable
private fun HowToCard(vararg lines: String) {
    InkCard {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Ink.warn, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("How to", color = Ink.warn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
            }
            for (line in lines) {
                Text(line, color = Ink.soft, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
    }
}

// A row in a card that opens something: icon, title, grey line, and an arrow.
@Composable
private fun NavRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit, tint: Color = Ink.accent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(icon, tint)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Ink.faint)
    }
}

// ---------------------------------------------------------------------------------------
// Home tab
// ---------------------------------------------------------------------------------------

@Composable
fun HomeTab(
    accessOn: Boolean,
    overlayOn: Boolean,
    openers: Openers,
    onOpenAlert: (String) -> Unit
) {
    Page("Drop", centered = false, hero = { DropHeader() }, topSpace = HOME_TOP_SPACE) {
        HomeTop(accessOn, overlayOn, openers)
        AlertsSection(onOpen = onOpenAlert)
    }
}

// Unfolded, left pane: the logo, the drop card and the status card.
@Composable
fun HomeLeftPage(accessOn: Boolean, overlayOn: Boolean, openers: Openers) {
    Page("Drop", centered = false, hero = { DropHeader() }, topSpace = HOME_TOP_SPACE) {
        HomeTop(accessOn, overlayOn, openers)
    }
}

// Unfolded, right pane: the Alerts list. (hero = {} leaves the big title out.)
@Composable
fun AlertsPage(onOpen: (String) -> Unit) {
    Page("Alerts", centered = false, hero = {}) {
        AlertsSection(onOpen = onOpen)
    }
}

// The drop card (switch, Sample, Dismiss) and the status card.
@Composable
private fun HomeTop(accessOn: Boolean, overlayOn: Boolean, openers: Openers) {
    var nextIndex by remember { mutableIntStateOf(0) }
    val on by DropSettings.enabled.state.collectAsState()

        InkCard {
            DropStage(on, 132.dp, Modifier.fillMaxWidth())   // STEP 28c
            Column(
                Modifier.padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SwitchRow(
                    label = if (on) "Drop is on" else "Drop is paused",
                    help = if (on) "Notifications and alerts drop from the camera." else "Nothing new will drop. Sample still works.",
                    checked = on,
                    onChange = { DropSettings.set(DropSettings.enabled, it) }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DropButton(
                        "Sample",
                        onClick = {
                            val sample = sampleNotes[nextIndex % sampleNotes.size]
                            show(sample.copy(key = "sample-$nextIndex"))
                            nextIndex++
                        },
                        icon = Icons.Rounded.PlayArrow,
                        modifier = Modifier.weight(1f)
                    )
                    DropButton(
                        "Dismiss",
                        onClick = { DropFeed.events.tryEmit(DropEvent.DismissTop) },
                        icon = Icons.Rounded.Close,
                        kind = ButtonKind.TONAL,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        StatusCard(accessOn, overlayOn, openers)
}

// The little picture at the top of Home (and on setup's first page).
// STEP 28c: it now shows the real drop: the liquid card in your finish (Black gloss or Smoked
// glass), your Card height and corners, and your Drop style (Pour from the top of the box,
// which stands for the top of the screen, or the round loop From the camera). Instead of
// bobbing, it plays the real arrival on a loop: empty for a moment, the drop arrives, holds,
// goes back, and again. The words and Drop's logo fade in once the card has grown.
// Switched off, it's just the camera with "Drop is paused" under it.
// The shape comes from DropOverlay (liquidDrop, cameraCut, drawLiquidFinish), so it's the
// same drawing as the real drop. Knobs: STAGE_REST_MS, STAGE_ARRIVE_MS, STAGE_HOLD_MS,
// STAGE_LEAVE_MS, STAGE_CAMERA_Y.
@Composable
private fun DropStage(on: Boolean, height: Dp, modifier: Modifier = Modifier) {
    val cardHeightSet by DropSettings.cardHeight.state.collectAsState()
    val corner by DropSettings.cardCorner.state.collectAsState()
    val finish by DropSettings.cardFinish.state.collectAsState()
    val style by DropSettings.dropStyle.state.collectAsState()
    val fromCamera = style == DROP_STYLE_CAMERA

    // One loop of the whole show, in milliseconds.
    val cycle = STAGE_REST_MS + STAGE_ARRIVE_MS + STAGE_HOLD_MS + STAGE_LEAVE_MS
    val transition = rememberInfiniteTransition(label = "stage")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = cycle.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(cycle, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock"
    )
    // progress: 0 = nothing, 1 = flowed down, 2 = bead, 3 = the full card (like the real drop).
    val t = clock
    val progress = if (!on) 0f else when {
        t < STAGE_REST_MS -> 0f
        t < STAGE_REST_MS + STAGE_ARRIVE_MS ->
            3f * FastOutSlowInEasing.transform((t - STAGE_REST_MS) / STAGE_ARRIVE_MS)
        t < STAGE_REST_MS + STAGE_ARRIVE_MS + STAGE_HOLD_MS -> 3f
        else -> 3f * (1f - FastOutSlowInEasing.transform(
            ((t - STAGE_REST_MS - STAGE_ARRIVE_MS - STAGE_HOLD_MS) / STAGE_LEAVE_MS).coerceIn(0f, 1f)
        ))
    }

    // Sizes in dp, the same as the real drop where it matters.
    val camY = STAGE_CAMERA_Y
    val camR = 7f                                  // the 14 dp camera dot
    val restingTop = camY + camR + (if (fromCamera) 3f else 8f)   // like CAMERA_WAIST_BELOW / LIQUID_WAIST_BELOW
    val cardH = minOf(cardHeightSet.toFloat(), height.value - restingTop - 8f).coerceAtLeast(30f)
    val textAlpha = ((progress - 2.6f) / 0.4f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .height(height)
            .background(Brush.verticalGradient(listOf(Ink.stageTop, Ink.surface))),
        contentAlignment = Alignment.TopCenter
    ) {
        if (on && progress > 0f) {
            Canvas(Modifier.matchParentSize()) {
                val u = density
                val cx = size.width / 2f
                val cy = camY * u
                val waistHalf = (camR + 5f) * u           // 5 dp of black round the camera
                val beadHalf = waistHalf + 6f * u
                val top = restingTop * u
                val topEdge = if (fromCamera) cy - waistHalf else 0f
                val targetW = minOf(size.width * 0.84f, 300f * u)
                val targetH = cardH * u
                val targetCorner = corner * u

                val swell = progress.coerceIn(0f, 1f)
                val fall = (progress - 1f).coerceIn(0f, 1f)
                val spread = (progress - 2f).coerceIn(0f, 1f)
                val beadGrow = FastOutSlowInEasing.transform(fall)
                val beadNow = waistHalf + (beadHalf - waistHalf) * beadGrow
                val beadMid = (top - waistHalf) + (beadHalf + waistHalf) * beadGrow
                val w = when {
                    spread > 0f -> 2f * beadHalf + (targetW - 2f * beadHalf) * spread
                    fall > 0f -> 2f * beadNow
                    else -> 2f * waistHalf
                }
                val h = when {
                    spread > 0f -> 2f * beadHalf + (targetH - 2f * beadHalf) * spread
                    fall > 0f -> 2f * beadNow
                    else -> 0f
                }
                val cardTop = when {
                    spread > 0f -> top
                    fall > 0f -> beadMid - beadNow
                    else -> topEdge + (top - topEdge) * swell
                }
                val bottom = cardTop + h
                val c = minOf(h / 2f, w / 2f, beadHalf + (targetCorner - beadHalf) * spread)
                val hasBody = fall > 0f || spread > 0f
                var path = liquidDrop(
                    cx = cx, topEdge = topEdge, waistHalf = waistHalf,
                    shoulder = if (fromCamera) 0f else 14f * u,
                    joint = (if (fromCamera) 8f else 14f) * u,
                    tongueEnd = if (hasBody) cardTop + minOf(h / 2f, 2f * waistHalf) else cardTop,
                    hasBody = hasBody,
                    bodyTop = cardTop, bottom = bottom, bodyHalf = w / 2f, corner = c
                )
                if (fromCamera) {
                    path = cameraCut(path, cx, topEdge, waistHalf, waistHalf, size.width + size.height + 1000f)
                }
                drawLiquidFinish(path, finish, cx - w / 2f, cardTop, w, h, u)
            }
        }
        // The camera, on top.
        Box(Modifier.padding(top = (camY - camR).dp)) { CameraDot() }
        if (on) {
            // The words and Drop's logo, fading in once the card is there.
            Row(
                modifier = Modifier
                    .padding(top = restingTop.dp)
                    .widthIn(max = 300.dp)
                    .fillMaxWidth(0.84f)
                    .height(cardH.dp)
                    .alpha(textAlpha)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DropIcon(minOf(36f, cardH - 14f).coerceAtLeast(20f).dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Messages · Mom", color = Ink.onDrop, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Are you streaming tonight?", color = Ink.onDropFaint, fontSize = 12.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Text(
                "Drop is paused", color = Ink.onDropFaint, fontSize = 13.sp,
                modifier = Modifier.padding(top = (camY + camR + 12f).dp)
            )
        }
    }
}

// STEP 28c: the Home picture's timing (milliseconds) and where its camera sits (dp from the top).
private const val STAGE_REST_MS = 700       // empty, before the drop arrives
private const val STAGE_ARRIVE_MS = 750     // arriving (the real drop: 750 Pour, 620 From the camera)
private const val STAGE_HOLD_MS = 3000      // the card staying open
private const val STAGE_LEAVE_MS = 600      // going back
private const val STAGE_CAMERA_Y = 12f

// Notification access, Appear on top and Accessibility in one card.
// compactWhenFine = true: when all three are on, it's just one green line.
@Composable
fun StatusCard(accessOn: Boolean, overlayOn: Boolean, openers: Openers, compactWhenFine: Boolean = true) {
    val listening by DropFeed.connected.collectAsState()
    val lifted by DropAccessibility.current.collectAsState()
    val liftedOn = lifted != null
    val allFine = accessOn && listening && overlayOn && liftedOn

    InkCard {
        if (allFine && compactWhenFine) {
            StatusRow(
                title = "Everything's on",
                detail = "Listening for notifications, drawing on top, and above the status bar.",
                ok = true
            )
        } else {
            StatusRow(
                title = "Notification access",
                detail = when {
                    !accessOn -> "Off, so Drop can't see notifications."
                    !listening -> "On, but the listener hasn't started. If this stays, switch Drop's access off and on again."
                    else -> "Listening for notifications."
                },
                ok = accessOn && listening,
                fixLabel = if (accessOn) "Open" else "Turn on",
                onFix = openers.notificationAccess
            )
            RowLine()
            StatusRow(
                title = "Appear on top",
                detail = if (overlayOn) "Drop can draw over other apps." else "Needed to draw the drop over other apps.",
                ok = overlayOn,
                fixLabel = "Allow",
                onFix = openers.appearOnTop
            )
            RowLine()
            StatusRow(
                title = "Above the status bar",
                detail = if (liftedOn) {
                    "On in Accessibility, so you can tap the pill on the camera row."
                } else {
                    "Optional. In Accessibility: Installed apps > Drop > on > Allow. Greyed out? " +
                        "App info > ⋮ > Allow restricted settings."
                },
                ok = liftedOn,
                fixLabel = "Open",
                onFix = openers.accessibility
            )
        }
    }
}

// One line of the status card: a green tick or a yellow "!", the name, a grey line, and a
// button to fix it if it's off.
@Composable
private fun StatusRow(title: String, detail: String, ok: Boolean, fixLabel: String = "", onFix: () -> Unit = {}) {
    val color = if (ok) Ink.good else Ink.warn
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (ok) Icons.Rounded.Check else Icons.Rounded.PriorityHigh,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = if (ok) Ink.faint else Ink.soft, fontSize = 13.sp, lineHeight = 18.sp)
        }
        if (!ok && fixLabel.isNotEmpty()) {
            Spacer(Modifier.width(10.dp))
            DropButton(fixLabel, onClick = onFix, small = true)
        }
    }
}

// ---------------------------------------------------------------------------------------
// Theme tab: light or dark, app color, lining up, and how the drop itself looks
// ---------------------------------------------------------------------------------------

@Composable
fun LookTab(onLineUp: () -> Unit) {
    Page("Theme", centered = false, subtitle = THEME_SUBTITLE) {
        // STEP 22: a grid of tiles, like Alerts on Home. Tap one and it opens in place.
        ThemeGrid(listOf(appTile(), cardTile(), stackTile(), secondPillTile()))
        LineUpCard(onLineUp)
    }
}

private const val THEME_SUBTITLE = "How the app and the drop look. Drop changes show a sample on the real drop."

// Unfolded, left pane: the app's look, and lining up right there (no separate page).
// (STEP 22b: as tiles too, like the right pane.)
@Composable
fun ThemeAppPage() {
    Page("Theme", centered = false, subtitle = THEME_SUBTITLE) {
        ThemeGrid(listOf(appTile(), lineUpTile()))
    }
}

// Unfolded, right pane: how the drop itself looks, as tiles.
@Composable
fun ThemeDropPage() {
    Page("Theme", centered = false, hero = {}) {
        ThemeGrid(listOf(cardTile(), stackTile(), secondPillTile()))
    }
}

// "Line up with the camera" (opens its page) and the blue ring switch.
@Composable
private fun LineUpCard(onLineUp: () -> Unit) {
    val screen by DropSettings.screen.collectAsState()
    val nudgeX by DropSettings.offsetX.collectAsState()
    val nudgeY by DropSettings.offsetY.collectAsState()
    val camW by DropSettings.cameraWidth.collectAsState()
    val camH by DropSettings.cameraHeight.collectAsState()
    InkCard {
        NavRow(
            icon = Icons.Rounded.CenterFocusStrong,
            title = "Line up with the camera",
            subtitle = "${screenName(screen)} · x ${nudgeText(nudgeX)}, y ${nudgeText(nudgeY)} · camera $camW × $camH dp",
            onClick = onLineUp
        )
        // STEP 26k: the "Blue ring around the camera" switch is removed.
    }
}

// The App container's rows: appearance, app color, and the tabs' edge when unfolded.
@Composable
private fun AppLookRows() {
    val context = LocalContext.current
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Ink.accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("Appearance", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Segmented(
            options = listOf("System", "Dark", "Light"),
            selected = Ink.mode,
            onSelect = { Ink.setMode(context, it) },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            if (Ink.mode == THEME_SYSTEM) "Follows your phone's dark mode setting." else "Always ${if (Ink.dark) "dark" else "light"}, whatever the phone is set to.",
            color = Ink.faint, fontSize = 13.sp
        )
    }
    RowLine()
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "App color", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            ValueChip(APP_COLORS[Ink.colorIndex].name)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            APP_COLORS.forEachIndexed { i, c ->
                val picked = i == Ink.colorIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(if (Ink.dark) c.dark else c.light)
                        .border(if (picked) 3.dp else 0.dp, if (picked) Ink.text else Color.Transparent, CircleShape)
                        .clickable { Ink.setColor(context, i) }
                )
            }
        }
    }
    RowLine()
    // Which edge the tabs sit on when the phone is open.
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.TabletAndroid, contentDescription = null, tint = Ink.accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("Tabs when unfolded", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Segmented(
            options = listOf("Left edge", "Right edge"),
            selected = if (WideLayout.railRight) 1 else 0,
            onSelect = { WideLayout.setRailRight(context, it == 1) },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "On the inner screen the tabs stand up on the side, where your thumb rests.",
            color = Ink.faint, fontSize = 13.sp
        )
    }
}

// ---------------------------------------------------------------------------------------
// STEP 22: the Theme grid. Each tile shows a tiny picture of what it changes, its name and
// how it's set. Tap one and it grows open in place (the others shrink to chips above and
// below it), showing its preview and settings. Tap the black pill on top or ✕ to close it.
// ---------------------------------------------------------------------------------------

private const val THEME_TILE_HEIGHT = 128   // dp
private const val THEME_TILE_GAP = 10       // dp
private const val THEME_GROW_MS = 320

private class ThemeTile(
    val title: String,
    val icon: ImageVector,
    val summary: @Composable () -> String,
    val mini: @Composable () -> Unit,
    val content: @Composable ColumnScope.() -> Unit
)

@Composable
private fun ThemeGrid(tiles: List<ThemeTile>) {
    var openTitle by rememberSaveable { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .animateContentSize(tween(THEME_GROW_MS))
    ) {
        Crossfade(targetState = openTitle, animationSpec = tween(THEME_GROW_MS / 2), label = "theme") { title ->
            val open = tiles.firstOrNull { it.title == title }
            Column(verticalArrangement = Arrangement.spacedBy(THEME_TILE_GAP.dp)) {
                if (open == null) {
                    for (row in tiles.chunked(2)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(THEME_TILE_GAP.dp)) {
                            for (t in row) ThemeTileView(t, Modifier.weight(1f)) { openTitle = t.title }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    val i = tiles.indexOf(open)
                    ThemeChips(tiles.take(i)) { openTitle = it.title }
                    OpenThemeTile(open, onClose = { openTitle = null })
                    ThemeChips(tiles.drop(i + 1)) { openTitle = it.title }
                }
            }
        }
    }
}

@Composable
private fun ThemeTileView(tile: ThemeTile, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .height(THEME_TILE_HEIGHT.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Ink.surface)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .wallpaper(),
            contentAlignment = Alignment.Center
        ) { tile.mini() }
        Spacer(Modifier.weight(1f))
        Text(tile.title, color = Ink.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(tile.summary(), color = Ink.faint, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// The other tiles, shrunk to small chips while one is open.
@Composable
private fun ThemeChips(tiles: List<ThemeTile>, onPick: (ThemeTile) -> Unit) {
    for (row in tiles.chunked(3)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (t in row) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Ink.surface)
                        .clickable { onPick(t) }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(t.icon, contentDescription = null, tint = Ink.faint, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        t.title, color = Ink.faint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

// The open tile: a black pill on top (tap it or ✕ to close), then its preview and settings.
@Composable
private fun OpenThemeTile(tile: ThemeTile, onClose: () -> Unit) {
    val spread = remember(tile.title) { MutableTransitionState(false).apply { targetState = true } }
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Ink.surface)
            .border(1.dp, Ink.accent.copy(alpha = 0.35f), shape)
            .padding(top = 12.dp, bottom = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black)
                    .clickable(onClick = onClose)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Ink.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(tile.icon, contentDescription = null, tint = Ink.onAccent, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    tile.title, color = Ink.onDrop, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                )
                Text(tile.summary(), color = Ink.onDropFaint, fontSize = 12.sp, maxLines = 1)
                Spacer(Modifier.width(8.dp))
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Ink.raised)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Ink.faint, modifier = Modifier.size(20.dp))
            }
        }
        AnimatedVisibility(
            visibleState = spread,
            enter = expandVertically(tween(THEME_GROW_MS)) + fadeIn(tween(THEME_GROW_MS))
        ) {
            Column { tile.content(this) }
        }
    }
}

// ---- The tiles ----

@Composable
private fun appTile() = ThemeTile(
    title = "App",
    icon = Icons.Rounded.Palette,
    summary = {
        val mode = when (Ink.mode) { THEME_SYSTEM -> "System"; THEME_DARK -> "Dark"; else -> "Light" }
        "$mode · ${APP_COLORS[Ink.colorIndex].name}"
    },
    mini = {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            APP_COLORS.forEachIndexed { i, c ->
                val picked = i == Ink.colorIndex
                Box(
                    Modifier
                        .size(if (picked) 18.dp else 12.dp)
                        .clip(CircleShape)
                        .background(if (Ink.dark) c.dark else c.light)
                        .border(if (picked) 2.dp else 0.dp, if (picked) Color.White else Color.Transparent, CircleShape)
                )
            }
        }
    },
    content = { AppLookRows() }
)

// STEP 22b: lining up, as a tile (unfolded, left pane). Opens with the arrows right inside.
@Composable
private fun lineUpTile() = ThemeTile(
    title = "Line up",
    icon = Icons.Rounded.CenterFocusStrong,
    summary = {
        val screen by DropSettings.screen.collectAsState()
        val nudgeX by DropSettings.offsetX.collectAsState()
        val nudgeY by DropSettings.offsetY.collectAsState()
        "${screenName(screen)} · x ${nudgeText(nudgeX)}, y ${nudgeText(nudgeY)}"
    },
    mini = { CameraDot() },
    content = {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            LineUpPanel(ringSwitch = true)
        }
    }
)

@Composable
private fun cardTile() = ThemeTile(
    title = "Card",
    icon = Icons.Rounded.CropLandscape,
    summary = {
        val h by DropSettings.cardHeight.state.collectAsState()
        val hs by DropSettings.cardHeightSide.state.collectAsState()   // STEP 25
        val banner by DropSettings.cardBanner.state.collectAsState()
        val finish by DropSettings.cardFinish.state.collectAsState()   // STEP 26
        val style by DropSettings.dropStyle.state.collectAsState()   // STEP 28
        "${DROP_STYLE_NAMES[style]} · ${FINISH_NAMES[finish]} · $h · $hs dp · ${BANNER_NAMES[banner]}"
    },
    mini = {
        val corner by DropSettings.cardCorner.state.collectAsState()
        Box(
            Modifier
                .fillMaxWidth(0.72f)
                .height(30.dp)
                .clip(RoundedCornerShape((corner * 0.45f).dp))
                .background(Color.Black)
        )
    },
    content = {
        PreviewBox { CardPreview() }
        DropStyleMenu()   // STEP 28
        RowLine()
        FinishMenu()   // STEP 26
        RowLine()
        IntKnobRow(DropSettings.cardHeight, 1)
        RowLine()
        IntKnobRow(DropSettings.cardHeightSide, 1)   // STEP 25
        RowLine()
        IntKnobRow(DropSettings.cardCorner, 1)
        RowLine()
        IntKnobRow(DropSettings.cardMaxWidth, 1)
        RowLine()
        SwitchKnobRow(DropSettings.textBelowStatusBar)   // STEP 22: was "Around the camera"
        RowLine()
        CardBannerMenu()   // STEP 23
    }
)

// STEP 23: tapping the Card preview (or picking a banner) bumps this, so it plays again.
private val bannerReplay = mutableIntStateOf(0)

// STEP 23: the banner color in the preview: the Notifications alert's color.
@Composable
private fun bannerPreviewAccent(): Color {
    val styles by Alerts.styles.collectAsState()
    return Alerts.def(NOTIFICATIONS)?.let { Color((styles[it.id] ?: Alerts.defaults(it)).accent) } ?: Ink.accent
}

// STEP 28: "Drop style": Pour or From the camera.
@Composable
private fun DropStyleMenu() {
    val choice by DropSettings.dropStyle.state.collectAsState()
    Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Drop style", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            ValueChip(DROP_STYLE_NAMES[choice])
        }
        Text(DROP_STYLE_HELP[choice], color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in DROP_STYLE_NAMES.indices) {
                val picked = i == choice
                val chipShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(chipShape)
                        .background(if (picked) Ink.accent.copy(alpha = 0.16f) else Ink.raised)
                        .border(if (picked) 2.dp else 0.dp, if (picked) Ink.accent else Color.Transparent, chipShape)
                        .clickable {
                            DropSettings.set(DropSettings.dropStyle, i)
                            previewSetting("Drop style: ${DROP_STYLE_NAMES[i]}")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        DROP_STYLE_NAMES[i], color = if (picked) Ink.text else Ink.soft, fontSize = 13.sp,
                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium, maxLines = 1
                    )
                }
            }
        }
    }
}

// STEP 26: "Finish": Black gloss or Smoked glass.
@Composable
private fun FinishMenu() {
    val choice by DropSettings.cardFinish.state.collectAsState()
    Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Finish", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            ValueChip(FINISH_NAMES[choice])
        }
        Text(FINISH_HELP[choice], color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in FINISH_NAMES.indices) {
                val picked = i == choice
                val chipShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(chipShape)
                        .background(if (picked) Ink.accent.copy(alpha = 0.16f) else Ink.raised)
                        .border(if (picked) 2.dp else 0.dp, if (picked) Ink.accent else Color.Transparent, chipShape)
                        .clickable {
                            DropSettings.set(DropSettings.cardFinish, i)
                            previewSetting("Finish: ${FINISH_NAMES[i]}")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        FINISH_NAMES[i], color = if (picked) Ink.text else Ink.soft, fontSize = 13.sp,
                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium, maxLines = 1
                    )
                }
            }
        }
    }
}

// STEP 23: "Card animation": pick a banner, and your own GIF / WebP.
@Composable
private fun CardBannerMenu() {
    val choice by DropSettings.cardBanner.state.collectAsState()
    val darken by DropSettings.bannerDarken.state.collectAsState()
    val version by CardBannerFile.version.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var problem by remember { mutableStateOf<String?>(null) }
    val info = remember(version) { CardBannerFile.info(context) }
    // Android's file picker, showing only GIFs and WebPs.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                problem = CardBannerFile.save(context, uri)
                if (problem == null) {
                    bannerReplay.intValue += 1
                    previewSetting("Your own banner")
                }
            }
        }
    }
    fun pickFile() {
        problem = null
        picker.launch(arrayOf("image/gif", "image/webp"))
    }
    // Moving the Darken slider plays the preview again (once you stop for a moment).
    LaunchedEffect(darken) {
        delay(300)
        if (choice == BANNER_CUSTOM) bannerReplay.intValue += 1
    }

    Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Card animation", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            ValueChip(BANNER_NAMES[choice])
        }
        Text(
            BANNER_HELP[choice] + if (choice != BANNER_OFF) " Tap the preview to play it again." else "",
            color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp
        )
        for (row in BANNER_NAMES.indices.chunked(3)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in row) {
                    val picked = i == choice
                    val chipShape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(chipShape)
                            .background(if (picked) Ink.accent.copy(alpha = 0.16f) else Ink.raised)
                            .border(if (picked) 2.dp else 0.dp, if (picked) Ink.accent else Color.Transparent, chipShape)
                            .clickable {
                                DropSettings.set(DropSettings.cardBanner, i)
                                bannerReplay.intValue += 1
                                if (i == BANNER_CUSTOM && !CardBannerFile.has(context)) {
                                    pickFile()
                                } else {
                                    previewSetting("Card animation: ${BANNER_NAMES[i]}")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            BANNER_NAMES[i], color = if (picked) Ink.text else Ink.soft, fontSize = 13.sp,
                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium, maxLines = 1
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    if (choice == BANNER_CUSTOM) {
        RowLine()
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Your banner", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                info ?: "None picked yet. Choose a GIF or animated WebP (up to $BANNER_MAX_MB MB).",
                color = if (info != null) Ink.soft else Ink.faint, fontSize = 13.sp, lineHeight = 18.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropButton(
                    if (info == null) "Choose" else "Change", onClick = { pickFile() },
                    small = true, modifier = Modifier.weight(1f)
                )
                if (info != null) {
                    DropButton(
                        "Remove", onClick = { CardBannerFile.remove(context) },
                        kind = ButtonKind.TONAL, small = true, modifier = Modifier.weight(1f)
                    )
                }
            }
            problem?.let { Text(it, color = Ink.warn, fontSize = 13.sp, lineHeight = 18.sp) }
            Text(
                "It's copied into Drop on this phone. Nothing is uploaded. It fills the card and plays for " +
                    "${BANNER_CUSTOM_MS / 1000f} seconds (looping if it's shorter), then fades to black.",
                color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp
            )
        }
        RowLine()
        IntKnobRow(DropSettings.bannerDarken, 1)
    }
}

@Composable
private fun stackTile() = ThemeTile(
    title = "Stacking pill",
    icon = Icons.Rounded.Layers,
    summary = {
        val w by DropSettings.pillWidth.state.collectAsState()
        val l by DropSettings.pillLength.state.collectAsState()
        "$w × $l dp"
    },
    mini = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .width(12.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(topStartPercent = 50, topEndPercent = 50))
                    .background(Color.Black)
            )
            Box(
                Modifier
                    .width(96.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.TopEnd
            ) {
                Text("+2", color = Ink.onDrop, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp, end = 7.dp))
            }
        }
    },
    content = {
        PreviewBox { StackPreview() }
        IntKnobRow(DropSettings.pillWidth, 3)
        RowLine()
        IntKnobRow(DropSettings.pillLength, 3)
    }
)

@Composable
private fun secondPillTile() = ThemeTile(
    title = "Second pill",
    icon = Icons.Rounded.Adjust,
    summary = {
        val on by DropSettings.secondPill.state.collectAsState()
        val ring by DropSettings.ringStyle.state.collectAsState()
        val shape by DropSettings.pillShape.state.collectAsState()
        if (on) "${RING_NAMES[ring]} · ${SHAPE_NAMES[shape]}" else "Off"
    },
    mini = {
        val ring by DropSettings.ringStyle.state.collectAsState()
        val shape by DropSettings.pillShape.state.collectAsState()
        val ringOn by DropSettings.progressRing.state.collectAsState()
        SecondPillDrawing(shape, ring, ringOn, 1f, pillWidth = 74.dp, modifier = Modifier.fillMaxWidth().height(40.dp))
    },
    content = { SecondPillMenu() }
)

// ---------------------------------------------------------------------------------------
// The previews on the Theme tab. Each one draws the drop on a dark "wallpaper" using the
// numbers from the sliders below it, so it changes as you slide.
// ---------------------------------------------------------------------------------------

// The rounded wallpaper window at the top of a container. Its height fits what's inside.
@Composable
private fun PreviewBox(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 4.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .wallpaper()
            .padding(top = 12.dp, bottom = 22.dp),
        contentAlignment = Alignment.TopCenter,
        content = content
    )
}

// The camera hole, with the blue ring if "Blue ring around the camera" is on.
@Composable
private fun CameraDot() {
    val ring = false   // STEP 26k: blue ring removed
    Box(
        Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(Color.Black)
            .border(1.5.dp, if (ring) Color(0xFF8FD0FF) else Color(0xFF2A2A2A), CircleShape)
    )
}

// The thread between the camera and the card.
@Composable
private fun DropThread(length: Dp) {
    Box(
        Modifier
            .width(3.dp)
            .height(length)
            .background(Color.Black)
    )
}

// What's written on a sample card.
@Composable
private fun SampleCardText(title: String, line: String) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Ink.accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Ink.accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink.onDrop, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(line, color = Ink.onDropFaint, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// Card: its height, corner roundness and widest width.
// STEP 26: both cards in the liquid look, in the finish you picked. Upright, the card hangs
// under the camera from a waist that flows out of the top edge. Sideways, the card flows out
// of the top edge with curved shoulders.
@Composable
private fun CardPreview() {
    val h by DropSettings.cardHeight.state.collectAsState()
    val hs by DropSettings.cardHeightSide.state.collectAsState()
    val corner by DropSettings.cardCorner.state.collectAsState()
    val widest by DropSettings.cardMaxWidth.state.collectAsState()
    val finish by DropSettings.cardFinish.state.collectAsState()
    val style by DropSettings.dropStyle.state.collectAsState()   // STEP 28
    val camStyle = style == DROP_STYLE_CAMERA
    // STEP 28b: From the camera, the card sits higher (camera centre + 7 dp + 3 dp).
    val liquidTop = if (camStyle) PREVIEW_CAMERA_Y + 10.dp else PREVIEW_LIQUID_TOP
    val ring = false   // STEP 26k: blue ring removed
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PreviewLabel("Upright")
        // The top edge of the screen.
        Box(
            Modifier
                .widthIn(max = widest.dp + 40.dp)
                .fillMaxWidth(0.96f)
                .height(1.dp)
                .background(Ink.onDropFaint.copy(alpha = 0.5f))
        )
        Box(
            Modifier
                .widthIn(max = widest.dp)
                .fillMaxWidth(0.9f)
                .height(liquidTop + h.dp)   // STEP 28b
        ) {
            Canvas(Modifier.matchParentSize()) {
                val u = density
                val cardTop = liquidTop.toPx()   // STEP 28b
                val waist = (if (ring) 7f + 5f + 2f else 7f + 5f) * u   // like the real drop (STEP 26e: 5 dp of black)
                val pour = liquidBody(
                    cx = size.width / 2f, topEdge = 0f, waistHalf = waist,
                    shoulder = 14f * u, joint = (if (camStyle) 8f else 14f) * u,   // STEP 28b: like CAMERA_JOINT
                    cardTop = cardTop, bottom = size.height, cardHalf = size.width / 2f, corner = corner * u
                )
                // STEP 28b: "From the camera": a full round loop round the 14 dp camera dot
                // (7 dp + 5 dp of black), with nothing above it.
                val path = if (camStyle) cameraCut(
                    pour, size.width / 2f, PREVIEW_CAMERA_Y.toPx() - waist, waist, waist, size.width + size.height + 1000f
                ) else pour
                drawLiquidFinish(
                    path, finish, 0f, cardTop, size.width, size.height - cardTop, u,
                    glint = null   // STEP 26g: no one-sided glint
                )
            }
            Box(Modifier.align(Alignment.TopCenter).padding(top = PREVIEW_CAMERA_Y - 7.dp)) { CameraDot() }
            Box(
                Modifier
                    .padding(top = liquidTop)   // STEP 28b
                    .fillMaxWidth()
                    .height(h.dp)
                    .clip(RoundedCornerShape(corner.dp))
                    .clickable { bannerReplay.intValue += 1 }   // STEP 23: play the banner again
            ) {
                CardBannerLayer(replay = bannerReplay.intValue, accent = bannerPreviewAccent())   // STEP 23
                FittedCardText("Messages · Mom", "Are you streaming tonight?", h, PREVIEW_TEXT_TOP_LIQUID)
            }
        }
        Spacer(Modifier.height(14.dp))
        PreviewLabel("Sideways")
        // The top edge of the screen, with the card flowing out of it.
        Box(
            Modifier
                .widthIn(max = widest.dp + 40.dp)
                .fillMaxWidth(0.96f)
                .height(1.dp)
                .background(Ink.onDropFaint.copy(alpha = 0.5f))
        )
        Box(
            Modifier
                .widthIn(max = widest.dp)
                .fillMaxWidth(0.9f)
                .height(hs.dp)
        ) {
            Canvas(Modifier.matchParentSize()) {
                val u = density
                val path = liquidBody(
                    cx = size.width / 2f, topEdge = 0f, waistHalf = size.width / 2f,
                    shoulder = 14f * u, joint = 0f,
                    cardTop = 0f, bottom = size.height, cardHalf = size.width / 2f, corner = corner * u
                )
                drawLiquidFinish(path, finish, 0f, 0f, size.width, size.height, u)
            }
            FittedCardText("Messages · Mom", "Are you streaming tonight?", hs, PREVIEW_TEXT_TOP_SIDEWAYS)
        }
    }
}

// STEP 26: the upright preview's camera centre, and where the card's top starts under it
// (camera centre + half the 14 dp camera + DropOverlay's LIQUID_WAIST_BELOW), and where the
// words start inside the card (LIQUID_TEXT_TOP).
private val PREVIEW_CAMERA_Y = 12.dp
private val PREVIEW_LIQUID_TOP = 27.dp
private val PREVIEW_TEXT_TOP_LIQUID = 8.dp

// STEP 25: where the words start on the preview cards (the same as DropOverlay's
// CARD_ABOVE_CAMERA + half the camera + CARD_TEXT_CAMERA_GAP, and SIDEWAYS_TEXT_TOP).
private val PREVIEW_CAMERA_TOP = 13.dp        // the 14 dp camera's centre 20 dp down
private val PREVIEW_TEXT_TOP_UPRIGHT = 28.dp
private val PREVIEW_TEXT_TOP_SIDEWAYS = 8.dp
private val PREVIEW_TEXT_BOTTOM = 8.dp

// A small faint word over a preview.
@Composable
private fun PreviewLabel(text: String) {
    Text(text, color = Ink.onDropFaint, fontSize = 11.sp, modifier = Modifier.padding(bottom = 6.dp))
}

// STEP 25: the sample words fitted to the card's height, like the real drop: two lines in the
// middle of the space under the camera, a little smaller if needed, one line if it's very short.
@Composable
private fun FittedCardText(title: String, line: String, heightDp: Int, textTop: Dp) {
    val fontScale = LocalDensity.current.fontScale
    val room = heightDp - textTop.value - PREVIEW_TEXT_BOTTOM.value
    val twoLines = 36f * fontScale              // about how tall the two lines are (dp)
    val oneLine = 20f * fontScale
    val scale = when {
        room >= twoLines -> 1f
        room >= twoLines * 0.8f -> room / twoLines
        else -> (room / oneLine).coerceIn(0.8f, 1f)
    }
    val oneRow = room < twoLines * 0.8f
    val iconSize = minOf(34f, heightDp - 12f).coerceAtLeast(16f).dp
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 14.dp, end = 14.dp, top = textTop, bottom = PREVIEW_TEXT_BOTTOM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(CircleShape)
                .background(Ink.accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Ink.accent, modifier = Modifier.size(iconSize * 0.53f))
        }
        Spacer(Modifier.width(12.dp))
        if (oneRow) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Ink.onDrop, fontWeight = FontWeight.SemiBold)) { append(title) }
                    append("  ")
                    withStyle(SpanStyle(color = Ink.onDropFaint)) { append(line) }
                },
                fontSize = 13.sp * scale, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        } else {
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink.onDrop, fontSize = 14.sp * scale, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(line, color = Ink.onDropFaint, fontSize = 12.sp * scale, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// Stacking pill: the pill from the camera pushes the newest card down, with "+2" for the ones
// behind it.
@Composable
private fun StackPreview() {
    val pillW by DropSettings.pillWidth.state.collectAsState()
    val pillL by DropSettings.pillLength.state.collectAsState()
    val h by DropSettings.cardHeight.state.collectAsState()
    val corner by DropSettings.cardCorner.state.collectAsState()
    val widest by DropSettings.cardMaxWidth.state.collectAsState()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // The pill, with the camera in its top end.
        Box(
            modifier = Modifier
                .width(maxOf(pillW, 20).dp)
                .height((pillL + 20).dp)
                .clip(RoundedCornerShape(topStartPercent = 50, topEndPercent = 50))
                .background(Color.Black),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(Modifier.padding(top = 3.dp)) { CameraDot() }
        }
        Box(
            Modifier
                .widthIn(max = widest.dp)
                .fillMaxWidth(0.9f)
                .height(h.dp)
                .clip(RoundedCornerShape(corner.dp))
                .background(Color.Black)
        ) {
            SampleCardText("Messages · Sam", "Hey, are we still on for tonight?")
            Text(
                "+2",
                color = Ink.onDrop, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF2A2F3A))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------------------
// STEP 22: the Second pill container: a live preview, the ring styles and shapes as picture
// chips, the keep-clear slider, and a button to try it on the real drop.
// ---------------------------------------------------------------------------------------

@Composable
private fun SecondPillMenu() {
    val on by DropSettings.secondPill.state.collectAsState()
    val ring by DropSettings.ringStyle.state.collectAsState()
    val shape by DropSettings.pillShape.state.collectAsState()
    val ringOn by DropSettings.progressRing.state.collectAsState()
    val scope = rememberCoroutineScope()
    var tryHelp by remember { mutableStateOf<String?>(null) }

    // The preview buds out again each time you pick something.
    val amount = remember { Animatable(1f) }
    LaunchedEffect(ring, shape, ringOn) {
        amount.snapTo(0f)
        delay(120)
        amount.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
    }
    PreviewBox {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondPillDrawing(
                shape, ring, ringOn, if (on) amount.value else 0f,
                pillWidth = 170.dp, modifier = Modifier.fillMaxWidth().height(56.dp)
            )
            Text(
                if (on) "Charging at 68% beside the music" else "Off: short alerts take over the music pill",
                color = Ink.onDropFaint, fontSize = 12.sp
            )
        }
    }
    SwitchKnobRow(DropSettings.secondPill)
    RowLine()
    StylePicker("Ring style", "How the level (like 68%) shows on the circle.", RING_NAMES, ring) { picked ->
        DropSettings.set(DropSettings.ringStyle, picked)
    }
    RowLine()
    SwitchKnobRow(DropSettings.progressRing)
    RowLine()
    StylePicker("Shape", "How the circle sits next to the music pill.", SHAPE_NAMES, shape, shapes = true) { picked ->
        DropSettings.set(DropSettings.pillShape, picked)
    }
    RowLine()
    IntKnobRow(DropSettings.keepClear, 1)
    RowLine()
    Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DropButton(
            "Try it on the drop",
            onClick = {
                tryHelp = trySecondPill(scope)
            },
            icon = Icons.Rounded.PlayArrow, kind = ButtonKind.TONAL, small = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            tryHelp ?: "Shows Charging at 68% beside your music. The ring uses each alert's own color (set on its page).",
            color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp
        )
    }
}

// A row of picture chips (3 to a row): each draws the second pill with that ring style, or in
// that shape (shapes = true).
@Composable
private fun StylePicker(
    title: String,
    help: String,
    names: List<String>,
    selected: Int,
    shapes: Boolean = false,
    onPick: (Int) -> Unit
) {
    val ring by DropSettings.ringStyle.state.collectAsState()
    val shape by DropSettings.pillShape.state.collectAsState()
    Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            ValueChip(names[selected])
        }
        Text(help, color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp)
        for (row in names.indices.chunked(3)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in row) {
                    val picked = i == selected
                    val chipShape = RoundedCornerShape(16.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(if (picked) Ink.accent.copy(alpha = 0.16f) else Ink.raised)
                            .border(if (picked) 2.dp else 0.dp, if (picked) Ink.accent else Color.Transparent, chipShape)
                            .clickable { onPick(i) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .padding(horizontal = 8.dp)
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .wallpaper()
                        ) {
                            if (shapes) {
                                SecondPillDrawing(i, ring, true, 1f, pillWidth = 34.dp, modifier = Modifier.fillMaxSize())
                            } else {
                                SecondPillDrawing(shape, i, true, 1f, pillWidth = 0.dp, modifier = Modifier.fillMaxSize())
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            names[i], color = if (picked) Ink.accent else Ink.faint, fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

// Draws a music pill (pillWidth wide; 0 = just the circle) with the second pill beside it,
// using the same drawing as the real drop (drawSecondPill in DropOverlay.kt).
// STEP 30: no longer private (the tour uses it). icon = the icon in the circle, fill = how
// full its ring is (-1 = PREVIEW_LEVEL), centerPill = the music pill sits in the middle (on
// the camera) instead of the pill and circle together.
@Composable
fun SecondPillDrawing(
    shape: Int,
    ring: Int,
    ringOn: Boolean,
    amount: Float,
    pillWidth: Dp,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.BatteryChargingFull,
    fill: Float = -1f,
    centerPill: Boolean = false
) {
    val accent = Ink.accent
    val iconPainter = rememberVectorPainter(icon)
    val fillLevel = if (fill < 0f) PREVIEW_LEVEL else fill
    val textMeasurer = rememberTextMeasurer()
    // STEP 22c: the Fill ring's water moves here too, and fills up as the circle buds out.
    val wave = if (ring == RING_FILL && ringOn) {
        rememberInfiniteTransition(label = "water").animateFloat(
            0f, 1f, infiniteRepeatable(tween(PREVIEW_WAVE_MS, easing = LinearEasing)), label = "wave"
        ).value
    } else 0f
    val level = fillLevel * amount.coerceIn(0f, 1f)
    Canvas(modifier) {
        val u = density
        // Smaller pictures (the chips) shrink everything to fit.
        val scale = (size.height / (52f * u)).coerceIn(0.5f, 1f)
        val k = u * scale
        val h = 34f * k
        val half = h / 2f
        val r = SIDE_PILL_SIZE_PREVIEW / 2f * k
        val w = pillWidth.toPx() * scale
        val cy = size.height / 2f
        if (w <= 0f) {
            // Just the circle.
            drawSecondPill(
                SHAPE_FLOAT, ring, Offset(size.width / 2f - r, cy), Offset(1f, 0f), half,
                Offset(size.width / 2f, cy), r, 1f, fillLevel, ringOn, accent, iconPainter, 1f, textMeasurer, k, wave
            )
            return@Canvas
        }
        val offset = secondPillOffset(shape, r, k)
        val left = if (centerPill) (size.width - w) / 2f else (size.width - (w + offset + r)) / 2f   // STEP 30
        val right = left + w
        val a = amount.coerceAtLeast(0f)
        val sx = right - r + (offset + r) * a
        val rr = r * (0.5f + 0.5f * a.coerceIn(0f, 1.2f))
        // The music pill, with a bite out of it for Nest.
        val pill = Path().apply {
            addRoundRect(RoundRect(left, cy - half, right, cy + half, CornerRadius(half)))
        }
        val hole = if (a > 0f) nestHole(shape, Offset(sx, cy), rr, k) else null
        drawPath(if (hole != null) Path.combine(PathOperation.Difference, pill, hole) else pill, Color.Black)
        if (w > 60f * k) {
            // Cover art on the left, the camera in the middle, bars on the right.
            drawRoundRect(
                Brush.linearGradient(listOf(Color(0xFFFF9E80), accent), Offset(left + 8f * k, cy - 11f * k), Offset(left + 30f * k, cy + 11f * k)),
                topLeft = Offset(left + 8f * k, cy - 11f * k), size = Size(22f * k, 22f * k), cornerRadius = CornerRadius(6f * k)
            )
            drawCircle(Color(0xFF1C1C22), 6f * k, Offset((left + right) / 2f, cy))
            val bars = listOf(7f, 13f, 9f, 15f, 6f)
            bars.forEachIndexed { i, bh ->
                drawRoundRect(
                    accent, topLeft = Offset(right - 38f * k + i * 5f * k, cy - bh / 2f * k),
                    size = Size(3f * k, bh * k), cornerRadius = CornerRadius(1.5f * k)
                )
            }
        } else {
            drawCircle(Color(0xFF1C1C22), 4f * k, Offset((left + right) / 2f, cy))
        }
        if (a > 0f) {
            drawSecondPill(
                shape, ring, Offset(right, cy), Offset(1f, 0f), half,
                Offset(sx, cy), rr, a, level, ringOn, accent, iconPainter, a.coerceIn(0f, 1f), textMeasurer, k, wave
            )
        }
    }
}

private const val PREVIEW_WAVE_MS = 1800       // STEP 22c: one wave across the preview's Fill ring
private const val SIDE_PILL_SIZE_PREVIEW = 32f   // the circle in the previews (dp), like the real one

// Sends Charging at 68% to the real drop, beside the music. Needs music showing, so it sends
// the song that's playing first. Returns a line to show under the button.
private fun trySecondPill(scope: kotlinx.coroutines.CoroutineScope): String {
    if (!DropSettings.secondPill.value) return "Switch on \"Show second pill\" first."
    val playing = NowPlaying.track.value
        ?: return "Play some music first. The second pill only shows beside a pill that stays, like music."
    val line = listOf(playing.artist, playing.app).filter { it.isNotBlank() }.joinToString(" · ")
    DropFeed.events.tryEmit(
        DropEvent.Posted(Note(MEDIA_KEY, playing.app, playing.title, line, alertId = MEDIA, value = playing.app))
    )
    scope.launch {
        delay(1200)   // let the music pill settle first
        DropFeed.events.tryEmit(
            DropEvent.Posted(Note("try-second-pill", "Drop", "Charging started", "Charging · 68%", alertId = "charging_started", value = "68%"))
        )
    }
    return "Sent. Look at the top of the screen."
}

private fun screenName(screen: String): String =
    if (screen == DropSettings.INNER) "Inner screen" else "Cover screen"

// ---------------------------------------------------------------------------------------
// Apps tab
// ---------------------------------------------------------------------------------------

@Composable
fun AppsTab(openers: Openers) {
    Page("Apps", centered = false, subtitle = "Apps that have sent a notification Drop showed.") {
        SectionLabel("SAMSUNG BANNERS")
        BannerPanel(openers)
    }
}

// Unfolded, left pane: what to do about Samsung's banners.
@Composable
fun AppsHowToPage() {
    Page("Apps", centered = false, subtitle = "Apps that have sent a notification Drop showed.") {
        SectionLabel("SAMSUNG BANNERS")
        BannerPanel(openers = null, list = false)
    }
}

// Unfolded, right pane: the apps themselves.
@Composable
fun AppsListPage(openers: Openers) {
    Page("Apps", centered = false, hero = {}) {
        SectionLabel("YOUR APPS")
        BannerPanel(openers, howTo = false)
    }
}

// ---------------------------------------------------------------------------------------
// Settings tab
// ---------------------------------------------------------------------------------------

@Composable
fun SettingsTab(accessOn: Boolean, overlayOn: Boolean, openers: Openers, onRunSetup: () -> Unit, onTour: () -> Unit) {
    Page("Settings", centered = false) {
        SettingsMain(accessOn, overlayOn, openers)
        SettingsMore(onRunSetup, onTour)
    }
}

// Unfolded, left pane: notifications and permissions.
@Composable
fun SettingsMainPage(accessOn: Boolean, overlayOn: Boolean, openers: Openers) {
    Page("Settings", centered = false) {
        SettingsMain(accessOn, overlayOn, openers)
    }
}

// Unfolded, right pane: start over.
@Composable
fun SettingsMorePage(onRunSetup: () -> Unit, onTour: () -> Unit) {
    Page("Settings", centered = false, hero = {}) {
        SettingsMore(onRunSetup, onTour)
    }
}

@Composable
private fun SettingsMain(accessOn: Boolean, overlayOn: Boolean, openers: Openers) {
        SectionLabel("NOTIFICATIONS")
        InkCard {
            IntKnobRow(DropSettings.maxExtra, 3)
            RowLine()
            SwitchKnobRow(DropSettings.skipSilent)
        }
        Help("How long notifications stay open is under Home > Notifications > Close after.")

        SectionLabel("PERMISSIONS")
        StatusCard(accessOn, overlayOn, openers, compactWhenFine = false)
}

@Composable
private fun SettingsMore(onRunSetup: () -> Unit, onTour: () -> Unit) {
        val context = LocalContext.current
        SectionLabel("START OVER")
        InkCard {
            NavRow(
                icon = Icons.Rounded.RestartAlt,
                title = "Reset Theme and Settings",
                subtitle = "Doesn't touch the camera line-up or your alerts. Each alert has its own Reset.",
                onClick = {
                    DropSettings.resetKnobs()
                    // Notifications' "Close after" is the same number as "Stays open for".
                    Alerts.def(NOTIFICATIONS)?.let { d ->
                        Alerts.update(d) { it.copy(seconds = DropSettings.showSeconds.value) }
                    }
                    previewSetting("Back to the defaults")
                },
                tint = Ink.warn
            )
            RowLine()
            NavRow(
                icon = Icons.Rounded.Replay,
                title = "Run setup again",
                subtitle = "Permissions, lining up, and Samsung's banners, from the start.",
                onClick = onRunSetup
            )
            RowLine()
            NavRow(   // STEP 30
                icon = Icons.Rounded.TouchApp,
                title = "Replay the tour",
                subtitle = "Practice tapping, swiping, replying, music and gestures again.",
                onClick = onTour
            )
        }

        SectionLabel("ABOUT")
        InkCard {
            NavRow(
                icon = Icons.Rounded.Lock,
                title = "Privacy policy",
                subtitle = "Nothing is sold, tracked or collected. Opens in your browser.",
                onClick = { openLink(context, PRIVACY_POLICY_URL) }
            )
        }
        Text(
            "Drop · version 20",
            color = Ink.off,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )
}

// ---------------------------------------------------------------------------------------
// Guided setup
// ---------------------------------------------------------------------------------------

@Composable
fun SetupPage(
    step: Int,
    accessOn: Boolean,
    overlayOn: Boolean,
    openers: Openers,
    onStep: (Int) -> Unit,
    onFinish: () -> Unit
) {
    val listening by DropFeed.connected.collectAsState()
    // Drop's accessibility service, while it's switched on and running.
    val lifted by DropAccessibility.current.collectAsState()

    // STEP 30: the tour is its own full page (see Tour.kt).
    if (step == SETUP_TOUR) {
        TourScreen(
            inSetup = true,
            onBack = { onStep(SETUP_BANNERS) },
            onFinish = {
                Tour.markSeen()
                onStep(SETUP_DONE)
            }
        )
        return
    }

    val title = when (step) {
        SETUP_WELCOME -> "Welcome to Drop"
        SETUP_ACCESS -> "Let Drop see notifications"
        SETUP_OVERLAY -> "Let Drop appear on top"
        SETUP_ACCESSIBILITY -> "Let Drop sit above the status bar"
        SETUP_COVER -> "Line up the cover screen"
        SETUP_INNER -> "Line up the inner screen"
        SETUP_BANNERS -> "Turn off Samsung's banners"
        else -> "All set"
    }
    val icon = when (step) {
        SETUP_ACCESS -> Icons.Rounded.NotificationsActive
        SETUP_OVERLAY -> Icons.Rounded.Layers
        SETUP_ACCESSIBILITY -> Icons.Rounded.Accessibility
        SETUP_COVER -> Icons.Rounded.Smartphone
        SETUP_INNER -> Icons.Rounded.TabletAndroid
        SETUP_BANNERS -> Icons.Rounded.NotificationsOff
        else -> Icons.Rounded.CheckCircle
    }

    val screen by DropSettings.screen.collectAsState()
    val config = LocalConfiguration.current
    val wide = config.screenWidthDp >= WIDE_MIN_WIDTH && config.screenHeightDp >= WIDE_MIN_HEIGHT

    val header: @Composable ColumnScope.() -> Unit = {
        if (step == SETUP_WELCOME) {
            InkCard {
                DropStage(on = true, height = 116.dp, modifier = Modifier.fillMaxWidth())   // STEP 28c
            }
        } else {
            SetupProgress(step)
            StepBadge(icon, if (step == SETUP_DONE) Ink.good else Ink.accent)
        }
    }

    // Each setup page has three parts:
    // - intro: what this page is about (next to the title),
    // - work: the buttons, how-to and controls,
    // - nav: Back / Next.
    // Folded, they're one column. Unfolded, intro and nav are on the left, work on the right.
    val intro: @Composable () -> Unit = {
        when (step) {
            SETUP_WELCOME -> {
                Info(
                    "Your notifications fall out of the camera as a little drop, spread into a " +
                        "card, and pull back up after a few seconds."
                )
                Small("About two minutes.")
            }
            SETUP_ACCESS -> Info("Drop needs Notification access to read new notifications. Nothing leaves your phone.")
            SETUP_OVERLAY -> Info("Drop needs \"Appear on top\" to draw the drop over other apps.")
            SETUP_ACCESSIBILITY -> {
                Info(
                    "Android draws the clock and status icons on top of other apps, and they take the " +
                        "taps on the camera row. Switched on in Accessibility, Drop sits above them, so " +
                        "you can tap the drop around the camera (like the music player)."
                )
                Small("Drop doesn't read or change anything on your screen. Next you'll see exactly what it's used for.")
            }
            SETUP_COVER -> if (screen == DropSettings.COVER) LineUpHelp()
            SETUP_INNER -> if (screen == DropSettings.INNER) {
                Done("Inner screen found")
                LineUpHelp()
            }
            SETUP_BANNERS -> if (wide) BannerPanel(openers = null, list = false)
            SETUP_DONE -> {
                Info("Drop is ready. Leave the app and use your phone: notifications drop from the camera over any app.")
                Small(
                    "Back in the app, Home has your alerts (battery, Wi-Fi, Bluetooth and more), Theme " +
                        "changes how the app and the drop look, and Apps checks Samsung's banners. " +
                        "Settings > Replay the tour shows the tour again."
                )
            }
            else -> {}
        }
    }

    val work: @Composable () -> Unit = {
        when (step) {
            SETUP_WELCOME -> InkCard {
                WelcomeRow(Icons.Rounded.NotificationsActive, "Three permissions", "So Drop can see notifications and draw on top")
                RowLine()
                WelcomeRow(Icons.Rounded.CenterFocusStrong, "Line up with the camera", "On the cover and the inner screen")
                RowLine()
                WelcomeRow(Icons.Rounded.NotificationsOff, "Turn off Samsung's banners", "So you only see the drop")
            }

            SETUP_ACCESS -> if (accessOn) {
                Done(if (listening) "Notification access is on" else "Notification access is on (starting the listener...)")
            } else {
                DropButton("Open notification access", onClick = openers.notificationAccess, modifier = Modifier.fillMaxWidth())
                HowToCard(
                    "Switch Drop on, confirm with Allow, then press Back to come here. If you land on " +
                        "a list, tap Drop in it. The same page is at Settings > Apps > (⋮ or Special " +
                        "access) > Notification access.",
                    "This is NOT the \"Notifications\" setting on Drop's App info page. That one is " +
                        "about Drop's own notifications and doesn't matter here.",
                    "If Drop's switch is greyed out: open Drop's App info, tap ⋮ (top right) > Allow " +
                        "restricted settings, then try again."
                )
                DropButton("Open Drop's App info", onClick = openers.dropAppInfo, kind = ButtonKind.TONAL, modifier = Modifier.fillMaxWidth())
            }

            SETUP_OVERLAY -> if (overlayOn) {
                Done("Allowed to appear on top")
            } else {
                DropButton("Allow appear on top", onClick = openers.appearOnTop, modifier = Modifier.fillMaxWidth())
                HowToCard(
                    "Switch Drop on, then press Back. If you land on a list, find Drop in it. The same " +
                        "page is at Settings > Apps > (⋮ or Special access) > Appear on top."
                )
            }

            SETUP_ACCESSIBILITY -> if (lifted != null) {
                Done("Drop is on in Accessibility")
            } else {
                DropButton("Open Accessibility", onClick = openers.accessibility, modifier = Modifier.fillMaxWidth())
                HowToCard(
                    "Tap Installed apps > Drop, switch it on and tap Allow, then press Back to come " +
                        "here. Samsung warns that the app can see your screen: Drop doesn't use that.",
                    "If Drop is greyed out: open Drop's App info, tap ⋮ (top right) > Allow restricted " +
                        "settings, then try again.",
                    "Skip for now if you like: the drop still works, but taps on the camera row won't reach it."
                )
                DropButton("Open Drop's App info", onClick = openers.dropAppInfo, kind = ButtonKind.TONAL, modifier = Modifier.fillMaxWidth())
            }

            SETUP_COVER -> ScreenGate(wanted = DropSettings.COVER, onSkip = { onStep(SETUP_INNER) }) {
                LineUpPanel(ringSwitch = true)
            }

            SETUP_INNER -> ScreenGate(wanted = DropSettings.INNER, onSkip = { onStep(SETUP_BANNERS) }) {
                LineUpPanel(ringSwitch = true)
            }

            SETUP_BANNERS -> BannerPanel(openers, howTo = !wide)

            SETUP_DONE -> StatusCard(accessOn, overlayOn, openers, compactWhenFine = false)
            else -> {}
        }
    }

    val nav: @Composable () -> Unit = {
        when (step) {
            SETUP_WELCOME -> DropButton("Get started", onClick = { onStep(SETUP_ACCESS) }, modifier = Modifier.fillMaxWidth())
            SETUP_ACCESS -> NextBack(onBack = { onStep(SETUP_WELCOME) }, onNext = { onStep(SETUP_OVERLAY) }, nextReady = accessOn)
            SETUP_OVERLAY -> NextBack(onBack = { onStep(SETUP_ACCESS) }, onNext = { onStep(SETUP_ACCESSIBILITY) }, nextReady = overlayOn)
            SETUP_ACCESSIBILITY -> NextBack(onBack = { onStep(SETUP_OVERLAY) }, onNext = { onStep(SETUP_COVER) }, nextReady = lifted != null)
            SETUP_COVER -> NextBack(onBack = { onStep(SETUP_ACCESSIBILITY) }, onNext = { onStep(SETUP_INNER) }, nextReady = true)
            SETUP_INNER -> NextBack(onBack = { onStep(SETUP_COVER) }, onNext = { onStep(SETUP_BANNERS) }, nextReady = true)
            SETUP_BANNERS -> NextBack(onBack = { onStep(SETUP_INNER) }, onNext = { onStep(SETUP_TOUR) }, nextReady = true)   // STEP 30
            else -> DropButton("Finish", onClick = onFinish, modifier = Modifier.fillMaxWidth())
        }
    }

    if (wide) {
        // Unfolded: the title, what the page is about, and Back / Next on the left; the work on
        // the right. No rail during setup, so both sides get the same room.
        CompositionLocalProvider(LocalHasRail provides false) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    CompositionLocalProvider(LocalPane provides Pane.LEFT) {
                        Page(title, bottomSpace = 32.dp, header = header) {
                            intro()
                            nav()
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    CompositionLocalProvider(LocalPane provides Pane.RIGHT) {
                        Page(title, bottomSpace = 32.dp, hero = {}) {
                            work()
                        }
                    }
                }
            }
        }
    } else {
        Page(title, bottomSpace = 32.dp, header = header) {
            intro()
            work()
            nav()
        }
    }
}

// The bar of little segments at the top of setup, one per page after Welcome.
@Composable
private fun SetupProgress(step: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (i in 1 until SETUP_PAGES) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (i <= step) Ink.accent else Ink.raised)
                )
            }
        }
        Small("Step $step of ${SETUP_PAGES - 1}")
    }
}

// The big icon above each setup page's title.
@Composable
private fun StepBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .padding(top = 8.dp)
            .size(76.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(38.dp))
    }
}

// One line of the list on setup's first page.
@Composable
private fun WelcomeRow(icon: ImageVector, title: String, help: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(icon, Ink.accent)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(help, color = Ink.faint, fontSize = 13.sp)
        }
    }
}

// A green "✓ ..." line for a setup step that's done.
@Composable
private fun Done(text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Ink.good.copy(alpha = 0.14f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = Ink.good, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = Ink.good, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Back and Next. If the step isn't done yet, Next says "Skip for now" instead.
@Composable
private fun NextBack(onBack: () -> Unit, onNext: () -> Unit, nextReady: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DropButton("Back", onClick = onBack, kind = ButtonKind.TONAL, modifier = Modifier.weight(1f))
        DropButton(
            if (nextReady) "Next" else "Skip for now",
            onClick = onNext,
            kind = if (nextReady) ButtonKind.PRIMARY else ButtonKind.TONAL,
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun LineUpHelp() {
    Info(
        "Tap the camera in the middle for a sample. Use the arrows until the ring sits on your " +
            "camera, then the size buttons until the black dot just covers it."
    )
}

// ---------------------------------------------------------------------------------------
// Fold / unfold: shows the content only on the wanted screen. On the other screen it plays
// an animation asking you to fold or unfold, and switches over by itself once you have.
// (MainActivity works out the screen each time it opens or the screen changes.)
// ---------------------------------------------------------------------------------------

@Composable
fun ScreenGate(wanted: String, onSkip: () -> Unit, content: @Composable () -> Unit) {
    val screen by DropSettings.screen.collectAsState()
    if (screen == wanted) {
        content()
        return
    }

    val unfold = wanted == DropSettings.INNER
    InkCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FoldAnimation(unfold)
            Text(
                if (unfold) "Now unfold your phone" else "Fold your phone and use the cover screen",
                color = Ink.accent, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
            )
            Small(
                if (unfold) {
                    "Drop notices by itself and shows the inner screen's controls as soon as it's open."
                } else {
                    "Drop notices by itself. If Drop closes when you fold, open it again on the cover " +
                        "screen and setup carries on from here."
                }
            )
        }
    }
    DropButton("Skip (my phone doesn't fold)", onClick = onSkip, kind = ButtonKind.QUIET)
}

// A phone opening like a book (unfold = true) or closing (unfold = false), on a loop.
@Composable
fun FoldAnimation(unfold: Boolean) {
    val transition = rememberInfiniteTransition(label = "fold")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(FOLD_ANIMATION_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loop"
    )
    // Each loop: wait a moment, swing, then hold the end position.
    val swing = when {
        t < 0.2f -> 0f
        t < 0.7f -> FastOutSlowInEasing.transform((t - 0.2f) / 0.5f)
        else -> 1f
    }
    val open = if (unfold) swing else 1f - swing

    Canvas(modifier = Modifier.size(width = 220.dp, height = 200.dp)) {
        val u = 1.dp.toPx()
        val w = 80f * u                 // one half of the phone
        val h = 160f * u
        val top = (size.height - h) / 2f
        // Keep the phone centred: closed it's one half wide, open it's two.
        val hinge = size.width / 2f + (w / 2f) * (1f - open)
        val angle = open * PI.toFloat() // 0 = closed, PI = flat open
        val reach = -cos(angle) * w      // the right half's far edge, measured from the hinge
        val tilt = sin(angle) * 0.07f * h // a little perspective while it swings
        val farX = hinge + reach
        val frame = Ink.text.copy(alpha = 0.9f)
        val innerScreen = Color(0xFF0B1E4A)
        val stroke = Stroke(width = 2f * u)

        // Left half of the inner screen. Hidden under the right half while closed.
        drawRect(color = innerScreen, topLeft = Offset(hinge - w, top), size = Size(w, h))
        drawRect(color = frame, topLeft = Offset(hinge - w, top), size = Size(w, h), style = stroke)

        // Right half, swinging round the hinge.
        val panel = Path().apply {
            moveTo(hinge, top)
            lineTo(farX, top - tilt)
            lineTo(farX, top + h + tilt)
            lineTo(hinge, top + h)
            close()
        }
        val showingBack = reach < 0f    // still folded over: we see the cover screen side
        drawPath(panel, color = if (showingBack) Color(0xFF2B2B2B) else innerScreen)
        drawPath(panel, color = frame, style = stroke)

        // The cover screen and its camera, fading out as it opens.
        val coverAlpha = ((-reach / w - 0.6f) / 0.4f).coerceIn(0f, 1f)
        if (coverAlpha > 0f) {
            val left = minOf(farX, hinge) + 6f * u
            val width = kotlin.math.abs(reach) - 12f * u
            drawRect(
                color = Ink.accent.copy(alpha = 0.45f * coverAlpha),
                topLeft = Offset(left, top + 6f * u),
                size = Size(width.coerceAtLeast(0f), h - 12f * u)
            )
            drawCircle(Color.Black.copy(alpha = coverAlpha), 4f * u, Offset(left + width / 2f, top + 16f * u))
        }

        // The inner screen's camera (top of the right half), fading in once it's open.
        val innerAlpha = ((reach / w - 0.6f) / 0.4f).coerceIn(0f, 1f)
        if (innerAlpha > 0f) {
            drawCircle(Ink.accent.copy(alpha = innerAlpha), 4f * u, Offset(hinge + reach / 2f, top + 16f * u))
        }
    }
}

// ---------------------------------------------------------------------------------------
// Line up with the camera
// ---------------------------------------------------------------------------------------

// STEP 21: ringSwitch = true adds the "Blue ring around the camera" switch at the bottom.
@Composable
fun LineUpPanel(ringSwitch: Boolean = false) {
    // STEP 24 PART 2: 0 = 0.5 dp steps, 1 = 1 dp, 2 = 10 dp. Starts on 1 dp, like before.
    // STEP 26e: 0 = 0.25 dp, 1 = 0.5 dp, 2 = 1 dp, 3 = 10 dp. Still starts on 1 dp.
    var stepChoice by remember { mutableStateOf(2) }
    val bigSteps = stepChoice == 3
    val screen by DropSettings.screen.collectAsState()
    val nudgeX by DropSettings.offsetX.collectAsState()
    val nudgeY by DropSettings.offsetY.collectAsState()
    val camW by DropSettings.cameraWidth.collectAsState()
    val camH by DropSettings.cameraHeight.collectAsState()
    val view = LocalView.current

    // Shows the drop with the current numbers so you can see the change.
    fun preview() {
        val s = DropSettings
        show(
            Note(
                "line-up", "Drop", "Lining up the ${s.screen.value} screen",
                "Nudge x ${nudgeText(s.offsetX.value)}, y ${nudgeText(s.offsetY.value)} · camera ${s.cameraWidth.value} x ${s.cameraHeight.value} dp"
            )
        )
    }

    // STEP 16: the size and position change while you hold a button; the sample shows once
    // you let go (show = false while holding).
    fun resize(dw: Int, dh: Int, show: Boolean = true) {
        DropSettings.resize(dw, dh)
        if (show) preview()
    }

    // Move the drop, then show it with the new numbers so you can see where it landed.
    // dx, dy are the way the arrow points on the screen as you see it.
    fun nudge(dx: Int, dy: Int, show: Boolean = true) {
        if (dx == 0 && dy == 0) {
            DropSettings.reset()
        } else {
            val step = when (stepChoice) {
                0 -> 0.25f
                1 -> 0.5f
                3 -> 10f
                else -> 1f
            }
            val rotation = view.display?.rotation ?: Surface.ROTATION_0
            val (ux, uy) = moveToUpright(dx * step, dy * step, rotation)
            DropSettings.nudge(ux, uy)
        }
        if (show) preview()
    }

    InkCard {
        // Position: the arrow pad.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (screen == DropSettings.INNER) Icons.Rounded.TabletAndroid else Icons.Rounded.Smartphone,
                    contentDescription = null, tint = Ink.accent, modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Position · ${screenName(screen).lowercase()}",
                    color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                ValueChip("x ${nudgeText(nudgeX)} · y ${nudgeText(nudgeY)}")
            }
            ArrowPad(
                // While held: move without a sample. 10 dp steps never speed up past 10 dp.
                onMove = { dx, dy, times ->
                    val n = if (bigSteps) 1 else times
                    nudge(dx * n, dy * n, show = false)
                },
                onLetGo = { preview() },
                onCamera = { preview() }
            )
            Segmented(
                options = listOf("0.25", "0.5", "1 dp", "10 dp"),   // STEP 26e: 0.25 added (short labels so 4 fit)
                selected = stepChoice,
                onSelect = { stepChoice = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
        RowLine()
        // Camera size: two − / + rows.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Camera size", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            SizeStepper(
                "Width", camW,
                onMinus = { resize(-1, 0, show = false) }, onPlus = { resize(1, 0, show = false) },
                onLetGo = { preview() }
            )
            SizeStepper(
                "Height", camH,
                onMinus = { resize(0, -1, show = false) }, onPlus = { resize(0, 1, show = false) },
                onLetGo = { preview() }
            )
            Text(
                "Set the size with the phone held upright, so width means width.",
                color = Ink.faint, fontSize = 13.sp
            )
        }
        // STEP 26k: the blue ring switch that sat here is removed.
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DropButton(
            "Sample", onClick = { preview() },
            icon = Icons.Rounded.PlayArrow, kind = ButtonKind.TONAL, modifier = Modifier.weight(1f)
        )
        DropButton(
            "Reset screen", onClick = { nudge(0, 0) },
            icon = Icons.Rounded.RestartAlt, kind = ButtonKind.TONAL, modifier = Modifier.weight(1f)
        )
    }
}

// Four arrows around a picture of the camera. Tapping the camera shows a sample.
// STEP 16: hold an arrow to keep moving. onMove gets the direction and how many steps to take
// at once (more than 1 after holding a while); onLetGo runs when you lift your finger.
@Composable
private fun ArrowPad(onMove: (Int, Int, Int) -> Unit, onLetGo: () -> Unit, onCamera: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PadKey(Icons.Rounded.KeyboardArrowUp, "Up", { n -> onMove(0, -1, n) }, onLetGo)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PadKey(Icons.Rounded.KeyboardArrowLeft, "Left", { n -> onMove(-1, 0, n) }, onLetGo)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(2.dp, Ink.accent, CircleShape)
                    .clickable(onClick = onCamera),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Ink.raised)
                )
            }
            PadKey(Icons.Rounded.KeyboardArrowRight, "Right", { n -> onMove(1, 0, n) }, onLetGo)
        }
        PadKey(Icons.Rounded.KeyboardArrowDown, "Down", { n -> onMove(0, 1, n) }, onLetGo)
    }
}

// STEP 16: a button you can hold. It steps once as soon as you touch it, then (after
// HOLD_START_MS) keeps stepping, faster and faster, until you let go. onStep gets how many
// steps to take at once. onLetGo runs when your finger lifts (or slides off to scroll).
@Composable
private fun Modifier.holdToRepeat(
    onStep: (Int) -> Unit,
    onLetGo: () -> Unit,
    onPressed: (Boolean) -> Unit
): Modifier {
    val step by rememberUpdatedState(onStep)
    val letGo by rememberUpdatedState(onLetGo)
    val pressed by rememberUpdatedState(onPressed)
    val view = LocalView.current
    return this
        .semantics {
            role = Role.Button
            onClick {
                step(1)
                letGo()
                true
            }
        }
        .pointerInput(Unit) {
            coroutineScope {
                awaitEachGesture {
                    awaitFirstDown().consume()
                    pressed(true)
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    step(1)
                    val repeater = launch {
                        delay(HOLD_START_MS)
                        var gap = HOLD_FIRST_GAP_MS
                        var count = 0
                        while (isActive) {
                            step(if (count >= HOLD_BOOST_AFTER) HOLD_BOOST_STEPS else 1)
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            count++
                            delay(gap.toLong())
                            gap = (gap * HOLD_SPEED_UP).coerceAtLeast(HOLD_FASTEST_MS)
                        }
                    }
                    waitForUpOrCancellation()
                    repeater.cancel()
                    pressed(false)
                    letGo()
                }
            }
        }
}

@Composable
private fun PadKey(icon: ImageVector, name: String, onStep: (Int) -> Unit, onLetGo: () -> Unit) {
    var down by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (down) Ink.accent.copy(alpha = 0.35f) else Ink.raised)
            .holdToRepeat(onStep, onLetGo) { down = it },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = name, tint = Ink.text, modifier = Modifier.size(32.dp))
    }
}

// "Width   (−)  24 dp  (+)"
@Composable
private fun SizeStepper(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onLetGo: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Ink.soft, fontSize = 15.sp, modifier = Modifier.weight(1f))
        RoundKey(Icons.Rounded.Remove, "Smaller", onMinus, onLetGo)
        Text(
            "$value dp",
            color = Ink.accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(76.dp)
        )
        RoundKey(Icons.Rounded.Add, "Bigger", onPlus, onLetGo)
    }
}

// Holding it repeats too (the size only changes 1 dp at a time).
@Composable
private fun RoundKey(icon: ImageVector, name: String, onStep: () -> Unit, onLetGo: () -> Unit) {
    var down by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (down) Ink.accent.copy(alpha = 0.35f) else Ink.raised)
            .holdToRepeat({ onStep() }, onLetGo) { down = it },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = name, tint = Ink.text, modifier = Modifier.size(22.dp))
    }
}

// ---------------------------------------------------------------------------------------
// Samsung banners
// ---------------------------------------------------------------------------------------

@Composable
// howTo = the "How to" card, list = the apps. Both unless one is turned off (unfolded panes).
fun BannerPanel(openers: Openers?, howTo: Boolean = true, list: Boolean = true) {
    val apps by DropSettings.seenApps.collectAsState()
    val stillOn = apps.count { it.popsUp }

    if (howTo) HowToCard(
        "Samsung shows its own pop-up banner at the top as well as the drop. Turn off Pop-up for " +
            "each app you want only the drop for. Notifications still go to the shade, with sound.",
        "Tap Open next to an app, then turn off Pop-up (on some phones it's under Notification " +
            "types, or inside each Notification category). Press Back to come here."
    )
    if (!list || openers == null) return

    if (apps.isEmpty()) {
        InkCard {
            Text(
                "No apps yet. The list fills up as notifications arrive. Come back here after you've " +
                    "had a few messages.",
                color = Ink.soft, fontSize = 14.sp, lineHeight = 20.sp,
                modifier = Modifier.padding(18.dp)
            )
        }
        return
    }

    InkCard {
        // A summary line on top.
        StatusRow(
            title = if (stillOn == 0) "Only the drop" else "$stillOn of ${apps.size} still show banners",
            detail = if (stillOn == 0) "No app shows Samsung's banner as well." else "Open each yellow one and turn off Pop-up.",
            ok = stillOn == 0
        )
        for (app in apps) {
            RowLine()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(app.pkg, app.name)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.name, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    if (app.popsUp) {
                        Text("Samsung banner still on", color = Ink.warn, fontSize = 13.sp)
                    } else {
                        Text("Only the drop", color = Ink.good, fontSize = 13.sp)
                    }
                }
                DropButton(
                    "Open",
                    onClick = { openers.appNotifications(app.pkg) },
                    kind = if (app.popsUp) ButtonKind.PRIMARY else ButtonKind.TONAL,
                    small = true
                )
            }
        }
    }
    Help(
        "An app's line updates the next time it sends a notification (or straight away if one of " +
            "its notifications is in the shade)."
    )
}

// An app's own icon. If Android won't show it to Drop, the app's first letter instead.
@Composable
private fun AppIcon(pkg: String, name: String) {
    val context = LocalContext.current
    val icon = remember(pkg) {
        try {
            context.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
    if (icon != null) {
        Image(
            bitmap = icon,
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Ink.raised),
            contentAlignment = Alignment.Center
        ) {
            Text(name.take(1).uppercase(), color = Ink.accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ---------------------------------------------------------------------------------------
// Sliders and switches for the knobs in DropSettings
// ---------------------------------------------------------------------------------------

// A label, the number, a slider and a line of help. stack = how many sample drops to show
// when you let go (3 for the knobs about stacking, so you can see the pill).
// (STEP 21: not private any more, so the Media page in AlertScreens.kt can use it.)
@Composable
fun IntKnobRow(knob: IntKnob, stack: Int) {
    val v by knob.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                knob.label, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            ValueChip("$v ${knob.unit}".trim())
        }
        Slider(
            value = v.toFloat(),
            onValueChange = { DropSettings.set(knob, it.roundToInt()) },
            onValueChangeFinished = {
                previewSetting("${knob.label}: ${knob.value} ${knob.unit}".trim(), stack)
            },
            valueRange = knob.min.toFloat()..knob.max.toFloat(),
            colors = dropSliderColors()
        )
        Text(knob.help, color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun SwitchKnobRow(knob: SwitchKnob) {
    val on by knob.state.collectAsState()
    SwitchRow(
        label = knob.label,
        help = knob.help,
        checked = on,
        onChange = {
            DropSettings.set(knob, it)
            previewSetting(knob.label + if (it) ": on" else ": off")
        },
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
    )
}

// A label and help on the left, a switch on the right.
@Composable
private fun SwitchRow(
    label: String,
    help: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(help, color = Ink.faint, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = dropSwitchColors()
        )
    }
}
