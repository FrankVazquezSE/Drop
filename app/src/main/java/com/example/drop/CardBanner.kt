package com.example.drop

import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.OpenableColumns
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

// ---------------------------------------------------------------------------------------
// Tuning knobs
// ---------------------------------------------------------------------------------------
const val BANNER_PLAY_MS = 2600L      // how long a built-in animation plays
const val BANNER_CUSTOM_MS = 3500L    // how long your own GIF/WebP plays (it loops if it's shorter)
const val BANNER_SETTLE_MS = 600L     // how long it takes to fade back to the plain black card
const val BANNER_STRENGTH = 1f        // how bright the built-in ones are (0.5 = half, 1.5 = brighter)
const val BANNER_MAX_MB = 15          // biggest GIF/WebP you can pick
const val RIPPLE_SPEED = 260f         // Ripple: how fast the rings spread (dp per second)
const val RAIN_DROPS = 22             // Rain: how many drops fall
const val BUBBLE_COUNT = 16           // Bubbles: how many bubbles rise

// The choices (saved as a number in DropSettings.cardBanner).
const val BANNER_OFF = 0
const val BANNER_RIPPLE = 1
const val BANNER_RAIN = 2
const val BANNER_SHIMMER = 3
const val BANNER_TIDE = 4
const val BANNER_BUBBLES = 5
const val BANNER_CUSTOM = 6
val BANNER_NAMES = listOf("Off", "Ripple", "Rain", "Shimmer", "Tide", "Bubbles", "Your own")
val BANNER_HELP = listOf(
    "The plain black card, like before.",
    "Rings spread out from the camera, like a drop landing in water.",
    "A short shower of drops splashes across the card.",
    "One soft shine sweeps across, with a sparkle.",
    "Water rises up the card, sloshes, and drains away.",
    "Bubbles float up through the card and pop.",
    "Your own GIF or animated WebP plays, then fades to black."
)

// How long the whole thing lasts (playing + fading), in ms.
fun bannerLength(style: Int): Long =
    (if (style == BANNER_CUSTOM) BANNER_CUSTOM_MS else BANNER_PLAY_MS) + BANNER_SETTLE_MS

// How strong it is ms after it started: fades in quickly, plays, fades out.
private fun bannerFade(style: Int, ms: Long): Float {
    val play = if (style == BANNER_CUSTOM) BANNER_CUSTOM_MS else BANNER_PLAY_MS
    val fadeIn = (ms / 250f).coerceIn(0f, 1f)
    val fadeOut = 1f - ((ms - play) / BANNER_SETTLE_MS.toFloat()).coerceIn(0f, 1f)
    return fadeIn * fadeOut
}

// The same "random" number every frame for drop/bubble number i.
private fun rnd(i: Int, s: Int): Float {
    val v = sin(i * 127.1 + s * 311.7) * 43758.5453
    return (v - floor(v)).toFloat()
}
private fun clamp01(v: Float) = v.coerceIn(0f, 1f)
private fun easeOut(x: Float) = 1f - (1f - x).pow(3)
private fun easeInOut(x: Float) = if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
private fun mixF(a: Float, b: Float, t: Float) = a + (b - a) * t

