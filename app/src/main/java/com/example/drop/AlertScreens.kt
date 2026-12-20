package com.example.drop

import android.Manifest
import android.content.Context
import android.content.res.Configuration
import android.content.Intent
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.roundToInt

private const val GRID_COLUMNS = 2
private const val TILE_HEIGHT = 128     // dp
private const val TILE_GAP = 10         // dp
private const val GROW_MS = 320
private const val SAMPLE_GAP_MS = 2500L
private const val BARS_MS = 900

// ---------------------------------------------------------------------------------------
// Drop's colors
// ---------------------------------------------------------------------------------------
//
// The app colors you can pick on the Theme tab. Each has a version for dark mode and one for
// light mode (on = text and icons sitting on that color). TUNING KNOB: add your own line here.
class AppColor(val name: String, val dark: Color, val onDark: Color, val light: Color, val onLight: Color)

val APP_COLORS = listOf(
    AppColor("Blue", Color(0xFF8FD0FF), Color(0xFF062238), Color(0xFF1A6FB5), Color.White),
    AppColor("Periwinkle", Color(0xFFAEB9FF), Color(0xFF141B4D), Color(0xFF4655C9), Color.White),
    AppColor("Mint", Color(0xFF7EE2C4), Color(0xFF04281F), Color(0xFF0F8A68), Color.White),
    AppColor("Coral", Color(0xFFFF9E80), Color(0xFF3A1206), Color(0xFFC2491F), Color.White),
    AppColor("Lilac", Color(0xFFC3B1FF), Color(0xFF221446), Color(0xFF6E4FD1), Color.White),
    AppColor("Amber", Color(0xFFFFC66E), Color(0xFF3A2400), Color(0xFFA86400), Color.White)
)

// The app color you get until you pick one: Lilac, to match the app icon.
// (The number is its place in the list above, counting from 0.)
const val DEFAULT_APP_COLOR = 4

// TUNING KNOB: how strong the glow at the top of every page is (0 = none, 1 = full app color).
const val GLOW_DARK = 0.20f
const val GLOW_LIGHT = 0.22f

// Appearance choices on the Theme tab.
const val THEME_SYSTEM = 0   // follow the phone's dark mode setting
const val THEME_DARK = 1
const val THEME_LIGHT = 2

// Every color the app uses. Each one has a dark-mode value (first) and a light-mode value
// (second). When dark mode flips, every screen redraws with the other set.
// (The drop itself, and the ring around the camera, keep their own colors.)
object Ink {
    var mode by mutableIntStateOf(THEME_SYSTEM)
        private set
    var colorIndex by mutableIntStateOf(DEFAULT_APP_COLOR)
        private set
    var dark by mutableStateOf(true)
        private set

    private fun pick(dark: Long, light: Long) = Color(if (this.dark) dark else light)
    private val appColor: AppColor get() = APP_COLORS.getOrElse(colorIndex) { APP_COLORS[DEFAULT_APP_COLOR] }

    val accent: Color get() = if (dark) appColor.dark else appColor.light
    val onAccent: Color get() = if (dark) appColor.onDark else appColor.onLight

    val bg: Color get() = pick(0xFF08090C, 0xFFF2F4F7)        // behind everything
    val surface: Color get() = pick(0xFF13161D, 0xFFFFFFFF)   // the cards
    val raised: Color get() = pick(0xFF1F242E, 0xFFE8EBF0)    // buttons inside cards
    val line: Color get() = pick(0xFF222733, 0xFFE4E7EC)      // thin lines between rows
    val stageTop: Color get() = pick(0xFF1A2A47, 0xFFDCE7F8)  // top of the little drop picture on Home
    val navBg: Color get() = pick(0xFF000000, 0xFFFFFFFF)     // the bottom bar
    val text: Color get() = pick(0xFFFFFFFF, 0xFF10131A)
    val soft: Color get() = pick(0xFFD3D9E3, 0xFF323A48)      // longer text
    val faint: Color get() = pick(0xFF8E99AB, 0xFF667085)     // small grey text
    val off: Color get() = pick(0xFF5B6475, 0xFFA3AAB6)       // switched-off icons
    val warn: Color get() = pick(0xFFFFD479, 0xFFB26B00)      // yellow warnings
    val good: Color get() = pick(0xFF7EE2A8, 0xFF16884A)      // green ticks
    // The glow at the top of the app: the background mixed with a little of the app color.
    val glow: Color get() = lerp(bg, accent, if (dark) GLOW_DARK else GLOW_LIGHT)

    // Text on the black drop in the previews: always light, in both modes.
    val onDrop = Color.White
    val onDropFaint = Color(0xFF9AA6B8)

