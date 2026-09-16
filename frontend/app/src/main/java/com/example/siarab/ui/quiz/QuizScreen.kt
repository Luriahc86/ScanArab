package com.example.siarab.ui.quiz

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HelpOutline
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
// COLORS
// =============================================================

private val QuizGreen = Color(0xFF3A8F82)

private val LightBackground = Color(0xFFF7F5F1)
private val LightSurface = Color.White
private val LightSurfaceVariant = Color(0xFFF7F4EE)
private val LightTextPrimary = Color(0xFF24312F)
private val LightTextSecondary = Color(0xFF7A8582)
private val LightCardBorder = Color(0xFFE1DDD6)
private val LightSoftGreen = Color(0xFFE5F1ED)
private val LightSoftYellow = Color(0xFFF5ECD7)
private val LightProgressBackground = Color(0xFFDCD8D1)

private val DarkBackground = Color(0xFF101C2B)
private val DarkSurface = Color(0xFF1C2D40)
private val DarkSurfaceVariant = Color(0xFF203348)
private val DarkTextPrimary = Color(0xFFF5F7F6)
private val DarkTextSecondary = Color(0xFF9EACB8)
private val DarkCardBorder = Color(0xFF34485B)
private val DarkSoftGreen = Color(0xFF25473F)
private val DarkSoftYellow = Color(0xFF4A412B)
private val DarkProgressBackground = Color(0xFF34485B)

private val MatchingYellow = Color(0xFFD0A74D)


// =============================================================
// QUIZ SCREEN
// =============================================================

@Composable
fun QuizScreen(
    darkTheme: Boolean,

    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onTakePhotoClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},

    onMultipleChoiceClick: () -> Unit = {},
    onMatchingClick: () -> Unit = {}
) {

    // =========================================================
    // THEME COLORS
    // =========================================================

    val backgroundColor =
        if (darkTheme) DarkBackground else LightBackground

    val surfaceColor =
        if (darkTheme) DarkSurface else LightSurface

    val surfaceVariantColor =
        if (darkTheme) DarkSurfaceVariant else LightSurfaceVariant

    val textPrimary =
        if (darkTheme) DarkTextPrimary else LightTextPrimary

    val textSecondary =
        if (darkTheme) DarkTextSecondary else LightTextSecondary

    val cardBorder =
        if (darkTheme) DarkCardBorder else LightCardBorder

    val softGreen =
        if (darkTheme) DarkSoftGreen else LightSoftGreen

    val softYellow =
        if (darkTheme) DarkSoftYellow else LightSoftYellow

    val progressBackground =
        if (darkTheme) DarkProgressBackground
        else LightProgressBackground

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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp)
                .background(QuizGreen)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 18.dp,
                        vertical = 16.dp
                    )
            ) {

                Text(
                    text = "Quiz Kosa Kata",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Pilih jenis latihan untuk memulai",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.sp
                )
            }
        }

        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(
                    horizontal = 18.dp,
                    vertical = 18.dp
                )
        ) {

            // -------------------------------------------------
            // PILIHAN GANDA
            // -------------------------------------------------

            QuizTypeCard(
                icon = Icons.Default.HelpOutline,
                iconBackground = softGreen,
                iconTint = QuizGreen,
                title = "Pilihan Ganda",
                description = "Uji pemahaman arti kosa kata dari 10\nsoal",
                firstInfo = "10 Soal",
                secondInfo = "~5 menit",
                firstInfoBackground = softGreen,
                secondInfoBackground = softYellow,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                arrowColor = if (darkTheme) DarkTextSecondary
                else Color(0xFFD2D0CB),
                surfaceColor = surfaceColor,
                borderColor = cardBorder,
                onClick = onMultipleChoiceClick
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // -------------------------------------------------
            // MATCHING
            // -------------------------------------------------

            QuizTypeCard(
                icon = Icons.Default.GridView,
                iconBackground = softYellow,
                iconTint = MatchingYellow,
                title = "Matching Kata",
                description = "Cocokkan kata Arab dengan gambar\nyang tepat",
                firstInfo = "4 Pasang",
                secondInfo = "~3 menit",
                firstInfoBackground = softYellow,
                secondInfoBackground = softGreen,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                arrowColor = if (darkTheme) DarkTextSecondary
                else Color(0xFFD2D0CB),
                surfaceColor = surfaceColor,
                borderColor = cardBorder,
                onClick = onMatchingClick
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // -------------------------------------------------
            // PERFORMA TERAKHIR
            // -------------------------------------------------

            Text(
                text = "Performa Terakhir",
                color = textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(
                    start = 4.dp,
                    bottom = 8.dp
                )
            )

            PerformanceCard(
                surfaceColor = surfaceColor,
                surfaceVariantColor = surfaceVariantColor,
                textSecondary = textSecondary,
                progressBackground = progressBackground
            )
        }

        // =====================================================
        // GLOBAL BOTTOM BAR
        // =====================================================

        SiARABBottomBar(
            modifier = Modifier.fillMaxWidth(),

            selectedItem = "quiz",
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
// QUIZ TYPE CARD
// =============================================================

@Composable
private fun QuizTypeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBackground: Color,
    iconTint: Color,

    title: String,
    description: String,

    firstInfo: String,
    secondInfo: String,

    firstInfoBackground: Color,
    secondInfoBackground: Color,

    textPrimary: Color,
    textSecondary: Color,

    arrowColor: Color,
    surfaceColor: Color,
    borderColor: Color,

    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(
                RoundedCornerShape(14.dp)
            )
            .background(surfaceColor)
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp
            ),

        verticalAlignment = Alignment.CenterVertically
    ) {

        // =====================================================
        // ICON
        // =====================================================

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(
                    RoundedCornerShape(14.dp)
                )
                .background(iconBackground),

            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(25.dp)
            )
        }

        Spacer(
            modifier = Modifier.width(14.dp)
        )

        // =====================================================
        // TEXT
        // =====================================================

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = description,
                color = textSecondary,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                InfoChip(
                    text = firstInfo,
                    background = firstInfoBackground,
                    textColor = QuizGreen
                )

                InfoChip(
                    text = secondInfo,
                    background = secondInfoBackground,
                    textColor = QuizGreen
                )
            }
        }

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        // =====================================================
        // ARROW
        // =====================================================

        Icon(
            imageVector = Icons.Default.ArrowForwardIos,
            contentDescription = null,
            tint = arrowColor,
            modifier = Modifier.size(13.dp)
        )
    }
}


