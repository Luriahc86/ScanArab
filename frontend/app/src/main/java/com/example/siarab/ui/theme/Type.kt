package com.example.siarab.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.siarab.R

// Logo & judul
val Baloo2 = FontFamily(
    Font(R.font.baloo2_600, FontWeight.SemiBold),
    Font(R.font.baloo2_700, FontWeight.Bold),
    Font(R.font.baloo2_800, FontWeight.ExtraBold)
)

// Teks UI
val Nunito = FontFamily(
    Font(R.font.nunito_400, FontWeight.Normal),
    Font(R.font.nunito_600, FontWeight.Medium),
    Font(R.font.nunito_600, FontWeight.SemiBold),
    Font(R.font.nunito_700, FontWeight.Bold),
    Font(R.font.nunito_800, FontWeight.ExtraBold)
)

// Teks Arab
val BalooBhaijaan2 = FontFamily(
    Font(R.font.baloo_bhaijaan2_500, FontWeight.Normal),
    Font(R.font.baloo_bhaijaan2_500, FontWeight.Medium),
    Font(R.font.baloo_bhaijaan2_700, FontWeight.SemiBold),
    Font(R.font.baloo_bhaijaan2_700, FontWeight.Bold)
)

private val Default = Typography()

// Semua Text tanpa style eksplisit mewarisi bodyLarge,
// jadi Nunito otomatis menjadi font dasar aplikasi.
val Typography = Typography(
    displayLarge = Default.displayLarge.copy(fontFamily = Baloo2),
    displayMedium = Default.displayMedium.copy(fontFamily = Baloo2),
    displaySmall = Default.displaySmall.copy(fontFamily = Baloo2),
    headlineLarge = Default.headlineLarge.copy(fontFamily = Baloo2, fontWeight = FontWeight.Bold),
    headlineMedium = Default.headlineMedium.copy(fontFamily = Baloo2, fontWeight = FontWeight.Bold),
    headlineSmall = Default.headlineSmall.copy(fontFamily = Baloo2, fontWeight = FontWeight.Bold),
    titleLarge = Default.titleLarge.copy(fontFamily = Baloo2, fontWeight = FontWeight.Bold),
    titleMedium = Default.titleMedium.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold),
    titleSmall = Default.titleSmall.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(
        fontFamily = Nunito,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = Default.bodyMedium.copy(fontFamily = Nunito),
    bodySmall = Default.bodySmall.copy(fontFamily = Nunito),
    labelLarge = Default.labelLarge.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold),
    labelMedium = Default.labelMedium.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold),
    labelSmall = Default.labelSmall.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold)
)
