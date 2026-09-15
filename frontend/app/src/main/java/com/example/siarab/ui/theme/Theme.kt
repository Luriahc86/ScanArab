package com.example.siarab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = SiarabTeal,
    secondary = SiarabDarkTeal,

    background = SiarabLightBackground,
    surface = SiarabLightSurface,

    onBackground = SiarabLightText,
    onSurface = SiarabLightText,

    outline = SiarabLightBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = SiarabTeal,
    secondary = SiarabDarkTeal,

    background = SiarabDarkBackground,
    surface = SiarabDarkSurface,

    onBackground = SiarabDarkText,
    onSurface = SiarabDarkText,

    outline = SiarabDarkBorder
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}