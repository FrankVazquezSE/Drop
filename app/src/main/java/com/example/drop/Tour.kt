package com.example.drop

// WHAT IT IS
// Eight little practice screens at the end of setup (after Samsung's banners, before
// "All set"). Each one has a pretend phone with the real liquid drop on it (your own Drop
// style, Finish, Card height and corners), a hint saying what to try, and Next lights up
// once you've done it (or after a few seconds, so nobody gets stuck). Skip tour is always
// there. Nothing here posts a real notification, plays music or runs a gesture.
//   1. Tap the card: a pretend Messages screen slides up.
//   2. Swipe up or sideways: the card pulls back into the camera.
//   3. Swipe down on a message: the chat opens. Type (the keyboard only opens if you tap
//      the box) or tap a quick reply.
//   4. Tap the music pill: the player opens (same layout as the real one). Pause, skip,
//      swipe up to shrink it back.
//   5. Tap Volume / Brightness / Flashlight / Battery: the second pill buds out beside the
//      music pill, in your ring style and shape.
//   6. Tap, double tap, hold or swipe on a pretend camera: it shows what that does with your
//      own Gestures settings.
//   7. Drop style, Finish and Card animation chips: the drop changes right away (saved).
//   8. Sideways and unfolded: two little moving pictures. Turning the phone ticks it off.
// People who already finished setup see it once after this update (MainActivity checks
// Tour.seen). Settings > More > "Replay the tour" shows it again any time.
//
// TUNING KNOBS
// - TOUR_UNLOCK_MS: Next lights up after this long even if you didn't try the move.
// - TOUR_ARRIVE_MS / TOUR_LEAVE_MS: how long the drop takes to arrive / pull back.
// - TOUR_AGAIN_MS: after you put the card away, how long before it comes back to try again.
// - TOUR_APP_MS: how long the pretend app stays up after you tap the card.
// - TOUR_SWIPE_DP: how far you drag before it counts as a swipe.
// - TOUR_HOLD_MS / TOUR_DOUBLE_TAP_MS: hold and double tap timing on the pretend camera.
// - TOUR_PHONE_HEIGHT / TOUR_PHONE_HEIGHT_WIDE: how tall the pretend phone is, folded / unfolded.

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

// ---- Tuning knobs ----
private const val TOUR_UNLOCK_MS = 8000L
private const val TOUR_ARRIVE_MS = 750
private const val TOUR_LEAVE_MS = 450
private const val TOUR_AGAIN_MS = 1300L
private const val TOUR_APP_MS = 2200L
private const val TOUR_SWIPE_DP = 40f
private const val TOUR_HOLD_MS = 500L
private const val TOUR_DOUBLE_TAP_MS = 280L
private val TOUR_PHONE_HEIGHT = 250.dp
private val TOUR_PHONE_HEIGHT_WIDE = 360.dp

// Where the pretend camera sits (dp from the top of the pretend phone), like Home's picture.
private const val TOUR_CAMERA_Y = 12f
// Same sizes as the two-pane check in MainActivity.
private const val TOUR_WIDE_MIN_WIDTH = 600
private const val TOUR_WIDE_MIN_HEIGHT = 480
// The pretend song: 3:34 long.
private const val TOUR_SONG_S = 214

// The lessons, in order.
private const val L_TAP = 0
private const val L_SWIPE = 1
private const val L_REPLY = 2
private const val L_MUSIC = 3
private const val L_SECOND = 4
private const val L_GESTURES = 5
private const val L_THEME = 6
private const val L_SIDEWAYS = 7
private const val TOUR_LESSONS = 8

private val TOUR_TITLES = listOf(
    "Here comes a drop",
    "Put it away",
    "Reply without leaving",
    "Music sits on the camera",
    "Quick alerts beside it",
    "The camera is a button",
    "Make it yours",
    "Sideways and unfolded"
)
private val TOUR_TEXT = listOf(
    "Notifications pour out of the camera and spread into a card. Tap the card to open its app.",
    "Swipe the card up, or flick it sideways, and it pulls back into the camera.",
    "On a message, swipe down to open the chat. Tap the box to type, or tap a quick reply.",
    "While something plays, a small pill wraps the camera. Tap it for the player, and swipe " +
            "the player up to shrink it back.",
    "Volume, brightness, flashlight and other short alerts pop out as a little circle next " +
            "to the music pill.",
    "Tap, double tap, hold or swipe on the camera itself. Try one on the camera below.",
    "Pick a look. The drop above changes right away, and it's saved.",
    "Turned sideways, cards slide down from the top and music stands on the side camera. " +
            "Unfold and the drop follows you to the inner screen."
)

// Swipe directions on the pretend card.
private const val SWIPE_UP = 0
private const val SWIPE_DOWN = 1
private const val SWIPE_SIDE = 2

