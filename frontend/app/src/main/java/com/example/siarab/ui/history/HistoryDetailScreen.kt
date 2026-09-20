package com.example.siarab.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar

// =============================================================
// MAIN COLORS
// =============================================================

private val DetailGreen = Color(0xFF3A8F82)

private val LightBackground = Color(0xFFF7F5F1)
private val LightSurface = Color.White
private val LightText = Color(0xFF24312F)
private val LightMuted = Color(0xFF7A8582)
private val LightDivider = Color(0xFFE9E5DE)

private val DarkBackground = Color(0xFF101C2B)
private val DarkSurface = Color(0xFF1C2D40)
private val DarkSurfaceVariant = Color(0xFF203348)
private val DarkText = Color(0xFFF5F7F6)
private val DarkMuted = Color(0xFF9EACB8)
private val DarkDivider = Color(0xFF34485B)


// =============================================================
// HISTORY DETAIL SCREEN
// =============================================================

@Composable
fun HistoryDetailScreen(
    darkTheme: Boolean,

    arabic: String = "كِتَابٌ",
    transliteration: String = "Kitābun",
    translation: String = "Buku",
    date: String = "12 Sep 2026",

    onBackClick: () -> Unit = {},
    onListenClick: () -> Unit = {},

    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onTakePhotoClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    // =========================================================
    // THEME
    // =========================================================

    val backgroundColor =
        if (darkTheme) DarkBackground else LightBackground

    val surfaceColor =
        if (darkTheme) DarkSurface else LightSurface

    val surfaceVariantColor =
        if (darkTheme) DarkSurfaceVariant else Color(0xFFF1F3F1)

    val textPrimary =
        if (darkTheme) DarkText else LightText

    val textSecondary =
        if (darkTheme) DarkMuted else LightMuted

    val dividerColor =
        if (darkTheme) DarkDivider else LightDivider

    // =========================================================
    // ROOT
    // =========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {

        // =====================================================
        // HEADER
        // =====================================================

        DetailHeader(
            arabic = arabic,
            transliteration = transliteration,
            translation = translation,
            onBackClick = onBackClick
        )

        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 10.dp
                )
        ) {

            // -------------------------------------------------
            // DENGARKAN
            // -------------------------------------------------

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(
                        RoundedCornerShape(10.dp)
                    )
                    .background(surfaceColor)
                    .clickable {
                        onListenClick()
                    }
                    .padding(
                        horizontal = 12.dp
                    ),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Dengarkan",
                    tint = DetailGreen,
                    modifier = Modifier.size(17.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Dengarkan",
                    color = textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(
                modifier = Modifier.height(11.dp)
            )

            // -------------------------------------------------
            // INFORMASI
            // -------------------------------------------------

            InformationCard(
                transliteration = transliteration,
                translation = translation,
                date = date,
                surfaceColor = surfaceColor,
                surfaceVariantColor = surfaceVariantColor,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                dividerColor = dividerColor
            )
        }

        // =====================================================
        // GLOBAL BOTTOM BAR
        // =====================================================

        SiARABBottomBar(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),

            selectedItem = "history",
            darkTheme = darkTheme,

            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onTakePhotoClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}


// =============================================================
// DETAIL HEADER
// =============================================================

@Composable
private fun DetailHeader(
    arabic: String,
    transliteration: String,
    translation: String,
    onBackClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(225.dp)
            .background(DetailGreen)
    ) {

        // =====================================================
        // BACK BUTTON
        // =====================================================

        Box(
            modifier = Modifier
                .padding(
                    start = 16.dp,
                    top = 12.dp
                )
                .size(32.dp)
                .clip(
                    RoundedCornerShape(9.dp)
                )
                .background(
                    Color.White.copy(alpha = 0.20f)
                )
                .clickable {
                    onBackClick()
                },

            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }

        // =====================================================
        // TITLE
        // =====================================================

        Text(
            text = "Detail Kosa Kata",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,

            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        )

        // =====================================================
        // WORD
        // =====================================================

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 18.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = arabic,
                color = Color.White,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = transliteration,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.sp
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = translation,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// =============================================================
// INFORMATION CARD
// =============================================================

@Composable
private fun InformationCard(
    transliteration: String,
    translation: String,
    date: String,

    surfaceColor: Color,
    surfaceVariantColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    dividerColor: Color
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(13.dp)
            )
            .background(surfaceColor)
            .padding(
                start = 13.dp,
                end = 13.dp,
                top = 13.dp,
                bottom = 10.dp
            )
    ) {

        Text(
            text = "Informasi",
            color = textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        DetailDivider(
            color = dividerColor
        )

        DetailRow(
            label = "Transliterasi",
            value = transliteration,
            textPrimary = textPrimary,
            textSecondary = textSecondary
        )

        DetailDivider(
            color = dividerColor
        )

        DetailRow(
            label = "Arti",
            value = translation,
            textPrimary = textPrimary,
            textSecondary = textSecondary
        )

        DetailDivider(
            color = dividerColor
        )

        DetailRow(
            label = "Tanggal Scan",
            value = date,
            textPrimary = textPrimary,
            textSecondary = textSecondary
        )
    }
}


// =============================================================
// DETAIL ROW
// =============================================================

@Composable
private fun DetailRow(
    label: String,
    value: String,
    textPrimary: Color,
    textSecondary: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = label,
            color = textSecondary,
            fontSize = 10.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            color = textPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


// =============================================================
// DIVIDER
// =============================================================

@Composable
private fun DetailDivider(
    color: Color
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}