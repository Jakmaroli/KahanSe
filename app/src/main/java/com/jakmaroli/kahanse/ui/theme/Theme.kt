package com.jakmaroli.kahanse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val KahanSeColors = lightColorScheme(
    background = Paper,
    surface = Card,
    primary = Orange,
    secondary = Blue,
    onBackground = Ink,
    onSurface = Ink,
    outline = Line2
)

@Composable
fun KahanSeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KahanSeColors,
        typography = KahanSeTypography,
        content = content
    )
}