    // Reads the saved choices. MainActivity calls this when it starts.
    fun load(context: Context) {
        val p = prefs(context)
        mode = p.getInt("theme_mode", THEME_SYSTEM).coerceIn(THEME_SYSTEM, THEME_LIGHT)
        colorIndex = p.getInt("app_color", DEFAULT_APP_COLOR).coerceIn(0, APP_COLORS.size - 1)
        refresh(context)
    }

    // Works out dark or light again (MainActivity calls this when the phone's setting changes).
    fun refresh(context: Context) {
        val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val systemDark = night != Configuration.UI_MODE_NIGHT_NO
        dark = when (mode) {
            THEME_DARK -> true
            THEME_LIGHT -> false
            else -> systemDark
        }
    }

    fun setMode(context: Context, newMode: Int) {
        mode = newMode
        prefs(context).edit().putInt("theme_mode", newMode).apply()
        refresh(context)
    }

    fun setColor(context: Context, index: Int) {
        colorIndex = index
        prefs(context).edit().putInt("app_color", index).apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("drop_app", Context.MODE_PRIVATE)
}

// The app's own background: the page color with a soft glow of the app color at the top,
// like the app icon. Solid, nothing see-through.
fun Modifier.appBackground(): Modifier = this.drawBehind {
    drawRect(Ink.bg)
    drawRect(
        Brush.radialGradient(
            listOf(Ink.glow, Ink.bg),
            center = Offset(size.width / 2f, 0f),
            radius = minOf(size.width * 0.95f, 700.dp.toPx())
        )
    )
}

// A dark phone-wallpaper background for the previews: a warm glow top left, a blue one top right.
fun Modifier.wallpaper(): Modifier = this.drawBehind {
    drawRect(Color(0xFF0B0E19))
    drawRect(
        Brush.radialGradient(
            listOf(Color(0xFF7A2E1F), Color.Transparent),
            center = Offset(size.width * 0.2f, 0f),
            radius = size.width * 0.55f
        )
    )
    drawRect(
        Brush.radialGradient(
            listOf(Color(0xFF2A3F86), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.15f),
            radius = size.width * 0.5f
        )
    )
}

// ---------------------------------------------------------------------------------------
// Small building blocks
// ---------------------------------------------------------------------------------------

// A rounded dark card. Things inside it are stacked top to bottom.
@Composable
fun InkCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Ink.surface),
        content = content
    )
}

// Grey capitals above a section, like "ALERTS".
@Composable
fun SectionLabel(text: String) {
    Text(
        text,
        color = Ink.faint,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 14.dp, start = 6.dp)
    )
}

// Drop's button. PRIMARY = filled with the accent color (the main thing to tap),
// TONAL = dark grey, QUIET = just accent-colored text. small = a shorter one for inside rows.
enum class ButtonKind { PRIMARY, TONAL, QUIET }

@Composable
fun DropButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    kind: ButtonKind = ButtonKind.PRIMARY,
    small: Boolean = false
) {
    val back = when (kind) {
        ButtonKind.PRIMARY -> Ink.accent
        ButtonKind.TONAL -> Ink.raised
        ButtonKind.QUIET -> Color.Transparent
    }
    val front = when (kind) {
        ButtonKind.PRIMARY -> Ink.onAccent
        ButtonKind.TONAL -> Ink.text
        ButtonKind.QUIET -> Ink.accent
    }
    Row(
        modifier = modifier
            .height(if (small) 38.dp else 52.dp)
            .clip(RoundedCornerShape(50))
            .background(back)
            .clickable(onClick = onClick)
            .padding(horizontal = if (small) 16.dp else 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = front, modifier = Modifier.size(if (small) 18.dp else 20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            color = front,
            fontSize = if (small) 14.sp else 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// A small rounded label with a number in it, like "24 dp" next to a slider.
@Composable
fun ValueChip(text: String, color: Color = Ink.accent) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

// A thin line between rows in a card.
@Composable
fun RowLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Ink.line)
    )
}

// Two or three buttons joined into one pill; the chosen one is Drop blue.
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Ink.raised)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (on) Ink.accent else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = if (on) Ink.onAccent else Ink.faint, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

// The switch colors used everywhere.
@Composable
fun dropSwitchColors(): SwitchColors = SwitchDefaults.colors(
    checkedThumbColor = Ink.onAccent,
    checkedTrackColor = Ink.accent,
    uncheckedThumbColor = Ink.faint,
    uncheckedTrackColor = Ink.raised,
    uncheckedBorderColor = Ink.raised
)

