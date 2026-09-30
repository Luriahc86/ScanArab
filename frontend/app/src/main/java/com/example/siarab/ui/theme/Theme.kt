package com.example.siarab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightColorScheme = lightColorScheme(
    primary = LightScanArabColors.primary,
    onPrimary = LightScanArabColors.onPrimary,
    primaryContainer = LightScanArabColors.primarySoft,
    onPrimaryContainer = SkyBlueDeep,
    secondary = SunnyYellow,
    onSecondary = NightInk,
    tertiary = Grape,
    error = CoralPop,

    background = LightScanArabColors.background,
    surface = LightScanArabColors.surface,
    surfaceVariant = LightScanArabColors.surfaceVariant,

    onBackground = LightScanArabColors.textPrimary,
    onSurface = LightScanArabColors.textPrimary,
    onSurfaceVariant = LightScanArabColors.textSecondary,

    outline = LightScanArabColors.border
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkScanArabColors.primary,
    onPrimary = DarkScanArabColors.onPrimary,
    primaryContainer = DarkScanArabColors.primarySoft,
    onPrimaryContainer = SkyBlueDark,
    secondary = SunnyYellowDark,
    onSecondary = NightInk,
    tertiary = GrapeDark,
    error = CoralPopDark,

    background = DarkScanArabColors.background,
    surface = DarkScanArabColors.surface,
    surfaceVariant = DarkScanArabColors.surfaceVariant,

    onBackground = DarkScanArabColors.textPrimary,
    onSurface = DarkScanArabColors.textPrimary,
    onSurfaceVariant = DarkScanArabColors.textSecondary,

    outline = DarkScanArabColors.border
)

@Composable
fun SIARABTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    CompositionLocalProvider(
        LocalScanArabColors provides
            if (darkTheme) DarkScanArabColors else LightScanArabColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

object ScanArabTheme {
    val colors: ScanArabColors
        @Composable
        @ReadOnlyComposable
        get() = LocalScanArabColors.current
}
