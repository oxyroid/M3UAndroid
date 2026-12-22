package com.m3u.tv

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

object TvColors {
    val Background = Color(0xFF120F0C)
    val BackgroundSoft = Color(0xFF1A1510)
    val Surface = Color(0xFF211A11)
    val SurfaceRaised = Color(0xFF2E2314)
    val Focus = Color(0xFFF0CA4C)
    val Accent = Color(0xFFCEAB4D)
    val Danger = Color(0xFFFF8A80)
    val OnFocus = Color(0xFF120F0C)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFDADADA)
    val TextMuted = Color(0xFFB5A996)
}

object TvFonts {
    val Body = FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semi_bold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold)
    )
    val Accent = FontFamily(
        Font(R.font.lexend_exa_medium, FontWeight.Medium)
    )
}

enum class TvDestination(
    val icon: ImageVector
) {
    Home(Icons.Rounded.Home),
    Library(Icons.AutoMirrored.Rounded.PlaylistPlay),
    Favorites(Icons.Rounded.Favorite),
    Status(Icons.Rounded.Settings)
}

enum class TvSurface {
    Browse,
    Player
}
