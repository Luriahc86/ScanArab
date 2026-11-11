package com.example.siarab.ui.quiz

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import com.example.siarab.ui.components.ErrorMessage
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
import com.example.siarab.ui.theme.Baloo2

// =============================================================
// COLORS
// =============================================================

private val QuizGreen = Color(0xFF2F8FF0)

private val LightBackground = Color(0xFFFFF6DF)
private val LightSurface = Color.White
private val LightSurfaceVariant = Color(0xFFFFF6DF)
private val LightTextPrimary = Color(0xFF2B2560)
private val LightTextSecondary = Color(0xFF6E6897)
private val LightCardBorder = Color(0xFFF0E3C2)
private val LightSoftGreen = Color(0xFFE4F0FD)
private val LightSoftYellow = Color(0xFFFFF0BF)
private val LightProgressBackground = Color(0xFFF0E3C2)

private val DarkBackground = Color(0xFF17152E)
private val DarkSurface = Color(0xFF221F42)
private val DarkSurfaceVariant = Color(0xFF2D2956)
private val DarkTextPrimary = Color(0xFFF7F4FF)
private val DarkTextSecondary = Color(0xFFABA5D3)
private val DarkCardBorder = Color(0xFF3B366A)
private val DarkSoftGreen = Color(0xFF1D2F5E)
private val DarkSoftYellow = Color(0xFF463A1E)
private val DarkProgressBackground = Color(0xFF3B366A)

private val MatchingYellow = Color(0xFFD99A00)


// =============================================================
// QUIZ SCREEN
// =============================================================

@Composable
fun QuizScreen(
    darkTheme: Boolean,
    guestMode: Boolean = false,

    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onTakePhotoClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},

    onMultipleChoiceClick: () -> Unit = {},
    onMatchingClick: () -> Unit = {},

    // Dari GET /quiz/summary: 10 jawaban terakhir.
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    recentCorrect: Int = 0,
    recentAnswered: Int = 0,
    matchingScore: Int? = null,
    matchingCorrect: Int = 0,
    matchingAttempts: Int = 0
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp)
        ) {
                if (guestMode) androidx.compose.material3.TextButton(onClick = onTakePhotoClick) { Text("Kembali ke scan") }
                Text(
                    fontFamily = Baloo2,
                    text = "Quiz Kosa Kata",
                    color = textPrimary,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Pilih jenis latihan untuk memulai",
                    color = textSecondary,
                    fontSize = 14.sp
                )
        }

        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 18.dp,
                    vertical = 18.dp
                )
        ) {

            // -------------------------------------------------
            // PILIHAN GANDA
            // -------------------------------------------------

            QuizTypeCard(
                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                iconBackground = softGreen,
                iconTint = QuizGreen,
                title = "Pilihan Ganda",
                description = "Uji pemahaman arti kosa kata dari hingga 10\nsoal",
                firstInfo = "Hingga 10 Soal",
                secondInfo = "~5 menit",
                firstInfoBackground = softGreen,
                secondInfoBackground = softYellow,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                arrowColor = if (darkTheme) DarkTextSecondary
                else Color(0xFFE4D3A8),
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
                icon = Icons.Rounded.GridView,
                iconBackground = softYellow,
                iconTint = MatchingYellow,
                title = "Matching Gambar",
                description = "Cocokkan kata Arab dengan gambar\nyang tepat",
                firstInfo = "4 soal",
                secondInfo = "~3 menit",
                firstInfoBackground = softYellow,
                secondInfoBackground = softGreen,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                arrowColor = if (darkTheme) DarkTextSecondary
                else Color(0xFFE4D3A8),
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

            if (!guestMode) Text(
                text = "Statistik Kuis",
                color = textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(
                    start = 4.dp,
                    bottom = 8.dp
                )
            )

            if (!guestMode && isLoading) com.example.siarab.ui.components.InlineLoading()
            if (!guestMode) ErrorMessage(errorMessage)
            if (!guestMode && errorMessage != null) TextButton(onClick = onRetry, enabled = !isLoading) { Text("Coba lagi") }
            if (!guestMode && !isLoading && errorMessage == null) PerformanceCard(
                recentCorrect = recentCorrect,
                recentAnswered = recentAnswered,
                matchingScore = matchingScore,
                matchingCorrect = matchingCorrect,
                matchingAttempts = matchingAttempts,
                surfaceColor = surfaceColor,
                surfaceVariantColor = surfaceVariantColor,
                textSecondary = textSecondary,
                progressBackground = progressBackground
            )
        }

        // =====================================================
        // GLOBAL BOTTOM BAR
        // =====================================================

        if (!guestMode) SiARABBottomBar(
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
                fontSize = 12.sp,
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
            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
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
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// =============================================================
// PERFORMANCE CARD
// =============================================================

@Composable
private fun PerformanceCard(
    recentCorrect: Int,
    recentAnswered: Int,
    matchingScore: Int?,
    matchingCorrect: Int,
    matchingAttempts: Int,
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
            score = if (recentAnswered > 0) "$recentCorrect/$recentAnswered" else "—",
            detail = "10 jawaban terakhir",
            progress = if (recentAnswered > 0) recentCorrect.toFloat() / recentAnswered else 0f,
            backgroundColor = surfaceVariantColor,
            textSecondary = textSecondary,
            progressBackground = progressBackground
        )

        PerformanceItem(
            modifier = Modifier.weight(1f),
            title = "Matching",
            score = matchingScore?.let { "$it%" } ?: "—",
            detail = if (matchingScore != null) "$matchingCorrect/$matchingAttempts percobaan" else "Belum ada hasil",
            progress = (matchingScore ?: 0).coerceIn(0, 100) / 100f,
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
    detail: String,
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
            fontSize = 11.sp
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

        Text(text = detail, color = textSecondary, fontSize = 10.sp, lineHeight = 13.sp)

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