// The short alerts on lesson 5: name, icon, how full the ring is.
private class TourAlert(val name: String, val icon: ImageVector, val level: Float)
private val TOUR_ALERTS = listOf(
    TourAlert("Volume", Icons.Rounded.VolumeUp, 0.6f),
    TourAlert("Brightness", Icons.Rounded.BrightnessHigh, 0.8f),
    TourAlert("Flashlight", Icons.Rounded.FlashOn, 1f),
    TourAlert("Battery", Icons.Rounded.BatteryChargingFull, 0.68f)
)

// ---------------------------------------------------------------------------------------
// Whether the tour has been seen (so it only shows once after the update).
// ---------------------------------------------------------------------------------------
object Tour {
    val seen = MutableStateFlow(false)
    private var prefs: SharedPreferences? = null

    fun load(context: Context) {
        val p = context.applicationContext.getSharedPreferences("drop_app", Context.MODE_PRIVATE)
        prefs = p
        seen.value = p.getBoolean("tour_seen", false)
    }

    fun markSeen() {
        seen.value = true
        prefs?.edit()?.putBoolean("tour_seen", true)?.apply()
    }
}

// ---------------------------------------------------------------------------------------
// What's happening in the lesson on screen. A fresh one starts for each lesson.
// ---------------------------------------------------------------------------------------
private class TourPlay(val lesson: Int, private val scope: CoroutineScope) {
    // The drop: 0 = nothing, 1 = flowed down, 2 = bead, 3 = the full card (like Home's picture).
    val drop = Animatable(0f)
    // The second pill budding out (0 = hidden, 1 = out).
    val bud = Animatable(0f)
    // What step of the lesson we're on (e.g. 1 = chat open, 1 = player open).
    var phase by mutableIntStateOf(0)
    // You did the move this lesson asks for.
    var done by mutableStateOf(false)
    // Lesson 5: which alert you picked.
    var pick by mutableIntStateOf(0)
    // Lesson 6: the gesture you just did.
    var gesture by mutableStateOf<GestureKind?>(null)
    // Plays the card animation again.
    var replay by mutableIntStateOf(0)
    // Lesson 4: the pretend song.
    var playing by mutableStateOf(true)
    var seconds by mutableIntStateOf(3)
    // Lesson 3: what you sent, and what's in the reply box.
    val sent = mutableStateListOf<String>()
    var draft by mutableStateOf("")
    private var busy = false

    private fun open() = drop.value > 2.5f && !busy

    private suspend fun arriveNow() {
        drop.snapTo(0f)
        drop.animateTo(3f, tween(TOUR_ARRIVE_MS, easing = FastOutSlowInEasing))
        replay += 1
    }

    fun start() {
        when (lesson) {
            L_TAP, L_SWIPE, L_REPLY, L_THEME -> scope.launch {
                delay(400)
                arriveNow()
            }
            L_SECOND -> scope.launch {
                delay(400)
                bud.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
            }
            else -> {}
        }
    }

    // Lesson 7: the drop arrives again with the new look.
    fun again() {
        scope.launch { arriveNow() }
    }

    // The card pulls back into the camera; again = it comes back after a moment.
    private fun retract(again: Boolean) {
        scope.launch {
            busy = true
            drop.animateTo(0f, tween(TOUR_LEAVE_MS, easing = FastOutSlowInEasing))
            busy = false
            phase = 0
            if (again) {
                delay(TOUR_AGAIN_MS)
                arriveNow()
            }
        }
    }

    fun tapped() {
        when (lesson) {
            L_TAP -> if (phase == 0 && open()) {
                phase = 1
                done = true
                scope.launch {
                    busy = true
                    drop.animateTo(0f, tween(TOUR_LEAVE_MS))
                    delay(TOUR_APP_MS)
                    phase = 0
                    busy = false
                    delay(400)
                    arriveNow()
                }
            }
            L_THEME -> { replay += 1 }
            else -> {}
        }
    }

    fun swiped(dir: Int) {
        when (lesson) {
            L_SWIPE -> if (dir != SWIPE_DOWN && open()) {
                done = true
                retract(again = true)
            }
            L_REPLY -> when {
                phase == 0 && dir == SWIPE_DOWN && open() -> { phase = 1 }
                dir != SWIPE_DOWN && open() -> retract(again = true)
            }
            L_TAP, L_THEME -> if (dir != SWIPE_DOWN && open()) retract(again = true)
            L_MUSIC -> if (phase == 1 && dir == SWIPE_UP && open()) {
                scope.launch {
                    busy = true
                    drop.animateTo(2f, tween(300))
                    phase = 0
                    busy = false
                }
            }
            else -> {}
        }
    }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        sent.add(t)
        draft = ""
        phase = 2
        done = true
    }

    fun pillTapped() {
        if (phase != 0 || busy) return
        phase = 1
        scope.launch {
            drop.snapTo(2f)
            drop.animateTo(3f, tween(TOUR_ARRIVE_MS, easing = FastOutSlowInEasing))
        }
    }

    fun pause() {
        playing = !playing
        done = true
    }

    fun skip() {
        seconds = 0
        playing = true
        done = true
    }

    fun pickAlert(i: Int) {
        pick = i
        done = true
        scope.launch {
            bud.snapTo(0f)
            delay(80)
            bud.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
        }
    }

    fun did(kind: GestureKind) {
        gesture = kind
        done = true
    }
}