// ---------------------------------------------------------------------------------------
// Drawing. The caller clips to the card's shape first. left/top/w/h = the card (pixels),
// origin = where the drop came from (the camera), u = pixels per dp, darken 0..1 (your own
// only), custom = your picture (or null), alpha = extra fade (the card opening/closing).
// ---------------------------------------------------------------------------------------
fun DrawScope.drawCardBanner(
    style: Int,
    ms: Long,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    origin: Offset,
    accent: Color,
    u: Float,
    darken: Float,
    custom: Drawable?,
    alpha: Float = 1f
) {
    if (style == BANNER_OFF || ms < 0L) return
    val e = bannerFade(style, ms) * alpha
    if (e <= 0f) return
    val k = ms / 1000f                             // seconds since it started
    val a = (e * BANNER_STRENGTH).coerceIn(0f, 1f)
    val deep = lerp(accent, Color.Black, 0.45f)
    when (style) {
        BANNER_RIPPLE -> {
            for (i in 0 until 4) {
                val r = (k - 0.05f - i * 0.3f) * RIPPLE_SPEED * u
                if (r <= 0f) continue
                val op = 0.65f * (1f - clamp01(r / (430f * u))) * a
                drawCircle(accent.copy(alpha = op), r, origin, style = Stroke((2.4f - i * 0.35f) * u))
                drawCircle(deep.copy(alpha = op * 0.6f), r * 0.93f, origin, style = Stroke(1f * u))
            }
            val glow = 0.18f * (1f - clamp01(k / 1.2f)) * a
            if (glow > 0f) drawCircle(accent.copy(alpha = glow), (24f + 10f * sin(k * 6f)) * u, origin)
        }
        BANNER_RAIN -> {
            for (i in 0 until RAIN_DROPS) {
                val start = rnd(i, 1) * 1.7f
                val d = k - start
                if (d < 0f) continue
                val x = left + 14f * u + rnd(i, 2) * (w - 28f * u)
                val hit = top + h * (0.25f + 0.65f * rnd(i, 3))
                val fall = 0.22f
                if (d < fall) {
                    val y = mixF(top - 10f * u, hit, d / fall)
                    drawRoundRectSimple(accent.copy(alpha = 0.75f * a), x - 1f * u, y - 14f * u, 2f * u, 14f * u)
                } else if (d < fall + 0.55f) {
                    val q = (d - fall) / 0.55f
                    val rx = (3f + 16f * easeOut(q)) * u
                    val ry = (1.5f + 5f * easeOut(q)) * u
                    drawOval(
                        accent.copy(alpha = 0.8f * (1f - q) * a), Offset(x - rx, hit - ry), Size(2f * rx, 2f * ry),
                        style = Stroke(1.4f * u)
                    )
                    val lift = sin(q * 3.1f)
                    drawCircle(accent.copy(alpha = (1f - q) * a), 1.3f * u, Offset(x - 6f * q * u, hit - 10f * lift * u))
                    drawCircle(accent.copy(alpha = (1f - q) * a), 1.1f * u, Offset(x + 6f * q * u, hit - 8f * lift * u))
                }
            }
        }
        BANNER_SHIMMER -> {
            fun pass(t0: Float, t1: Float, strength: Float) {
                val p = easeInOut(clamp01((k - t0) / (t1 - t0)))
                if (p <= 0f || p >= 1f) return
                val bx = mixF(left - 140f * u, left + w + 60f * u, p)
                val band = Path().apply {
                    moveTo(bx, top + h); lineTo(bx + 70f * u, top); lineTo(bx + 150f * u, top); lineTo(bx + 80f * u, top + h); close()
                }
                drawPath(
                    band,
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        0.5f to accent.copy(alpha = 0.45f * strength * a),
                        0.55f to Color.White.copy(alpha = 0.5f * strength * a),
                        1f to Color.Transparent,
                        startX = bx, endX = bx + 150f * u
                    )
                )
            }
            pass(0.1f, 1.3f, 1f)
            pass(1.25f, 2.3f, 0.5f)
            for (i in 0 until 7) {
                val st = 0.35f + rnd(i, 7) * 1.6f
                val q = clamp01((k - st) / 0.5f)
                if (q <= 0f || q >= 1f) continue
                val sx = left + 20f * u + rnd(i, 5) * (w - 40f * u)
                val sy = top + 14f * u + rnd(i, 6) * (h - 28f * u)
                val s = 5f * u * sin(q * PI.toFloat())
                val star = Path().apply {
                    moveTo(sx, sy - s); lineTo(sx + s * 0.25f, sy - s * 0.25f); lineTo(sx + s, sy)
                    lineTo(sx + s * 0.25f, sy + s * 0.25f); lineTo(sx, sy + s); lineTo(sx - s * 0.25f, sy + s * 0.25f)
                    lineTo(sx - s, sy); lineTo(sx - s * 0.25f, sy - s * 0.25f); close()
                }
                drawPath(star, Color.White.copy(alpha = 0.9f * sin(q * PI.toFloat()) * a))
            }
        }
        BANNER_TIDE -> {
            val level = sin(PI.toFloat() * clamp01(k / (BANNER_PLAY_MS / 1000f + 0.2f))) * 0.62f * h
            val surface = top + h - level
            fun waveY(x: Float) = surface + 4f * u * sin(x / (22f * u) + k * 5f) + 2.5f * u * sin(x / (9f * u) - k * 7f)
            val water = Path()
            val line = Path()
            water.moveTo(left - 2f, top + h + 2f)
            var x = left - 2f
            line.moveTo(x, waveY(x))
            water.lineTo(x, waveY(x))
            while (x <= left + w + 4f * u) {
                x += 4f * u
                water.lineTo(x, waveY(x))
                line.lineTo(x, waveY(x))
            }
            water.lineTo(x, top + h + 2f)
            water.close()
            drawPath(water, Brush.verticalGradient(listOf(accent.copy(alpha = 0.38f * a), deep.copy(alpha = 0.38f * a)), surface, top + h))
            drawPath(line, accent.copy(alpha = 0.9f * a), style = Stroke(2f * u))
            if (level > 10f * u) {
                for (i in 0 until 6) {
                    val bx = left + 30f * u + rnd(i, 9) * (w - 60f * u)
                    val speed = (30f + rnd(i, 4) * 30f) * u
                    val by = top + h - ((k * speed + rnd(i, 8) * 60f * u) % level)
                    drawCircle(Color.White.copy(alpha = 0.55f * a), (1.6f + rnd(i, 3) * 1.4f) * u, Offset(bx, by))
                }
            }
        }
        BANNER_BUBBLES -> {
            for (i in 0 until BUBBLE_COUNT) {
                val d = k - rnd(i, 11) * 1.6f
                if (d < 0f) continue
                val life = 0.9f + rnd(i, 12) * 0.6f
                val q = d / life
                if (q > 1.15f) continue
                val r = (2.5f + rnd(i, 13) * 5.5f) * u
                val bx = left + 16f * u + rnd(i, 14) * (w - 32f * u) + 5f * u * sin(d * 7f + i)
                val by = mixF(top + h + 8f * u, top + 8f * u, q)
                if (q < 1f) {
                    drawCircle(accent.copy(alpha = 0.12f * a), r, Offset(bx, by))
                    drawCircle(accent.copy(alpha = 0.8f * a), r, Offset(bx, by), style = Stroke(1.3f * u))
                    drawCircle(Color.White.copy(alpha = 0.8f * a), r * 0.28f, Offset(bx - r * 0.35f, by - r * 0.35f))
                } else {
                    val pq = (q - 1f) / 0.15f
                    for (j in 0 until 5) {
                        val ang = j * 1.256f
                        drawCircle(
                            accent.copy(alpha = (1f - pq) * a), 0.9f * u,
                            Offset(bx + kotlin.math.cos(ang) * r * (1f + pq), by + sin(ang) * r * (1f + pq))
                        )
                    }
                }
            }
        }
        BANNER_CUSTOM -> {
            val pic = custom ?: return
            val iw = pic.intrinsicWidth.coerceAtLeast(1)
            val ih = pic.intrinsicHeight.coerceAtLeast(1)
            // Fill the card, cutting off the edges that don't fit (like "center crop").
            val scale = max(w / iw, h / ih)
            val dw = iw * scale
            val dh = ih * scale
            val dl = left + (w - dw) / 2f
            val dt = top + (h - dh) / 2f
            pic.setBounds(dl.toInt(), dt.toInt(), (dl + dw).toInt(), (dt + dh).toInt())
            pic.alpha = (255 * e).toInt().coerceIn(0, 255)
            drawIntoCanvas { pic.draw(it.nativeCanvas) }
            // Darker on the left, where the words are.
            val dk = darken.coerceIn(0f, 1f)
            drawRect(
                Brush.horizontalGradient(
                    0f to Color.Black.copy(alpha = clamp01(dk + 0.25f) * e),
                    0.65f to Color.Black.copy(alpha = dk * e),
                    1f to Color.Black.copy(alpha = dk * 0.35f * e),
                    startX = left, endX = left + w
                ),
                topLeft = Offset(left, top), size = Size(w, h)
            )
        }
    }
}