// =============================================================
// INFO CHIP
// =============================================================

@Composable
private fun InfoChip(
    text: String,
    background: Color,
    textColor: Color
) {

    Box(
        modifier = Modifier
            .clip(
                RoundedCornerShape(20.dp)
            )
            .background(background)
            .padding(
                horizontal = 9.dp,
                vertical = 5.dp
            )
    ) {

        Text(
            text = text,
            color = textColor,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// =============================================================
// PERFORMANCE CARD
// =============================================================

@Composable
private fun PerformanceCard(
    surfaceColor: Color,
    surfaceVariantColor: Color,
    textSecondary: Color,
    progressBackground: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(14.dp)
            )
            .background(surfaceColor)
            .padding(14.dp),

        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        PerformanceItem(
            modifier = Modifier.weight(1f),
            title = "Pilihan Ganda",
            score = "7/10",
            progress = 0.7f,
            backgroundColor = surfaceVariantColor,
            textSecondary = textSecondary,
            progressBackground = progressBackground
        )

        PerformanceItem(
            modifier = Modifier.weight(1f),
            title = "Matching",
            score = "4/4",
            progress = 1f,
            backgroundColor = surfaceVariantColor,
            textSecondary = textSecondary,
            progressBackground = progressBackground
        )
    }
}


// =============================================================
// PERFORMANCE ITEM
// =============================================================

@Composable
private fun PerformanceItem(
    modifier: Modifier,
    title: String,
    score: String,
    progress: Float,

    backgroundColor: Color,
    textSecondary: Color,
    progressBackground: Color
) {

    Column(
        modifier = modifier
            .clip(
                RoundedCornerShape(10.dp)
            )
            .background(backgroundColor)
            .padding(
                horizontal = 9.dp,
                vertical = 8.dp
            )
    ) {

        Text(
            text = title,
            color = textSecondary,
            fontSize = 8.sp
        )

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(
            text = score,
            color = QuizGreen,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        // =====================================================
        // PROGRESS BAR
        // =====================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(
                    RoundedCornerShape(10.dp)
                )
                .background(progressBackground)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(3.dp)
                    .clip(
                        RoundedCornerShape(10.dp)
                    )
                    .background(QuizGreen)
            )
        }
    }
}