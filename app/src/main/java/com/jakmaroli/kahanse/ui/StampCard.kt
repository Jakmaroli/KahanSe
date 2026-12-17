package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jakmaroli.kahanse.data.SenderType
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Mute
import com.jakmaroli.kahanse.ui.theme.Orange

enum class StampStyle { Gave, NeverGiven, Unknown }

fun styleForBrand(hasStamp: Boolean, types: List<SenderType>) = when {
    hasStamp -> StampStyle.Gave
    types.isNotEmpty() && types.all { it == SenderType.PROMOTIONAL } -> StampStyle.NeverGiven
    else -> StampStyle.Unknown
}

@Composable
fun StampCard(
    brand: String,
    header: String,
    style: StampStyle,
    modifier: Modifier = Modifier
) {
    val color = when (style) {
        StampStyle.Gave -> Blue
        StampStyle.NeverGiven -> Orange
        StampStyle.Unknown -> Mute
    }
    val effect = when (style) {
        StampStyle.Gave -> null
        StampStyle.NeverGiven -> PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
        StampStyle.Unknown -> PathEffect.dashPathEffect(floatArrayOf(3f, 9f))
    }

    Column(
        modifier = modifier
            .heightIn(min = 92.dp)
            .drawBehind {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx(), pathEffect = effect)
                )
            }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            brand,
            style = MaterialTheme.typography.headlineSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            header,
            style = MaterialTheme.typography.labelSmall,
            color = Mute,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
