package com.jakmaroli.kahanse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Card
import com.jakmaroli.kahanse.ui.theme.Chip
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.Orange
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexMono
import com.jakmaroli.kahanse.ui.theme.PlexSans

/** The one big action on a screen: a 56 dp full-width pill. */
@Composable
fun BigAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = Orange,
    content: Color = Color.White,
    leading: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content)
    ) {
        if (leading != null) {
            leading()
            Box(Modifier.width(10.dp))
        }
        Text(text, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
    }
}

/** The orange "?" app mark beside the KahanSe wordmark. */
@Composable
fun AppMark(color: Color = Ink, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.size(28.dp).background(Orange, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) { Text("?", color = Color.White, fontFamily = PlexSans, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        Text("KahanSe", color = color, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    }
}

/** Small mono tag such as SAMPLE, TRACED or NEVER GIVEN. */
@Composable
fun Tag(text: String, color: Color, modifier: Modifier = Modifier, dashed: Boolean = false, fill: Color? = null) {
    Box(
        modifier
            .then(if (fill != null) Modifier.background(fill, RoundedCornerShape(4.dp)) else Modifier)
            .drawBehind {
                if (fill == null) drawRoundRect(
                    color = color,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
                    style = Stroke(
                        1.dp.toPx(),
                        pathEffect = if (dashed) androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 4f)) else null
                    )
                )
            }
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text.uppercase(), color = color, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.2.sp)
    }
}

/** Label for example data shown before the feature behind it exists (CLAUDE.md: label staged data). */
@Composable
fun SampleTag(modifier: Modifier = Modifier) = Tag("Sample", Ink3, modifier, fill = Chip)

/** EN / हि segmented control. */
@Composable
fun LanguageToggle(hindi: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.background(Chip, CircleShape).padding(4.dp)) {
        listOf(false to "EN", true to "हि").forEach { (isHindi, label) ->
            val selected = hindi == isHindi
            Box(
                Modifier
                    .size(width = 52.dp, height = 40.dp)
                    .background(if (selected) Card else Color.Transparent, CircleShape)
                    .clickable(role = Role.Tab) { onChange(isHindi) },
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = if (selected) Ink else Ink3, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }
    }
}

/** Round double-ring seal, e.g. 48 MIN / TRACED / AFTER OTP, turned −12°. */
@Composable
fun Seal(top: String, word: String, bottom: String, modifier: Modifier = Modifier, size: Dp = 112.dp, wordStyle: TextStyle? = null) {
    Box(
        modifier
            .size(size)
            .rotate(-12f)
            .drawBehind {
                val r = this.size.minDimension / 2
                drawCircle(Card, r)
                drawCircle(Blue, r - 1.5.dp.toPx(), style = Stroke(3.dp.toPx()))
                drawCircle(Blue, r - 7.dp.toPx(), Offset(this.size.width / 2, this.size.height / 2), style = Stroke(1.dp.toPx()))
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (top.isNotEmpty()) Text(top, color = Blue, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = (size.value / 11).sp, letterSpacing = 1.sp)
            Text(
                word, color = Blue,
                style = wordStyle ?: TextStyle(fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = (size.value / 5).sp)
            )
            if (bottom.isNotEmpty()) Text(bottom, color = Blue, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = (size.value / 12).sp, letterSpacing = 1.sp)
        }
    }
}

/** A cream card with the paper-line border, 20 dp corners. */
@Composable
fun PaperCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier
            .fillMaxWidth()
            .background(Card, shape)
            .border(1.dp, com.jakmaroli.kahanse.ui.theme.Line, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(20.dp)
    ) { content() }
}