// An icon in a rounded square tinted with its own color, like the ones at the start of each
// alert row.
@Composable
fun IconTile(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

// ---------------------------------------------------------------------------------------
// The Alerts list on Home
// ---------------------------------------------------------------------------------------

// STEP 17: the Alerts on Home are a grid of tiles. Each tile shows a little drop pill (a sample
// of the group's first alert that's on), the group's name, how many of its alerts are on, and
// a bar with one piece per alert. Tap a tile and it grows open in place: the other groups
// shrink to small chips above and below it, and the open tile lists its alerts with a switch
// each (tap a row for its page, like before) and "Play all as samples". Tap the black pill at
// the top of the open tile, or ✕, to close it. Media, live updates & more is one wide tile
// with a little player (what's playing now) and a chip for each of its alerts.
@Composable
fun AlertsSection(onOpen: (String) -> Unit) {
    val styles by Alerts.styles.collectAsState()
    var openGroup by rememberSaveable { mutableStateOf<String?>(null) }
    val onTotal = Alerts.all.count { (styles[it.id] ?: Alerts.defaults(it)).on }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            "Alerts", color = Ink.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
        Text("$onTotal of ${Alerts.all.size} on", color = Ink.faint, fontSize = 13.sp)
    }
    BluetoothPermissionCard(styles)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(tween(GROW_MS)),
        verticalArrangement = Arrangement.spacedBy(TILE_GAP.dp)
    ) {
        Crossfade(targetState = openGroup, animationSpec = tween(GROW_MS / 2), label = "alerts") { openTitle ->
            val open = Alerts.groups.firstOrNull { it.title == openTitle }
            Column(verticalArrangement = Arrangement.spacedBy(TILE_GAP.dp)) {
                if (open == null) {
                    for (row in Alerts.groups.chunked(GRID_COLUMNS)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(TILE_GAP.dp)) {
                            for (g in row) {
                                GroupTile(g, styles, Modifier.weight(1f)) { openGroup = g.title }
                            }
                            repeat(GRID_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                } else {
                    val i = Alerts.groups.indexOf(open)
                    GroupChips(Alerts.groups.take(i)) { openGroup = it.title }
                    OpenGroup(open, styles, onOpen, onClose = { openGroup = null })
                    GroupChips(Alerts.groups.drop(i + 1)) { openGroup = it.title }
                }
            }
        }
        MediaTile(styles, onOpen)
    }
}

// One group as a tile: mini pill, name, "3 of 5 on", and the bar.
@Composable
private fun GroupTile(group: AlertGroup, styles: Map<String, AlertStyle>, modifier: Modifier, onClick: () -> Unit) {
    val list = group.alerts.map { it to (styles[it.id] ?: Alerts.defaults(it)) }
    val onCount = list.count { it.second.on }
    val sample = list.firstOrNull { it.second.on } ?: list.first()
    Column(
        modifier = modifier
            .height(TILE_HEIGHT.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Ink.surface)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        MiniPill(sample.first, sample.second, dim = onCount == 0)
        Spacer(Modifier.weight(1f))
        Text(
            group.title, color = Ink.text, fontSize = 15.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text("$onCount of ${list.size} on", color = Ink.faint, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        SegmentBar(list.map { it.second.on })
    }
}

// A tiny black drop pill: the alert's icon in its color, and its sample word and value.
@Composable
private fun MiniPill(d: AlertDef, s: AlertStyle, dim: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Black)
            .padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (dim) Ink.off else Color(s.accent)),
            contentAlignment = Alignment.Center
        ) {
            Icon(d.icons.first(), contentDescription = null, tint = Color.Black.copy(alpha = 0.75f), modifier = Modifier.size(13.dp))
        }
        Spacer(Modifier.width(7.dp))
        Text(
            if (dim) "All off" else "${d.word} · ${d.value}",
            color = if (dim) Ink.onDropFaint else Ink.onDrop, fontSize = 11.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

// One piece per alert: app color if it's on, grey if it's off.
@Composable
private fun SegmentBar(on: List<Boolean>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (isOn in on) {
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isOn) Ink.accent else Ink.line)
            )
        }
    }
}