// ---------------------------------------------------------------------------------------
// The tour page itself.
// inSetup = shown as a setup page (Back goes to Samsung's banners). Otherwise it's on its own
// (after the update, or Settings > Replay the tour).
// ---------------------------------------------------------------------------------------
@Composable
fun TourScreen(inSetup: Boolean, onBack: () -> Unit, onFinish: () -> Unit) {
    var lesson by rememberSaveable { mutableIntStateOf(0) }
    var doneMask by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val play = remember(lesson) { TourPlay(lesson, scope) }
    var waited by remember(lesson) { mutableStateOf(false) }

    LaunchedEffect(play) {
        play.start()
        delay(TOUR_UNLOCK_MS)
        waited = true
    }
    LaunchedEffect(play, play.done) {
        if (play.done) doneMask = doneMask or (1 shl lesson)
    }
    val config = LocalConfiguration.current
    val sideways = config.orientation == Configuration.ORIENTATION_LANDSCAPE
    val ready = lesson >= L_THEME || waited || (doneMask and (1 shl lesson)) != 0

    fun goBack() {
        if (lesson > 0) {
            lesson -= 1
        } else {
            onBack()
        }
    }
    fun goNext() {
        if (!ready) return
        if (lesson < TOUR_LESSONS - 1) {
            lesson += 1
        } else {
            onFinish()
        }
    }
    // The phone's Back button: back a lesson (or out of the tour on the first one).
    BackHandler { goBack() }

    val wide = config.screenWidthDp >= TOUR_WIDE_MIN_WIDTH && config.screenHeightDp >= TOUR_WIDE_MIN_HEIGHT
    val title = TOUR_TITLES[lesson]
    val top: @Composable ColumnScope.() -> Unit = { TourTop(lesson, onSkip = onFinish) }
    val words: @Composable () -> Unit = {
        Text(TOUR_TEXT[lesson], color = Ink.soft, fontSize = 16.sp, lineHeight = 23.sp, textAlign = TextAlign.Center)
    }
    val stage: @Composable () -> Unit = { TourStage(play, if (wide) TOUR_PHONE_HEIGHT_WIDE else TOUR_PHONE_HEIGHT) }
    val hint: @Composable () -> Unit = { TourHint(play, sideways) }
    val extras: @Composable () -> Unit = { TourExtras(play) }
    val nav: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (lesson > 0 || inSetup) {
                DropButton("Back", onClick = { goBack() }, kind = ButtonKind.TONAL, modifier = Modifier.weight(1f))
            }
            DropButton(
                if (lesson == TOUR_LESSONS - 1) "Finish tour" else "Next",
                onClick = { goNext() },
                kind = if (ready) ButtonKind.PRIMARY else ButtonKind.TONAL,
                modifier = Modifier
                    .weight(1.4f)
                    .alpha(if (ready) 1f else 0.45f)
            )
        }
    }

    if (wide) {
        // Unfolded: the words, hint and Back / Next on the left; the pretend phone on the right.
        CompositionLocalProvider(LocalHasRail provides false) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    CompositionLocalProvider(LocalPane provides Pane.LEFT) {
                        Page(title, bottomSpace = 32.dp, header = top) {
                            words()
                            hint()
                            nav()
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    CompositionLocalProvider(LocalPane provides Pane.RIGHT) {
                        Page(title, bottomSpace = 32.dp, hero = {}) {
                            stage()
                            extras()
                        }
                    }
                }
            }
        }
    } else {
        Page(title, bottomSpace = 32.dp, header = top) {
            words()
            stage()
            hint()
            extras()
            nav()
        }
    }
}

// The little bars, "Try Drop · 3 of 8" and Skip tour.
@Composable
private fun TourTop(lesson: Int, onSkip: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 0 until TOUR_LESSONS) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (i <= lesson) Ink.accent else Ink.raised)
                )
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Try Drop · ${lesson + 1} of $TOUR_LESSONS", color = Ink.faint, fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Skip tour", color = Ink.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onSkip)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

