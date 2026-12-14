package com.byteai.tv.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Central color palette for both themes. Screens read these values instead of
 * hardcoding colors, so the light/dark toggle re-themes the whole app.
 */
object ByteTheme {
    // ---------- Dark (default) ----------
    val DarkBg = Color(0xFF121326)
    val DarkCard = Color(0xFF1C2029)
    val DarkCardAlt = Color(0xFF2A2E42)
    val DarkBorder = Color(0xFF262B3D)
    val DarkBorderSoft = Color(0xFF3A3F55)
    val DarkText = Color(0xFFFFFFFF)
    val DarkTextSub = Color(0xFF8A93A6)
    val DarkTextSoft = Color(0xFFC9D1E3)
    val DarkTextDim = Color(0xFF5C6478)
    val DarkFocusBg = Color(0xFF16303A)
    val DarkInputBg = Color(0xFF121326)
    val DarkDangerBg = Color(0xFF3A2A2A)
    val DarkSuccessBg = Color(0xFF1E3A2A)

    // ---------- Light ----------
    val LightBg = Color(0xFFF4F6FB)
    val LightCard = Color(0xFFFFFFFF)
    val LightCardAlt = Color(0xFFE4E8F2)
    val LightBorder = Color(0xFFD6DBE8)
    val LightBorderSoft = Color(0xFFC3CADB)
    val LightText = Color(0xFF121326)
    val LightTextSub = Color(0xFF5C6478)
    val LightTextSoft = Color(0xFF3A4258)
    val LightTextDim = Color(0xFF8A93A6)
    val LightFocusBg = Color(0xFFDFF3F8)
    val LightInputBg = Color(0xFFFFFFFF)
    val LightDangerBg = Color(0xFFFBE7E4)
    val LightSuccessBg = Color(0xFFDFF5E7)

    val DarkScheme = darkColorScheme(
        background = DarkBg,
        surface = DarkCard,
        primary = Color(0xFF02DEEF)
    )
    val LightScheme = lightColorScheme(
        background = LightBg,
        surface = LightCard,
        primary = Color(0xFF02A8BC)
    )
}