// The other groups, shrunk to small chips while one is open (three to a row).
@Composable
private fun GroupChips(groups: List<AlertGroup>, onPick: (AlertGroup) -> Unit) {
    for (row in groups.chunked(3)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (g in row) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Ink.surface)
                        .clickable { onPick(g) }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(g.icon, contentDescription = null, tint = Ink.faint, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        g.title.substringBefore(" &"), color = Ink.faint, fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

// The open group: a black pill on top (tap it or ✕ to close), then its alerts spread out.
@Composable
private fun OpenGroup(
    group: AlertGroup,
    styles: Map<String, AlertStyle>,
    onOpen: (String) -> Unit,
    onClose: () -> Unit
) {
    val onCount = group.alerts.count { (styles[it.id] ?: Alerts.defaults(it)).on }
    val scope = rememberCoroutineScope()
    var samples by remember { mutableStateOf<Job?>(null) }
    // Starts hidden and spreads open straight away, like the drop.
    val spread = remember(group.title) { MutableTransitionState(false).apply { targetState = true } }
    val shape = RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Ink.surface)
            .border(1.dp, Ink.accent.copy(alpha = 0.35f), shape)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Icon(group.icon, contentDescription = null, tint = Ink.onAccent, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    group.title, color = Ink.onDrop, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                )
                Text("$onCount of ${group.alerts.size}", color = Ink.onDropFaint, fontSize = 12.sp)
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
            enter = expandVertically(tween(GROW_MS)) + fadeIn(tween(GROW_MS))
        ) {
            Column {
                Spacer(Modifier.height(4.dp))
                group.alerts.forEachIndexed { i, d ->
                    if (i > 0) RowLine()
                    AlertRow(d, styles[d.id] ?: Alerts.defaults(d), onOpen)
                }
                Spacer(Modifier.height(8.dp))
                DropButton(
                    "Play all as samples",
                    onClick = {
                        samples?.cancel()
                        val on = group.alerts.filter { Alerts.style(it).on }.ifEmpty { group.alerts }
                        samples = scope.launch {
                            on.forEachIndexed { i, d ->
                                if (i > 0) delay(SAMPLE_GAP_MS)
                                tryAlert(d)
                            }
                        }
                    },
                    icon = Icons.Rounded.PlayArrow, kind = ButtonKind.TONAL, small = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Media, live updates & more: a wide tile with a little player and a chip for each alert.
@Composable
private fun MediaTile(styles: Map<String, AlertStyle>, onOpen: (String) -> Unit) {
    val onCount = Alerts.more.count { (styles[it.id] ?: Alerts.defaults(it)).on }
    val track by NowPlaying.track.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Ink.surface)
            .background(Brush.linearGradient(listOf(Ink.accent.copy(alpha = 0.14f), Color.Transparent)))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Media, live updates & more", color = Ink.text, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
            Text("$onCount on", color = Ink.faint, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        // The little player. Tap it for Media & music's page.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black)
                .clickable { onOpen(MEDIA) }
                .padding(start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val art = track?.art
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFFF9E80), Ink.accent))),
                contentAlignment = Alignment.Center
            ) {
                if (art != null) {
                    Image(art, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(40.dp))
                } else {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.Black.copy(alpha = 0.6f))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    track?.title ?: "Nothing playing", color = Ink.onDrop, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    track?.let { t -> listOf(t.artist, t.app).filter { it.isNotBlank() }.joinToString(" · ") }
                        ?: "Play some music and it shows here",
                    color = Ink.onDropFaint, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            SoundBars(playing = track?.playing == true)
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (d in Alerts.more) {
                val on = (styles[d.id] ?: Alerts.defaults(d)).on
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (on) Ink.accent.copy(alpha = 0.16f) else Ink.raised)
                        .clickable { onOpen(d.id) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(d.icons.first(), contentDescription = null, tint = if (on) Ink.accent else Ink.faint, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(d.title, color = if (on) Ink.accent else Ink.faint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        // STEP 21: how far the music pill and player reach past the camera, sideways.
        IntKnobRow(DropSettings.sideReach, 1)
    }
}

// Five little bars that bounce while music plays, and sit still when it doesn't.
@Composable
private fun SoundBars(playing: Boolean) {
    val still = listOf(6f, 11f, 8f, 13f, 6f)
    val phase = if (playing) {
        val t = rememberInfiniteTransition(label = "bars")
        t.animateFloat(0f, 1f, infiniteRepeatable(tween(BARS_MS, easing = LinearEasing)), label = "phase").value
    } else 0f
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 0 until 5) {
            val h = if (playing) 5f + 13f * abs(sin((phase + i * 0.21f) * 2f * PI.toFloat())) else still[i]
            Box(
                Modifier
                    .width(3.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (playing) Ink.accent else Ink.onDropFaint)
            )
        }
    }
}

// Android only tells Drop about Bluetooth devices with the "Nearby devices" permission.
// This card shows while a Bluetooth alert is on and that permission isn't given yet.
private fun hasBluetoothPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

@Composable
private fun BluetoothPermissionCard(styles: Map<String, AlertStyle>) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasBluetoothPermission(context)) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    val wanted = listOf("bt_connected", "bt_disconnected").any { id ->
        styles[id]?.on ?: (Alerts.def(id)?.on == true)
    }
    if (granted || !wanted || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

    InkCard {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Bluetooth alerts need the \"Nearby devices\" permission. Drop only uses it to see " +
                        "when your paired devices connect.",
                color = Ink.warn
            )
            DropButton("Allow Nearby devices", onClick = { ask.launch(Manifest.permission.BLUETOOTH_CONNECT) })
            Text(
                "If nothing happens: Settings > Apps > Drop > Permissions > Nearby devices > Allow.",
                color = Ink.faint, fontSize = 13.sp
            )
        }
    }
}

// The small grey line under an alert's name in the list.
fun alertSubtitle(d: AlertDef, s: AlertStyle): String {
    if (!s.on) return "Off"
    if (d.blurb != null) return d.blurb
    val time = if (s.seconds == 0) "Stays until closed" else "${s.seconds}s"
    val extra = d.extra?.let { " · ${it.short} ${s.extra}${it.unit}" } ?: ""
    return time + extra
}

