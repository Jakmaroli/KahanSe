package com.jakmaroli.kahanse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.StampStyle
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Card
import com.jakmaroli.kahanse.ui.theme.Mute
import com.jakmaroli.kahanse.ui.theme.Orange
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexMono

enum class StampSize(val width: Dp, val height: Dp, val name_: Int, val label: Int) {
    S(124.dp, 72.dp, 15, 9),
    M(160.dp, 90.dp, 19, 10),
    L(240.dp, 128.dp, 27, 12)
}

fun StampStyle.color(): Color = when (this) {
    StampStyle.Gave -> Blue
    StampStyle.NeverGiven -> Orange
    StampStyle.Unknown -> Mute
}

fun StampStyle.dash(outer: Boolean): PathEffect? = when (this) {
    StampStyle.Gave -> null
    StampStyle.NeverGiven -> PathEffect.dashPathEffect(if (outer) floatArrayOf(14f, 9f) else floatArrayOf(8f, 6f))
    StampStyle.Unknown -> PathEffect.dashPathEffect(floatArrayOf(3f, 7f))
}

/**
 * One company that has your number: a double-bordered rubber stamp.
 * Solid = you gave it, dashed = never given, dotted = unknown sender (SPEC-ui §2).
 */
@Composable
fun Stamp(
    company: String,
    label: String,
    date: String,
    style: StampStyle,
    modifier: Modifier = Modifier,
    size: StampSize = StampSize.M,
    tilt: Float = 0f,
    filled: Boolean = false
) {
    val color = style.color()
    // A stamp is a fixed-size mark, so its text is locked to dp: the user's font-size setting
    // must not scale it past the border (that clipped "SINCE 20 NOV" down to "SINCE 20").
    val density = LocalDensity.current
    val labelSize = with(density) { size.label.dp.toSp() }
    val nameSize = with(density) { size.name_.dp.toSp() }
    Box(
        modifier
            .size(size.width, size.height)
            .rotate(tilt)
            .drawBehind {
                val outerW = (if (size == StampSize.L) 3.dp else 2.dp).toPx()
                val r = 10.dp.toPx()
                if (filled) drawRoundRect(Card, cornerRadius = CornerRadius(r))
                drawRoundRect(
                    color = color,
                    topLeft = Offset(outerW / 2, outerW / 2),
                    size = Size(this.size.width - outerW, this.size.height - outerW),
                    cornerRadius = CornerRadius(r),
                    style = Stroke(outerW, pathEffect = style.dash(outer = true))
                )
                val inset = 5.dp.toPx()
                drawRoundRect(
                    color = color,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - 2 * inset, this.size.height - 2 * inset),
                    cornerRadius = CornerRadius(r - 3.dp.toPx()),
                    style = Stroke(1.dp.toPx(), pathEffect = style.dash(outer = false))
                )
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(label.uppercase(), style = monoStyle(labelSize, color), maxLines = 1, softWrap = false)
            Text(
                company.uppercase(),
                style = TextStyle(
                    fontFamily = PlexCond, fontWeight = FontWeight.Bold,
                    fontSize = nameSize, lineHeight = nameSize * 1.12f,
                    color = color, textAlign = TextAlign.Center
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(date.uppercase(), style = monoStyle(labelSize, color), maxLines = 1, softWrap = false)
        }
    }
}

private fun monoStyle(size: TextUnit, color: Color) = TextStyle(
    fontFamily = PlexMono, fontWeight = FontWeight.SemiBold,
    fontSize = size, letterSpacing = 0.8.sp, color = color
)