// What to try, or a green tick once you have.
@Composable
private fun TourHint(play: TourPlay, sideways: Boolean) {
    val context = LocalContext.current
    val (text, ok) = when (play.lesson) {
        L_TAP -> if (play.phase == 1) "That opens the app" to true
        else if (play.done) "Tap it again if you like" to true
        else "Tap the card" to false
        L_SWIPE -> if (play.done) "Put away. It comes back so you can try again" to true
        else "Swipe up or sideways on the card" to false
        L_REPLY -> when (play.phase) {
            2 -> "Sent (just pretend, nothing really goes)" to true
            1 -> "Tap the box to type, or tap a quick reply" to false
            else -> "Swipe down on the card" to false
        }
        L_MUSIC -> when {
            play.phase == 0 -> "Tap the pill" to play.done
            !play.done -> "Tap pause" to false
            else -> "Swipe the player up to shrink it back" to true
        }
        L_SECOND -> if (play.done) "That's the second pill" to true else "Tap an alert below" to false
        L_GESTURES -> play.gesture?.let { k ->
            "${k.label}: ${Gestures.label(context, Gestures.choiceFor(k))}" to true
        } ?: ("Tap, double tap, hold or swipe on the camera" to false)
        L_THEME -> "Pick a look below" to false
        else -> if (sideways) "You're sideways. Try a Sample on Home" to true
        else "Turn your phone sideways to try it" to false
    }
    val tint = if (ok) Ink.good else Ink.accent
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.14f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (ok) Icons.Rounded.Check else Icons.Rounded.TouchApp,
            contentDescription = null, tint = tint, modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, color = tint, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------------------------------
// The pretend phone
// ---------------------------------------------------------------------------------------
@Composable
private fun TourStage(play: TourPlay, height: Dp) {
    if (play.lesson == L_SIDEWAYS) {
        SidewaysMinis()
        return
    }
    val cardHeightSet by DropSettings.cardHeight.state.collectAsState()
    val cardH = cardHeightSet.dp
    val phoneH = height + if (play.lesson == L_REPLY) 50.dp else 0.dp
    Box(
        Modifier
            .fillMaxWidth()
            .height(phoneH)
            .clip(RoundedCornerShape(22.dp))
            .wallpaper()
    ) {
        StatusRow()
        if (play.lesson == L_TAP || play.lesson == L_SWIPE || play.lesson == L_SECOND || play.lesson == L_THEME) {
            GhostApps(Modifier.align(Alignment.BottomCenter))
        }
        when (play.lesson) {
            L_TAP -> {
                TourDrop(play.drop.value, cardH, Modifier.tourTouch(play)) {
                    CardBannerLayer(replay = play.replay, accent = Ink.accent)
                    NoteText("Messages · Mom", "Are you streaming tonight?", cardHeightSet)
                }
                AnimatedVisibility(
                    visible = play.phase == 1,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut()
                ) { FakeApp() }
            }
            L_SWIPE -> {
                TourDrop(play.drop.value, cardH, Modifier.tourTouch(play)) {
                    NoteText("Messages · Mom", "Are you streaming tonight?", cardHeightSet)
                }
                SwipeArrows(Modifier.align(Alignment.TopCenter).padding(top = cardH + 40.dp))
            }
            L_REPLY -> {
                val h by animateDpAsState(if (play.phase >= 1) 236.dp else cardH, label = "chat")
                TourDrop(play.drop.value, h, Modifier.tourTouch(play)) {
                    if (play.phase == 0) NoteText("Messages · Mom", "Are you streaming tonight?", cardHeightSet)
                    else ChatCard(play)
                }
            }
            L_MUSIC -> {
                if (play.phase == 0) {
                    MusicPill(play, alert = null)
                } else {
                    TourDrop(play.drop.value, 186.dp, Modifier.tourTouch(play), fraction = 0.94f, cap = 420.dp) {
                        PlayerCard(play)
                    }
                }
                LaunchedEffect(play, play.playing) {
                    while (play.playing) {
                        delay(1000)
                        play.seconds = (play.seconds + 1) % TOUR_SONG_S
                    }
                }
            }
            L_SECOND -> {
                MusicPill(play, alert = TOUR_ALERTS[play.pick])
                val on by DropSettings.secondPill.state.collectAsState()
                Text(
                    if (on) "${TOUR_ALERTS[play.pick].name} beside the music"
                    else "Second pill is off in Theme, so short alerts take over the music pill",
                    color = Ink.onDropFaint, fontSize = 12.sp, textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 56.dp, start = 20.dp, end = 20.dp)
                )
            }
            L_GESTURES -> GestureStage(play)
            L_THEME -> {
                TourDrop(play.drop.value, cardH, Modifier.tourTouch(play)) {
                    CardBannerLayer(replay = play.replay, accent = Ink.accent)
                    NoteText("Messages · Mom", "Are you streaming tonight?", cardHeightSet)
                }
            }
        }
        // The camera, on top of everything (lesson 6 draws its own, bigger one).
        if (play.lesson != L_GESTURES) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (TOUR_CAMERA_Y - 7f).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.5.dp, Color(0xFF2A2A2A), CircleShape)
            )
        }
    }
}