// One alert: icon, name, timing, switch, and an arrow into its page.
@Composable
private fun AlertRow(d: AlertDef, s: AlertStyle, onOpen: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(d.id) }
            .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(d.icons.first(), if (s.on) Color(s.accent) else Ink.off)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                d.title,
                color = if (s.on) Ink.text else Ink.faint,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(alertSubtitle(d, s), color = Ink.faint, fontSize = 13.sp)
        }
        Switch(
            checked = s.on,
            onCheckedChange = { on -> Alerts.update(d) { it.copy(on = on) } },
            colors = dropSwitchColors()
        )
        Icon(Icons.Rounded.ChevronRight, contentDescription = "Open", tint = Ink.faint)
    }
}

// ---------------------------------------------------------------------------------------
// One alert's page
// ---------------------------------------------------------------------------------------

@Composable
fun AlertDetail(id: String, onBack: () -> Unit) {
    val d = Alerts.def(id)
    val styles by Alerts.styles.collectAsState()

    if (d == null) {
        Page("Not found", centered = false, onBack = onBack, backLabel = "Alerts") {
            Text("That alert doesn't exist any more.", color = Ink.faint)
        }
        return
    }

    val s = styles[d.id] ?: Alerts.defaults(d)
    // Which picture is showing at the top, and which side of the pill you're choosing for.
    var showExpanded by rememberSaveable(id) { mutableStateOf(s.expand == EXPAND_RIGHT_AWAY) }
    var editRight by rememberSaveable(id) { mutableStateOf(false) }
    fun change(f: (AlertStyle) -> AlertStyle) = Alerts.update(d, f)

    Page(d.title, centered = false, onBack = onBack, backLabel = "Alerts") {

        if (d.note != null) {
            Text(d.note, color = Ink.warn, fontSize = 13.sp)
        }

        Segmented(
            options = listOf("Collapsed", "Expanded"),
            selected = if (showExpanded) 1 else 0,
            onSelect = { showExpanded = it == 1 },
            modifier = Modifier.fillMaxWidth()
        )
        AlertPreview(d, s, showExpanded)

        // ---- Master switch ----
        InkCard {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Ink.accent)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Show on the drop", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Master switch for this alert", color = Ink.faint, fontSize = 13.sp)
                }
                Switch(
                    checked = s.on,
                    onCheckedChange = { on -> change { it.copy(on = on) } },
                    colors = dropSwitchColors()
                )
            }
        }

        // ---- Lyrics (Media & music only) ----
        if (d.id == MEDIA) {
            val lyricsOn by DropSettings.lyrics.state.collectAsState()
            InkCard {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Ink.accent)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(DropSettings.lyrics.label, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(DropSettings.lyrics.help, color = Ink.faint, fontSize = 13.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = lyricsOn,
                        onCheckedChange = { on -> DropSettings.set(DropSettings.lyrics, on) },
                        colors = dropSwitchColors()
                    )
                }
            }
        }

        // ---- What sits on the pill, and the icon's shape ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "PILL",
                color = Ink.faint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )
            Segmented(
                options = listOf("Left", "Right"),
                selected = if (editRight) 1 else 0,
                onSelect = { editRight = it == 1 },
                modifier = Modifier.width(180.dp)
            )
        }
        InkCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val current = if (editRight) s.right else s.left
                for (row in slotChoices(d).chunked(4)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (choice in row) {
                            ChoiceTile(
                                selected = choice == current,
                                onClick = {
                                    change { if (editRight) it.copy(right = choice) else it.copy(left = choice) }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                ChoiceLabel(d, choice)
                            }
                        }
                        // Keep the last row's tiles the same size as the rows above.
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Text(choiceHelp(d, current, editRight), color = Ink.faint, fontSize = 13.sp)
            }
            RowLine()
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Icon shape", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                for (row in DropShape.values().toList().chunked(4)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (shape in row) {
                            ChoiceTile(
                                selected = shape.ordinal == s.shape,
                                onClick = { change { it.copy(shape = shape.ordinal) } },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    Modifier
                                        .size(26.dp)
                                        .clip(shape.asShape())
                                        .background(if (shape.ordinal == s.shape) Color(s.accent) else Ink.faint)
                                )
                            }
                        }
                    }
                }
                Text("${shapeOf(s.shape).label}. Used when an icon sits on the pill or the card.", color = Ink.faint, fontSize = 13.sp)
            }
        }

        // ---- How it opens and closes ----
        SectionLabel("BEHAVIOUR")
        InkCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IconHeading(
                    Icons.Rounded.Visibility, "Small pill",
                    if (s.around) "Spreads sideways around the camera" else "Drops down and hangs under the camera"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillToggle("Hangs below", on = !s.around, modifier = Modifier.weight(1f)) {
                        change { it.copy(around = false) }
                        showExpanded = false
                    }
                    PillToggle("Around camera", on = s.around, modifier = Modifier.weight(1f)) {
                        change { it.copy(around = true) }
                        showExpanded = false
                    }
                }
            }
            RowLine()
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IconHeading(Icons.Rounded.OpenInFull, "Expand", "When the small pill opens into the full card")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val names = listOf("Never", "On tap", "Right away")
                    names.forEachIndexed { i, name ->
                        PillToggle(name, on = s.expand == i, modifier = Modifier.weight(1f)) {
                            change { it.copy(expand = i) }
                            showExpanded = i == EXPAND_RIGHT_AWAY
                        }
                    }
                }
            }
            RowLine()
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IconHeading(Icons.Rounded.CloseFullscreen, "Close on", closeOnHelp(s))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillToggle("Tap outside", on = s.closeTapOutside, modifier = Modifier.weight(1f)) {
                        change { it.copy(closeTapOutside = !it.closeTapOutside) }
                    }
                    PillToggle("Swipe up", on = s.closeSwipeUp, modifier = Modifier.weight(1f)) {
                        change { it.copy(closeSwipeUp = !it.closeSwipeUp) }
                    }
                }
            }
            RowLine()
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = Ink.accent)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "Close after", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(if (s.seconds == 0) "Never" else "${s.seconds} s", color = Ink.accent)
                }
                // The slider goes 1 to 15 seconds, and one more step for "Never" (saved as 0).
                Slider(
                    value = (if (s.seconds == 0) CLOSE_AFTER_MAX + 1 else s.seconds).toFloat(),
                    onValueChange = { v ->
                        val n = v.roundToInt()
                        change { it.copy(seconds = if (n > CLOSE_AFTER_MAX) 0 else n) }
                    },
                    valueRange = 1f..(CLOSE_AFTER_MAX + 1).toFloat(),
                    steps = CLOSE_AFTER_MAX - 1,
                    colors = dropSliderColors()
                )
                if (s.seconds == 0 && !s.closeTapOutside && !s.closeSwipeUp) {
                    Text(
                        "With Never and no way to close it, tapping the drop is the only way to put it away.",
                        color = Ink.warn, fontSize = 13.sp
                    )
                }
            }
            val extra = d.extra
            if (extra != null) {
                RowLine()
                Column(Modifier.padding(16.dp)) {
                    Row {
                        Text(
                            extra.label, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${s.extra}${extra.unit}", color = Ink.accent)
                    }
                    Slider(
                        value = s.extra.toFloat(),
                        onValueChange = { v -> change { it.copy(extra = v.roundToInt()) } },
                        valueRange = extra.min.toFloat()..extra.max.toFloat(),
                        colors = dropSliderColors()
                    )
                }
            }
            RowLine()
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color(s.accent))
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "Accent color", color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(hex(s.accent), color = Ink.faint)
                }
                for (row in ACCENTS.chunked(5)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in row) {
                            val picked = c == s.accent
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(c))
                                    .border(if (picked) 3.dp else 0.dp, if (picked) Ink.text else Color.Transparent, CircleShape)
                                    .clickable { change { it.copy(accent = c) } }
                            )
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            DropButton(
                "Try it on the drop", onClick = { tryAlert(d) },
                icon = Icons.Rounded.PlayArrow, modifier = Modifier.weight(1f)
            )
            DropButton("Reset", onClick = { Alerts.reset(d) }, kind = ButtonKind.TONAL)
        }
        Text(
            "\"Try it\" shows this alert on the real drop with a sample value, using everything you " +
                    "set above. Try tapping the pill, swiping up, or tapping somewhere else.",
            color = Ink.faint, fontSize = 13.sp
        )
    }
}

