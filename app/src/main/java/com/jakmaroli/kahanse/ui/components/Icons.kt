package com.jakmaroli.kahanse.ui.components

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Line icons on a 24 x 24 grid, 2-unit stroke. Drawn here so the app needs no icon library.
 * Tint them with Icon(tint = …); the stroke colour below is only a placeholder.
 */
object KsIcons {
    private fun icon(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach { d ->
                addPath(
                    pathData = addPathNodes(d),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                )
            }
        }.build()

    val Passport = icon("passport", "M6 3h12a1 1 0 0 1 1 1v16a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1z", "M12 8a2.5 2.5 0 1 1 0 5a2.5 2.5 0 1 1 0-5z", "M9 17h6")
    val Phone = icon("phone", "M5 4h4l2 5-2.5 1.5a11 11 0 0 0 5 5L15 13l5 2v4a2 2 0 0 1-2 2A16 16 0 0 1 3 6a2 2 0 0 1 2-2")
    val Flag = icon("flag", "M5 21V4", "M5 4h11l-2 4 2 4H5")
    val ChevronRight = icon("chevron-right", "M9 6l6 6-6 6")
    val ChevronLeft = icon("chevron-left", "M15 6l-6 6 6 6")
    val Close = icon("close", "M6 6l12 12", "M18 6L6 18")
    val Home = icon("home", "M4 10l8-6 8 6v10H4z", "M10 20v-5h4v5")
    val Card = icon("card", "M4 6h16v12H4z", "M4 10h16", "M8 14h3")
    val Shield = icon("shield", "M12 3l7 3v5c0 5-3 8-7 10c-4-2-7-5-7-10V6z")
    val Cap = icon("cap", "M2 10l10-5 10 5-10 5z", "M6 12v4c3 2 9 2 12 0v-4")
    val Health = icon("health", "M5 4h14a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z", "M12 8v8", "M8 12h8")
    val Megaphone = icon("megaphone", "M4 10v4h3l6 4V6L7 10z", "M17 9a4 4 0 0 1 0 6", "M19.5 7a7 7 0 0 1 0 10")
    val Warning = icon("warning", "M12 4l9 16H3z", "M12 10v4", "M12 17v.5")
    val Info = icon("info", "M12 3a9 9 0 1 1 0 18a9 9 0 1 1 0-18z", "M12 11v5", "M12 8v.5")
    val Message = icon("message", "M4 5h16v11H9l-5 4z")
    val Check = icon("check", "M5 12l5 5 9-10")
}