// The real liquid drop, drawn like Home's picture: your Drop style, Finish and corners.
// progress: 0 = nothing, 1 = flowed down, 2 = bead, 3 = the full card.
// The content sits in the card and fades in once it has grown. touch = taps / swipes on it.
@Composable
private fun TourDrop(
    progress: Float,
    cardHeight: Dp,
    touch: Modifier = Modifier,
    fraction: Float = 0.88f,
    cap: Dp = 330.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val corner by DropSettings.cardCorner.state.collectAsState()
    val finish by DropSettings.cardFinish.state.collectAsState()
    val style by DropSettings.dropStyle.state.collectAsState()
    val fromCamera = style == DROP_STYLE_CAMERA
    val camY = TOUR_CAMERA_Y
    val camR = 7f
    val restingTop = camY + camR + (if (fromCamera) 3f else 8f)
    val contentAlpha = ((progress - 2.6f) / 0.4f).coerceIn(0f, 1f)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cardW = minOf(maxWidth * fraction, cap)
        if (progress > 0f) {
            Canvas(Modifier.matchParentSize()) {
                val u = density
                val cx = size.width / 2f
                val cy = camY * u
                val waistHalf = (camR + 5f) * u
                val beadHalf = waistHalf + 6f * u
                val top = restingTop * u
                val topEdge = if (fromCamera) cy - waistHalf else 0f
                val targetW = cardW.toPx()
                val targetH = cardHeight.toPx()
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
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = restingTop.dp)
                .width(cardW)
                .height(cardHeight)
                .clip(RoundedCornerShape(corner.dp))
                .then(touch)
                .alpha(contentAlpha),
            content = content
        )
    }
}

// Taps and swipes on the pretend card.
private fun Modifier.tourTouch(play: TourPlay): Modifier = pointerInput(play) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val far = TOUR_SWIPE_DP.dp.toPx()
        var fired = false
        var moved = 0f
        while (true) {
            val ev = awaitPointerEvent()
            val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
            if (!ch.pressed) break
            val d = ch.position - down.position
            moved = maxOf(moved, d.getDistance())
            if (!fired && d.getDistance() > far) {
                fired = true
                val dir = when {
                    abs(d.x) > abs(d.y) -> SWIPE_SIDE
                    d.y < 0f -> SWIPE_UP
                    else -> SWIPE_DOWN
                }
                play.swiped(dir)
            }
        }
        if (!fired && moved < viewConfiguration.touchSlop) play.tapped()
    }
}

// Tap, double tap, hold and swipes on lesson 6's pretend camera.
private fun Modifier.tourGestures(play: TourPlay): Modifier = pointerInput(play) {
    awaitEachGesture {
        val down = awaitFirstDown()
        val far = TOUR_SWIPE_DP.dp.toPx()
        var kind: GestureKind? = null
        var lifted = false
        val finished = withTimeoutOrNull(TOUR_HOLD_MS) {
            while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (!ch.pressed) {
                    lifted = true
                    break
                }
                val d = ch.position - down.position
                if (d.getDistance() > far) {
                    kind = when {
                        abs(d.x) > abs(d.y) -> if (d.x < 0f) GestureKind.SWIPE_LEFT else GestureKind.SWIPE_RIGHT
                        d.y > 0f -> GestureKind.SWIPE_DOWN
                        else -> null   // swipe up isn't a camera gesture
                    }
                    ch.consume()
                    break
                }
            }
            true
        }
        if (finished == null) {
            kind = GestureKind.LONG_PRESS
        } else if (lifted && kind == null) {
            val second = withTimeoutOrNull(TOUR_DOUBLE_TAP_MS) { awaitFirstDown() }
            kind = if (second != null) GestureKind.DOUBLE_TAP else GestureKind.TAP
        }
        kind?.let { play.did(it) }
    }
}

// "9:41" and "84%" along the top of the pretend phone.
@Composable
private fun StatusRow() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
    ) {
        Text("9:41", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text("84%", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Faint shapes standing for another app on the screen.
@Composable
private fun GhostApps(modifier: Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(3) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f))
            )
        }
    }
}

// The green Messages logo on the pretend cards.
@Composable
private fun AppLogo(size: Dp) {
    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Color(0xFF34C759)),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.ChatBubble, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.55f))
    }
}