// Sends a sample of this alert to the real drop, looking the way the real one will.
private fun tryAlert(d: AlertDef) {
    val playing = NowPlaying.track.value
    val note = if (d.id == NOTIFICATIONS) {
        Note("try-${d.id}", "Discord", "#lol-classic", "New message from Ezra")
    } else if (d.id == MEDIA && playing != null) {
        // The song that's playing (or paused) right now. Its buttons work.
        val line = listOf(playing.artist, playing.app).filter { it.isNotBlank() }.joinToString(" · ")
        Note(MEDIA_KEY, playing.app, playing.title, line, alertId = MEDIA, value = playing.app)
    } else {
        Note("try-${d.id}", "Drop", d.title, d.line, alertId = d.id, value = d.value)
    }
    DropFeed.events.tryEmit(DropEvent.Posted(note))
}

private fun hex(color: Long): String =
    "#" + (color and 0xFFFFFFL).toString(16).uppercase().padStart(6, '0')

private fun closeOnHelp(s: AlertStyle): String = when {
    s.closeTapOutside && s.closeSwipeUp -> "A tap outside the card or a swipe up on it closes it"
    s.closeTapOutside -> "A tap outside the card closes it"
    s.closeSwipeUp -> "A swipe up on the card closes it"
    else -> "Only the timer (or a tap on the drop) closes it"
}