private fun DrawScope.drawRoundRectSimple(color: Color, x: Float, y: Float, w: Float, h: Float) {
    drawRoundRect(color, Offset(x, y), Size(w, h), androidx.compose.ui.geometry.CornerRadius(w / 2f))
}

// Starts your own picture from its first frame, looping, so it plays fresh on every card.
fun restartBanner(pic: Drawable?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && pic is AnimatedImageDrawable) {
        pic.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
        pic.stop()
        pic.start()
    }
}

// Stops it once the card is plain black again (saves battery).
fun stopBanner(pic: Drawable?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && pic is AnimatedImageDrawable) pic.stop()
}

// ---------------------------------------------------------------------------------------
// Your own picture: kept in Drop's private storage as "card_banner".
// ---------------------------------------------------------------------------------------
object CardBannerFile {
    // Goes up by one each time you pick or remove a picture, so everything reloads it.
    val version = MutableStateFlow(0)

    private fun file(context: Context) = File(context.applicationContext.filesDir, "card_banner")
    private fun nameFile(context: Context) = File(context.applicationContext.filesDir, "card_banner_name")

    fun has(context: Context): Boolean = file(context).exists()

    // "sunset.gif · 1.8 MB", or null if there's no picture.
    fun info(context: Context): String? {
        val f = file(context)
        if (!f.exists()) return null
        val name = runCatching { nameFile(context).readText() }.getOrNull() ?: "Your banner"
        val mb = f.length() / (1024f * 1024f)
        return "$name · ${"%.1f".format(mb)} MB"
    }