// Logo on the left, bold title and message on the right, like the real card.
@Composable
private fun NoteText(title: String, line: String, cardHeight: Int) {
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLogo(minOf(36f, cardHeight - 14f).coerceAtLeast(20f).dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink.onDrop, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(line, color = Ink.onDropFaint, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// Lesson 1: the pretend Messages app that slides up when you tap the card.
@Composable
private fun FakeApp() {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1016))
            .padding(top = 30.dp, start = 14.dp, end = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = Color.White)
            AppLogo(26.dp)
            Spacer(Modifier.width(10.dp))
            Text("Mom", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Bubble("Are you streaming tonight?", mine = false)
        Text("Messages (pretend)", color = Ink.onDropFaint, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

// Lesson 2: arrows that pulse under the card.
@Composable
private fun SwipeArrows(modifier: Modifier) {
    val pulse by rememberInfiniteTransition(label = "arrows").animateFloat(
        0.25f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse), label = "pulse"
    )
    Row(modifier.alpha(pulse), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
    }
}

// A chat bubble: yours on the right in the app color, theirs on the left.
@Composable
private fun Bubble(text: String, mine: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Text(
            text,
            color = if (mine) Ink.onAccent else Color.White,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (mine) Ink.accent else Color(0xFF26243A))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

// Lesson 3: the chat card, with quick replies and the reply box.
@Composable
private fun ChatCard(play: TourPlay) {
    val focus = LocalFocusManager.current
    val sendNow = { text: String ->
        play.send(text)
        focus.clearFocus()
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppLogo(22.dp)
            Spacer(Modifier.width(8.dp))
            Text("Mom", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.Bottom)
        ) {
            Bubble("Are you streaming tonight?", mine = false)
            Bubble("Dinner at 7 first", mine = false)
            for (s in play.sent.takeLast(2)) Bubble(s, mine = true)
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (quick in listOf("On my way!", "👍", "Can't talk now")) {
                Text(
                    quick, color = Color.White, fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { sendNow(quick) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1B1A28))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = play.draft,
                    onValueChange = { play.draft = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                    cursorBrush = SolidColor(Ink.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendNow(play.draft) }),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (play.draft.isEmpty()) Text("Reply…", color = Ink.onDropFaint, fontSize = 13.sp)
                            inner()
                        }
                    }
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Ink.accent)
                    .clickable { sendNow(play.draft) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Ink.onAccent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// Lessons 4 and 5: the music pill on the camera (with the second pill beside it when
// alert isn't null). Uses the same drawing as Theme > Second pill.
@Composable
private fun BoxScope.MusicPill(play: TourPlay, alert: TourAlert?) {
    val ring by DropSettings.ringStyle.state.collectAsState()
    val shape by DropSettings.pillShape.state.collectAsState()
    val ringOn by DropSettings.progressRing.state.collectAsState()
    val on by DropSettings.secondPill.state.collectAsState()
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .offset(y = (TOUR_CAMERA_Y - 26f).dp)   // the pill's middle on the camera
            .fillMaxWidth()
            .height(52.dp)
    ) {
        SecondPillDrawing(
            shape = shape,
            ring = ring,
            ringOn = ringOn,
            amount = if (alert != null && on) play.bud.value else 0f,
            pillWidth = 150.dp,
            modifier = Modifier.fillMaxSize(),
            icon = alert?.icon ?: Icons.Rounded.BatteryChargingFull,
            fill = alert?.level ?: -1f,
            centerPill = true
        )
    }
    if (alert == null) {
        // Lesson 4: tap the pill to open the player.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .size(width = 180.dp, height = 46.dp)
                .pointerInput(play) { detectTapGestures { play.pillTapped() } }
        )
    }
}

// Lesson 4: the open player, laid out like the real one.
@Composable
private fun PlayerCard(play: TourPlay) {
    val s = play.seconds
    val left = TOUR_SONG_S - s
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF8EC5E8), Color(0xFF1D2C4A))))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Glass Rain", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("The Dew Points · Spotify", color = Ink.onDropFaint, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(12.dp))
        val f = s / TOUR_SONG_S.toFloat()
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val y = size.height / 2f
            drawLine(Color.White.copy(alpha = 0.2f), Offset(0f, y), Offset(size.width, y), 3.dp.toPx(), StrokeCap.Round)
            drawLine(Color.White, Offset(0f, y), Offset(size.width * f, y), 3.dp.toPx(), StrokeCap.Round)
            drawCircle(Color.White, 5.dp.toPx(), Offset(size.width * f, y))
        }
        Row(Modifier.fillMaxWidth()) {
            Text("${s / 60}:${"%02d".format(s % 60)}", color = Ink.onDropFaint, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("-${left / 60}:${"%02d".format(left % 60)}", color = Ink.onDropFaint, fontSize = 11.sp)
        }
        Spacer(Modifier.height(2.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = Ink.onDropFaint, modifier = Modifier.size(22.dp))
            Icon(
                Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable { play.skip() }
            )
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { play.pause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (play.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (play.playing) "Pause" else "Play",
                    tint = Color.Black, modifier = Modifier.size(28.dp)
                )
            }
            Icon(
                Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable { play.skip() }
            )
            Icon(Icons.Rounded.Repeat, contentDescription = null, tint = Ink.onDropFaint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 28.dp, height = 3.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.3f))
        )
    }
}