// The text under the choice tiles: what the chosen one does.
private fun choiceHelp(d: AlertDef, choice: String, right: Boolean): String {
    val side = if (right) "Right side" else "Left side"
    return when {
        choice == "art" -> "$side: the song's cover art, in the shape you pick below."
        choice == "bars" -> "$side: little sound bars that bounce while music plays."
        choice.startsWith("icon") -> "$side: an icon, in the shape you pick below."
        choice == "value" -> "$side: the live number or name, like \"${d.value}\"."
        choice == "word" -> "$side: a short word, \"${d.word}\"."
        else -> "$side: empty."
    }
}

@Composable
private fun IconHeading(icon: ImageVector, title: String, help: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Ink.accent)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, color = Ink.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(help, color = Ink.faint, fontSize = 13.sp)
        }
    }
}

// A rounded button that is Drop blue when on.
@Composable
private fun PillToggle(label: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (on) Ink.accent else Ink.raised)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (on) Ink.onAccent else Ink.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

// A tile you can pick, outlined in Drop blue when chosen.
@Composable
private fun ChoiceTile(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(if (selected) Ink.accent.copy(alpha = 0.16f) else Ink.raised)
            .border(if (selected) 2.dp else 0.dp, if (selected) Ink.accent else Color.Transparent, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// What a choice tile shows: the icon itself, or a word.
@Composable
private fun ChoiceLabel(d: AlertDef, choice: String) {
    val index = choice.removePrefix("icon").toIntOrNull()
    when {
        choice.startsWith("icon") && index != null ->
            Icon(d.icons.getOrElse(index) { d.icons.first() }, contentDescription = null, tint = Ink.text)
        choice == "art" -> Text("Cover", color = Ink.text, fontSize = 13.sp)
        choice == "bars" -> Text("Bars", color = Ink.text, fontSize = 13.sp)
        choice == "value" -> Text("Value", color = Ink.text, fontSize = 13.sp)
        choice == "word" -> Text("Word", color = Ink.text, fontSize = 13.sp)
        else -> Text("None", color = Ink.faint, fontSize = 13.sp)
    }
}

@Composable
fun dropSliderColors() = SliderDefaults.colors(
    thumbColor = Ink.accent,
    activeTrackColor = Ink.accent,
    inactiveTrackColor = Ink.raised,
    activeTickColor = Ink.onAccent.copy(alpha = 0.4f),
    inactiveTickColor = Ink.faint.copy(alpha = 0.3f)
)

// ---------------------------------------------------------------------------------------
// The picture of the drop at the top of an alert's page
// ---------------------------------------------------------------------------------------

@Composable
fun AlertPreview(d: AlertDef, s: AlertStyle, expanded: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(28.dp))
            .wallpaper(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (s.around && !expanded) {
            // Around the camera: one pill with the camera in its middle.
            AroundPill(d, s, Modifier.padding(top = 10.dp))
        } else Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 14.dp)
        ) {
            // The camera, then the thread the drop hangs from.
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.5.dp, Ink.accent.copy(alpha = 0.5f), CircleShape)
            )
            Box(
                Modifier
                    .width(3.dp)
                    .height(8.dp)
                    .background(Color.Black)
            )
            Crossfade(targetState = expanded, label = "preview") { open ->
                if (open) ExpandedCard(d, s) else CollapsedPill(d, s)
            }
        }
        if (!s.on) {
            Text(
                "Switched off",
                color = Ink.onDropFaint, fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }
    }
}

// The small form: a black pill with something on each side, just as wide as they need.
@Composable
private fun CollapsedPill(d: AlertDef, s: AlertStyle) {
    Row(
        modifier = Modifier
            .widthIn(min = 72.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Black)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
    ) {
        if (s.left != "none") Slot(d, s, s.left, big = false)
        if (s.right != "none") Slot(d, s, s.right, big = false)
    }
}

// The sideways form: a pill wrapped around the camera, left choice on one side, right on the other.
@Composable
private fun AroundPill(d: AlertDef, s: AlertStyle, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Both sides get the same width, so the camera stays in the middle.
        Box(Modifier.widthIn(min = 56.dp), contentAlignment = Alignment.CenterStart) {
            Slot(d, s, s.left, big = false)
        }
        Box(
            Modifier
                .padding(horizontal = 12.dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A1A1A))
                .border(1.5.dp, Ink.accent.copy(alpha = 0.5f), CircleShape)
        )
        Box(Modifier.widthIn(min = 56.dp), contentAlignment = Alignment.CenterEnd) {
            Slot(d, s, s.right, big = false)
        }
    }
}

