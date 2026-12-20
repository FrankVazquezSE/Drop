package com.example.drop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LOGO_ICON_SIZE = 60.dp
val LOGO_WORD_HEIGHT = 52.dp
val LOGO_GAP = 14.dp
const val ICON_DROP_SCALE = 0.86f

val ICON_GLOW = Color(0xFF3A3160)   // the soft light at the top of the icon
val ICON_DARK = Color(0xFF0B0D12)   // the rest of the icon's background
val ICON_DROP = Color(0xFFC3B1FF)   // lilac
val ICON_RING = Color(0xFF7F6BD6)   // the ring around the camera hole

// The drop, with the camera hole cut out of it, on a 108 x 108 grid (the same numbers as
// the app icon files in res/drawable).
private const val DROP_BODY =
    "M54,20 C63,36 82,48 82,66 A28,28 0 1,1 26,66 C26,48 45,36 54,20 Z " +
            "M46.5,52 A7.5,7.5 0 1,0 61.5,52 A7.5,7.5 0 1,0 46.5,52 Z"
// The little shine on the bottom left of the drop.
private const val DROP_SHINE = "M40,74 A16,16 0 0,0 54,84"

// The letters d, r and p (Inter Display ExtraBold, turned into shapes). The "o" is drawn as a
// ring instead. These numbers are on a big grid; DropWordmark shrinks them to fit.
private const val LETTERS = "M509 2007C648 2007 758 1944 813 1821H814V1984H1155V494H810V1070H809C742 958 643 905 506 905C238 905 52 1131 52 1454C52 1788 232 2007 509 2007ZM605 1732C479 1732 401 1628 401 1454C401 1282 479 1179 605 1179C735 1179 824 1287 824 1454C824 1623 735 1732 605 1732ZM1286 1984H1630V1443C1630 1293 1715 1207 1838 1207C1888 1207 1949 1209 1974 1210V926C1946 925 1917 924 1880 924C1739 924 1660 980 1622 1114H1619V928H1286ZM3184 2402H3528V1827H3532C3587 1944 3691 2007 3830 2007C4107 2007 4286 1788 4286 1454C4286 1131 4100 905 3833 905C3696 905 3592 959 3529 1066H3524V928H3184ZM3733 1732C3603 1732 3514 1623 3514 1454C3514 1287 3603 1179 3733 1179C3860 1179 3938 1282 3938 1454C3938 1628 3860 1732 3733 1732Z"
private const val WORD_X = 40f
private const val WORD_Y = 494f
private const val WORD_W = 4260f
private const val WORD_H = 1908f
private val RING_CENTER = Offset(2541.5f, 1456f)
private const val RING_RADIUS = 407f
private const val RING_THICKNESS = 290f

@Composable
fun DropIcon(iconSize: Dp, modifier: Modifier = Modifier) {
    val drop = remember {
        PathParser().parsePathString(DROP_BODY).toPath().apply { fillType = PathFillType.EvenOdd }
    }
    val shine = remember { PathParser().parsePathString(DROP_SHINE).toPath() }
    Canvas(
        modifier
            .size(iconSize)
            .clip(RoundedCornerShape(iconSize * 0.3f))
    ) {
        val w = this.size.width
        drawRect(ICON_DARK)
        drawRect(
            Brush.radialGradient(
                listOf(ICON_GLOW, ICON_DARK),
                center = Offset(w / 2f, 0f),
                radius = w * 0.8f
            )
        )
        val s = w / 108f
        withTransform({
            scale(s, s, pivot = Offset.Zero)
            scale(ICON_DROP_SCALE, ICON_DROP_SCALE, pivot = Offset(54f, 57f))
        }) {
            drawPath(drop, ICON_DROP)
            drawCircle(ICON_RING, radius = 7.5f, center = Offset(54f, 52f), style = Stroke(width = 2f))
            drawPath(shine, Color.White.copy(alpha = 0.55f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun DropWordmark(height: Dp, modifier: Modifier = Modifier, letterColor: Color = Ink.text, ringColor: Color = Ink.accent) {
    val letters = remember { PathParser().parsePathString(LETTERS).toPath() }
    Canvas(modifier.size(width = height * (WORD_W / WORD_H), height = height)) {
        val s = this.size.height / WORD_H
        withTransform({
            scale(s, s, pivot = Offset.Zero)
            translate(-WORD_X, -WORD_Y)
        }) {
            drawPath(letters, letterColor)
            drawCircle(ringColor, radius = RING_RADIUS, center = RING_CENTER, style = Stroke(width = RING_THICKNESS))
        }
    }
}

// The icon and the word side by side, centred, with the line underneath.
@Composable
fun DropHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DropIcon(LOGO_ICON_SIZE)
            Spacer(Modifier.width(LOGO_GAP))
            // Nudged down a little, so the letters (not the tail of the "p") line up with the icon.
            DropWordmark(LOGO_WORD_HEIGHT, Modifier.offset(y = LOGO_WORD_HEIGHT * 0.11f))
        }
        Text(
            "Notifications that fall from the camera.",
            color = Ink.faint,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )
    }
}