// Lesson 6: a bigger pretend camera with rings, and what your last gesture does.
@Composable
private fun BoxScope.GestureStage(play: TourPlay) {
    val context = LocalContext.current
    val accent = Ink.accent
    val pulse by rememberInfiniteTransition(label = "rings").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "pulse"
    )
    Canvas(
        Modifier
            .align(Alignment.TopCenter)
            .size(width = 160.dp, height = 90.dp)
    ) {
        val c = Offset(size.width / 2f, 30.dp.toPx())
        for (i in 0 until 3) {
            val p = (pulse + i / 3f) % 1f
            drawCircle(accent.copy(alpha = 0.5f * (1f - p)), (10f + 34f * p) * density, c, style = Stroke(2.dp.toPx()))
        }
        drawCircle(Color.Black, 9.dp.toPx(), c)
        drawCircle(Color(0xFF2A2A2A), 9.dp.toPx(), c, style = Stroke(1.5.dp.toPx()))
    }
    // Where you touch: a generous area round the camera.
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .size(width = 180.dp, height = 100.dp)
            .tourGestures(play)
    )
    val k = play.gesture
    Column(
        Modifier
            .align(Alignment.Center)
            .padding(top = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (k == null) {
            Text("Try it on this camera", color = Ink.onDropFaint, fontSize = 13.sp)
        } else {
            val choice = Gestures.choiceFor(k)
            Icon(Gestures.icon(choice), contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(6.dp))
            Text(k.label, color = Ink.onDropFaint, fontSize = 12.sp)
            Text(Gestures.label(context, choice), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("(nothing really runs here)", color = Ink.onDropFaint, fontSize = 11.sp)
        }
    }
}

// Lesson 8: two little moving pictures, sideways and unfolded.
@Composable
private fun SidewaysMinis() {
    val accent = Ink.accent
    val t by rememberInfiniteTransition(label = "minis").animateFloat(
        0f, 1f, infiniteRepeatable(tween(3600, easing = LinearEasing)), label = "t"
    )
    // 0 → 1 as the card arrives, holds, then 1 → 0 as it leaves.
    val s = when {
        t < 0.2f -> FastOutSlowInEasing.transform(t / 0.2f)
        t < 0.75f -> 1f
        t < 0.95f -> 1f - FastOutSlowInEasing.transform((t - 0.75f) / 0.2f)
        else -> 0f
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(RoundedCornerShape(18.dp))
                .wallpaper()
        ) {
            Canvas(Modifier.matchParentSize()) {
                val u = density
                // The card slides down from the top centre (flat top, round bottom corners).
                val w = size.width * 0.5f
                val h = 34f * u
                val left = (size.width - w) / 2f
                val bottomY = s * (h + 8f * u)
                if (s > 0f) {
                    drawRoundRect(Color.Black, Offset(left, bottomY - h - 20f * u), Size(w, h + 20f * u), CornerRadius(14f * u))
                    drawRoundRect(
                        Color.White.copy(alpha = 0.3f), Offset(left, bottomY - h - 20f * u), Size(w, h + 20f * u),
                        CornerRadius(14f * u), style = Stroke(1.2f * u)
                    )
                    drawCircle(Color(0xFF34C759), 9f * u, Offset(left + 20f * u, bottomY - h / 2f))
                    drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(left + 36f * u, bottomY - h / 2f - 8f * u), Size(w * 0.42f, 5f * u), CornerRadius(2.5f * u))
                    drawRoundRect(Color.White.copy(alpha = 0.4f), Offset(left + 36f * u, bottomY - h / 2f + 3f * u), Size(w * 0.55f, 4f * u), CornerRadius(2f * u))
                }
                // The side camera with the tall music pill standing on it.
                val cy = size.height * 0.5f
                drawRoundRect(Color.Black, Offset(-16f * u, cy - 34f * u), Size(42f * u, 70f * u), CornerRadius(20f * u))
                drawCircle(Color(0xFF1C1C22), 5f * u, Offset(12f * u, cy - 18f * u))
                listOf(8f, 14f, 10f).forEachIndexed { i, bh ->
                    drawRoundRect(accent, Offset(6f * u + i * 5f * u, cy + 20f * u - bh * u), Size(3f * u, bh * u), CornerRadius(1.5f * u))
                }
            }
        }
        Text(
            "Sideways: cards slide down from the top, music stands on the side camera",
            color = Ink.faint, fontSize = 12.sp, textAlign = TextAlign.Center
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(RoundedCornerShape(18.dp))
                .wallpaper()
        ) {
            Canvas(Modifier.matchParentSize()) {
                val u = density
                // The crease down the middle.
                drawLine(Color.White.copy(alpha = 0.1f), Offset(size.width / 2f, 6f * u), Offset(size.width / 2f, size.height - 6f * u), 1.5f * u)
                // The drop under the inner camera (on the right half).
                val cx = size.width * 0.75f
                val cy = 12f * u
                val w = minOf(150f * u, size.width * 0.42f)
                val h = 34f * u * s
                if (s > 0f) {
                    drawRect(Color.Black, Offset(cx - 12f * u, 0f), Size(24f * u, 20f * u))
                    drawRoundRect(Color.Black, Offset(cx - w / 2f, 20f * u), Size(w, h), CornerRadius(12f * u))
                    drawRoundRect(Color.White.copy(alpha = 0.3f), Offset(cx - w / 2f, 20f * u), Size(w, h), CornerRadius(12f * u), style = Stroke(1.2f * u))
                    if (s > 0.9f) {
                        drawCircle(Color(0xFF34C759), 8f * u, Offset(cx - w / 2f + 18f * u, 20f * u + h / 2f))
                        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(cx - w / 2f + 32f * u, 20f * u + h / 2f - 6f * u), Size(w * 0.45f, 4f * u), CornerRadius(2f * u))
                    }
                }
                drawCircle(Color.Black, 6f * u, Offset(cx, cy))
            }
        }
        Text(
            "Unfolded: the same drop, under the inner camera",
            color = Ink.faint, fontSize = 12.sp, textAlign = TextAlign.Center
        )
    }
}