// The open form: the card with the icon, the name and a line of text.
@Composable
private fun ExpandedCard(d: AlertDef, s: AlertStyle) {
    // On the card the icon always sits on the left, even if the pill's left side is a word.
    val leftIcon = if (s.left.startsWith("icon") || s.left == "art") s.left else "icon0"
    val isMedia = d.id == MEDIA
    val now by NowPlaying.track.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Slot(d, s, if (isMedia) "art" else leftIcon, big = true)
            Column(Modifier.weight(1f)) {
                val title = if (isMedia) now?.title ?: "Song title" else d.title
                val line = if (isMedia && now != null) {
                    listOf(now?.artist.orEmpty(), now?.app.orEmpty()).filter { it.isNotBlank() }.joinToString(" · ")
                } else d.line
                Text(title, color = Ink.onDrop, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(line, color = Ink.onDropFaint, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!isMedia && !s.right.startsWith("icon")) Slot(d, s, s.right, big = true)
            if (isMedia) Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = Ink.onDrop)
        }
        if (isMedia) {
            // The player's progress bar, times and buttons (just a picture here; they work on the drop).
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.18f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.4f)
                        .height(3.dp)
                        .background(Color(s.accent))
                )
            }
            Row(Modifier.fillMaxWidth()) {
                Text("1:24", color = Ink.onDropFaint, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("-2:05", color = Ink.onDropFaint, fontSize = 11.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = Ink.onDropFaint)
                Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = Ink.onDrop)
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(s.accent)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black)
                }
                Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Ink.onDrop)
                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = Ink.onDropFaint)
            }
            Text(
                "Pull down on the drop for lyrics",
                color = Ink.onDropFaint, fontSize = 12.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

// One side of the pill: an icon in its shape, the value, a word, or nothing.
@Composable
private fun Slot(d: AlertDef, s: AlertStyle, choice: String, big: Boolean) {
    val accent = Color(s.accent)
    val index = choice.removePrefix("icon").toIntOrNull()
    val playingTrack = NowPlaying.track.collectAsState().value
    val art = playingTrack?.art
    when {
        choice == "bars" -> SoundBars(playing = playingTrack?.playing == true)
        choice == "art" -> {
            // The cover of what's playing now, or a record icon if nothing is.
            val boxSize = if (big) 44.dp else 26.dp
            if (art != null) {
                Image(
                    bitmap = art,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(boxSize)
                        .clip(shapeOf(s.shape).asShape())
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(boxSize)
                        .clip(shapeOf(s.shape).asShape())
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Album, contentDescription = null, tint = accent, modifier = Modifier.size(boxSize * 0.58f))
                }
            }
        }
        choice.startsWith("icon") && index != null -> {
            val boxSize = if (big) 44.dp else 26.dp
            Box(
                modifier = Modifier
                    .size(boxSize)
                    .clip(shapeOf(s.shape).asShape())
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    d.icons.getOrElse(index) { d.icons.first() },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(boxSize * 0.58f)
                )
            }
        }
        choice == "value" -> Text(d.value, color = accent, fontSize = if (big) 17.sp else 13.sp, fontWeight = FontWeight.Bold)
        choice == "word" -> Text(d.word, color = Ink.onDrop, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        else -> Spacer(Modifier.size(if (big) 0.dp else 26.dp))
    }
}

// ---------------------------------------------------------------------------------------
// The floating bar at the bottom
// ---------------------------------------------------------------------------------------

class NavTab(val id: String, val label: String, val icon: ImageVector)

// The four tabs. MainActivity passes in the page names it uses for them.
fun dropTabs(home: String, look: String, gestures: String, apps: String, settings: String): List<NavTab> = listOf(
    NavTab(home, "Home", Icons.Rounded.Home),
    NavTab(look, "Theme", Icons.Rounded.Palette),
    NavTab(gestures, "Gestures", Icons.Rounded.TouchApp),
    NavTab(apps, "Apps", Icons.Rounded.GridView),
    NavTab(settings, "Settings", Icons.Rounded.Settings)
)

@Composable
fun DropNavBar(tabs: List<NavTab>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Ink.navBg)
            .border(1.dp, Ink.line, RoundedCornerShape(50))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (tab in tabs) {
            val on = tab.id == selected
            // The chosen tab swells into a blue drop with its name, like the drop opening.
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (on) Ink.accent else Color.Transparent)
                    .clickable { onSelect(tab.id) }
                    .animateContentSize()
                    .padding(horizontal = if (on) 18.dp else 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    tab.icon,
                    contentDescription = tab.label,
                    tint = if (on) Ink.onAccent else Ink.faint,
                    modifier = Modifier.size(22.dp)
                )
                if (on) {
                    Spacer(Modifier.width(8.dp))
                    Text(tab.label, color = Ink.onAccent, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }
    }
}
