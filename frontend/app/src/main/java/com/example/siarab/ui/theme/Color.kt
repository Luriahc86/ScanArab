package com.example.siarab.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// =========================
// SCANARAB BRAND PALETTE
// (ScanArab Logo.pdf, halaman 4 & 5)
// =========================

val SunnyYellow = Color(0xFFFFD23F)
val CoralPop = Color(0xFFFF5A5F)
val SkyBlue = Color(0xFF2F8FF0)
val LeafGreen = Color(0xFF1FAF6B)
val Grape = Color(0xFF7B5CE6)
val NightInk = Color(0xFF2B2560)

// Varian brand untuk dark mode
val SunnyYellowDark = Color(0xFFFFD95E)
val CoralPopDark = Color(0xFFFF8A8E)
val SkyBlueDark = Color(0xFF6DB5FF)
val LeafGreenDark = Color(0xFF4FD69A)
val GrapeDark = Color(0xFFB3A2FF)
val NightSurface = Color(0xFF221F42)

// Turunan yang dipakai di UI
val SkyBlueDeep = Color(0xFF1F6FD0)
val SunnyYellowDeep = Color(0xFFE0A800)


// =========================
// SEMANTIC TOKENS
// =========================

@Immutable
data class ScanArabColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,

    val primary: Color,
    val primarySoft: Color,
    val onPrimary: Color,

    val yellow: Color,
    val yellowSoft: Color,
    val coral: Color,
    val coralSoft: Color,
    val leaf: Color,
    val leafSoft: Color,
    val grape: Color,
    val grapeSoft: Color,
    val sky: Color,
    val skySoft: Color,

    val isDark: Boolean
)

val LightScanArabColors = ScanArabColors(
    background = Color(0xFFFFF6DF),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFFFF6DF),
    border = Color(0xFFF0E3C2),
    textPrimary = NightInk,
    textSecondary = Color(0xFF6E6897),

    primary = SkyBlue,
    primarySoft = Color(0xFFE4F0FD),
    onPrimary = Color.White,

    yellow = SunnyYellow,
    yellowSoft = Color(0xFFFFF0BF),
    coral = CoralPop,
    coralSoft = Color(0xFFFFE5E5),
    leaf = LeafGreen,
    leafSoft = Color(0xFFDDF4E8),
    grape = Grape,
    grapeSoft = Color(0xFFECE7FD),
    sky = SkyBlue,
    skySoft = Color(0xFFE4F0FD),

    isDark = false
)

val DarkScanArabColors = ScanArabColors(
    background = Color(0xFF17152E),
    surface = NightSurface,
    surfaceVariant = Color(0xFF2D2956),
    border = Color(0xFF3B366A),
    textPrimary = Color(0xFFF7F4FF),
    textSecondary = Color(0xFFABA5D3),

    primary = SkyBlue,
    primarySoft = Color(0xFF1D2F5E),
    onPrimary = Color.White,

    yellow = SunnyYellowDark,
    yellowSoft = Color(0xFF463A1E),
    coral = CoralPopDark,
    coralSoft = Color(0xFF45233A),
    leaf = LeafGreenDark,
    leafSoft = Color(0xFF173D34),
    grape = GrapeDark,
    grapeSoft = Color(0xFF332A63),
    sky = SkyBlueDark,
    skySoft = Color(0xFF1D2F5E),

    isDark = true
)

val LocalScanArabColors = staticCompositionLocalOf { LightScanArabColors }
