package com.jakmaroli.kahanse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.R

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private fun family(name: String) = FontFamily(
    Font(GoogleFont(name), provider, FontWeight.Normal),
    Font(GoogleFont(name), provider, FontWeight.Medium),
    Font(GoogleFont(name), provider, FontWeight.SemiBold),
    Font(GoogleFont(name), provider, FontWeight.Bold)
)

val PlexSans = family("IBM Plex Sans")
val PlexCond = family("IBM Plex Sans Condensed")
val PlexMono = family("IBM Plex Mono")
val PlexDeva = family("IBM Plex Sans Devanagari")

val KahanSeTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlexCond, fontWeight = FontWeight.Bold,
        fontSize = 34.sp, lineHeight = 36.sp, letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlexCond, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 28.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlexSans, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlexSans, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlexMono, fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp, letterSpacing = 1.1.sp
    )
)