// ---------------------------------------------------------------------------------------
// Things under the pretend phone (chips and lists)
// ---------------------------------------------------------------------------------------
@Composable
private fun TourExtras(play: TourPlay) {
    val context = LocalContext.current
    when (play.lesson) {
        L_SECOND -> {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TOUR_ALERTS.forEachIndexed { i, a ->
                    TourChip(a.name, on = play.done && play.pick == i, icon = a.icon) { play.pickAlert(i) }
                }
            }
        }
        L_GESTURES -> {
            val enabled by Gestures.enabled.collectAsState()
            InkCard {
                GestureKind.values().forEachIndexed { i, k ->
                    if (i > 0) RowLine()
                    val picked = play.gesture == k
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(if (picked) Ink.accent.copy(alpha = 0.14f) else Color.Transparent)
                            .padding(horizontal = 18.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(k.icon, contentDescription = null, tint = if (picked) Ink.accent else Ink.faint, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            k.label, color = Ink.text, fontSize = 14.sp,
                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            Gestures.label(context, Gestures.choiceFor(k)),
                            color = if (picked) Ink.accent else Ink.faint, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Text(
                if (enabled) "These are your own settings. Change them on the Gestures tab."
                else "Camera gestures are switched off on the Gestures tab. Switch them on to use these.",
                color = Ink.faint, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center
            )
        }
        L_THEME -> {
            val style by DropSettings.dropStyle.state.collectAsState()
            val finish by DropSettings.cardFinish.state.collectAsState()
            val banner by DropSettings.cardBanner.state.collectAsState()
            TourChoice("Drop style", DROP_STYLE_NAMES, style) {
                DropSettings.set(DropSettings.dropStyle, it)
                play.again()
            }
            TourChoice("Finish", FINISH_NAMES, finish) {
                DropSettings.set(DropSettings.cardFinish, it)
                play.again()
            }
            // "Your own" (a GIF you pick) is left out here; it's in Theme > Card.
            TourChoice("Card animation", BANNER_NAMES.take(BANNER_CUSTOM), banner) {
                DropSettings.set(DropSettings.cardBanner, it)
                play.again()
            }
            Text(
                "More in Theme > Card: height, corners, colors and your own GIF.",
                color = Ink.faint, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center
            )
        }
        else -> {}
    }
}

// A label with a row of chips under it; the picked one is filled in.
@Composable
private fun TourChoice(label: String, names: List<String>, picked: Int, onPick: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = Ink.faint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            names.forEachIndexed { i, n -> TourChip(n, on = i == picked) { onPick(i) } }
        }
    }
}

@Composable
private fun TourChip(text: String, on: Boolean, icon: ImageVector? = null, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (on) Ink.accent else Ink.raised)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (on) Ink.onAccent else Ink.text, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text, color = if (on) Ink.onAccent else Ink.text, fontSize = 13.sp,
            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium
        )
    }
}