    // Loads it for drawing. null if there's none, or it can't be read.
    fun load(context: Context): Drawable? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null   // needs Android 9 or newer
        val f = file(context)
        if (!f.exists()) return null
        return try {
            ImageDecoder.decodeDrawable(ImageDecoder.createSource(f))
        } catch (e: Exception) {
            null
        }
    }

    // Copies the picture you picked. Returns a problem to show, or null if it worked.
    suspend fun save(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return@withContext "Your own banners need Android 9 or newer."
        val resolver = context.contentResolver
        var name = "Your banner"
        var size = -1L
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    c.getString(0)?.let { name = it }
                    if (!c.isNull(1)) size = c.getLong(1)
                }
            }
        }
        if (size > BANNER_MAX_MB * 1024L * 1024L) return@withContext "That one is too big (over $BANNER_MAX_MB MB). Try a smaller GIF or WebP."
        val temp = File(context.applicationContext.filesDir, "card_banner_new")
        try {
            resolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { out -> input.copyTo(out) }
            } ?: return@withContext "Couldn't open that file."
            if (temp.length() > BANNER_MAX_MB * 1024L * 1024L) {
                temp.delete()
                return@withContext "That one is too big (over $BANNER_MAX_MB MB). Try a smaller GIF or WebP."
            }
            // Make sure it really is a picture before keeping it.
            try {
                ImageDecoder.decodeDrawable(ImageDecoder.createSource(temp))
            } catch (e: Exception) {
                temp.delete()
                return@withContext "Couldn't read that picture. Try a GIF or WebP."
            }
            val f = file(context)
            f.delete()
            temp.renameTo(f)
            nameFile(context).writeText(name)
        } catch (e: Exception) {
            temp.delete()
            return@withContext "Couldn't copy that file."
        }
        version.value += 1
        null
    }

    fun remove(context: Context) {
        file(context).delete()
        nameFile(context).delete()
        version.value += 1
    }
}

// ---------------------------------------------------------------------------------------
// The banner on the app's Card preview. Plays once whenever replay changes (and when you
// pick a different one), then settles to black like the real card.
// ---------------------------------------------------------------------------------------
@Composable
fun CardBannerLayer(replay: Int, accent: Color, origin: Offset? = null, modifier: Modifier = Modifier) {
    val choice by DropSettings.cardBanner.state.collectAsState()
    val darken by DropSettings.bannerDarken.state.collectAsState()
    val version by CardBannerFile.version.collectAsState()
    val context = LocalContext.current
    val u = LocalDensity.current.density
    val pic = remember(choice, version) { if (choice == BANNER_CUSTOM) CardBannerFile.load(context) else null }
    var ms by remember { mutableLongStateOf(-1L) }
    LaunchedEffect(choice, version, replay) {
        ms = -1L
        if (choice == BANNER_OFF) return@LaunchedEffect
        restartBanner(pic)
        val start = SystemClock.elapsedRealtime()
        val length = bannerLength(choice)
        while (ms < length) {
            withFrameMillis { ms = SystemClock.elapsedRealtime() - start }
        }
        stopBanner(pic)
    }
    Canvas(modifier.fillMaxSize()) {
        if (ms >= 0L) {
            drawCardBanner(
                choice, ms, 0f, 0f, size.width, size.height,
                origin ?: Offset(size.width / 2f, -13f * u), accent, u, darken / 100f, pic
            )
        }
    }
}
