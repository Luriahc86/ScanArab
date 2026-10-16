package com.example.siarab.ui.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import com.example.siarab.ui.components.LoadingOrError
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.model.LearningSummary
import com.example.siarab.ui.model.chartMax
import com.example.siarab.ui.theme.Baloo2

// =============================================================
// COLORS
// =============================================================

private val Teal = Color(0xFF2F8FF0)

private val LightBackground = Color(0xFFFFF6DF)
private val LightSurface = Color.White
private val LightSurfaceVariant = Color(0xFFFFF6DF)
private val LightTextPrimary = Color(0xFF2B2560)
private val LightTextSecondary = Color(0xFF6E6897)
private val LightBorder = Color(0xFFF0E3C2)
private val LightProgress = Color(0xFFE4F0FD)

private val DarkBackground = Color(0xFF17152E)
private val DarkSurface = Color(0xFF221F42)
private val DarkSurfaceVariant = Color(0xFF2D2956)
private val DarkTextPrimary = Color(0xFFF7F4FF)
private val DarkTextSecondary = Color(0xFFABA5D3)
private val DarkBorder = Color(0xFF3B366A)
private val DarkProgress = Color(0xFF1D2F5E)

private val BlueNumber = Color(0xFF2F8FF0)
private val RedNumber = Color(0xFFFF5A5F)
private val YellowNumber = Color(0xFFD99A00)
private val MatchingYellow = Color(0xFFD99A00)


// =============================================================
// STATISTICS SCREEN
// =============================================================

@Composable
fun StatisticsScreen(
    darkTheme: Boolean,

    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit,

    // Data dari GET /stats/me; dimuat oleh AppNavigation.
    summary: LearningSummary = LearningSummary.Empty,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {}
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

    val borderColor =
        if (darkTheme) DarkBorder else LightBorder

    val progressBackground =
        if (darkTheme) DarkProgress else LightProgress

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
                .height(122.dp)
                .background(Teal)
                .padding(horizontal = 18.dp)
        ) {

            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(y = 4.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                // -------------------------------------------------
                // BACK BUTTON
                // -------------------------------------------------

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(
                            RoundedCornerShape(10.dp)
                        )
                        .background(
                            Color.White.copy(alpha = 0.18f)
                        )
                        .clickable {
                            onBackClick()
                        },

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column {

                    Text(
                        fontFamily = Baloo2,
                        text = "Statistik Pembelajaran",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        text = "Minggu ini",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 13.sp
                    )
                }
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
                    horizontal = 16.dp,
                    vertical = 16.dp
                ),

            verticalArrangement = Arrangement.Top
        ) {

            if (isLoading || errorMessage != null) {
                LoadingOrError(
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    textColor = textPrimary,
                    onRetry = onRetry
                )
                return@Column
            }

            // =================================================
            // ROW 1
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = summary.uniqueWords.toString(),
                    title = "Kosa Kata",
                    subtitle = "dipelajari",
                    numberColor = Teal,
                    badgeBackground = if (darkTheme) {
                        Color(0xFF1D2F5E)
                    } else {
                        Color(0xFFE4F0FD)
                    },
                    surfaceColor = surfaceColor,
                    borderColor = borderColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = summary.totalScans.toString(),
                    title = "Total Scan",
                    subtitle = "dilakukan",
                    numberColor = BlueNumber,
                    badgeBackground = if (darkTheme) {
                        Color(0xFF1D2F5E)
                    } else {
                        Color(0xFFE4F0FD)
                    },
                    surfaceColor = surfaceColor,
                    borderColor = borderColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // =================================================
            // ROW 2
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = summary.quizAnswered.toString(),
                    title = "Soal Quiz",
                    subtitle = "dijawab",
                    numberColor = RedNumber,
                    badgeBackground = if (darkTheme) {
                        Color(0xFF45233A)
                    } else {
                        Color(0xFFFFE5E5)
                    },
                    surfaceColor = surfaceColor,
                    borderColor = borderColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = "${summary.quizAccuracy}%",
                    title = "Jawaban",
                    subtitle = "benar",
                    numberColor = YellowNumber,
                    badgeBackground = if (darkTheme) {
                        Color(0xFF463A1E)
                    } else {
                        Color(0xFFFFF0BF)
                    },
                    surfaceColor = surfaceColor,
                    borderColor = borderColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // AKTIVITAS MINGGUAN
            // =================================================

            WeeklyActivityCard(
                summary = summary,
                surfaceColor = surfaceColor,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                borderColor = borderColor,
                progressBackground = progressBackground,
                darkTheme = darkTheme
            )
        }

        // =====================================================
        // GLOBAL BOTTOM BAR
        // =====================================================

        SiARABBottomBar(
            modifier = Modifier.fillMaxWidth(),

            selectedItem = "home",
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
// STATISTIC CARD
// =============================================================

@Composable
private fun StatisticCard(
    modifier: Modifier,

    number: String,
    title: String,
    subtitle: String,

    numberColor: Color,
    badgeBackground: Color,

    surfaceColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textSecondary: Color
) {

    Column(
        modifier = modifier
            .height(127.dp)
            .clip(
                RoundedCornerShape(14.dp)
            )
            .background(surfaceColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(15.dp)
    ) {

        // -----------------------------------------------------
        // NUMBER BADGE
        // -----------------------------------------------------

        Box(
            modifier = Modifier
                .size(33.dp)
                .clip(
                    RoundedCornerShape(9.dp)
                )
                .background(badgeBackground),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = number,
                color = numberColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            fontFamily = Baloo2,
            text = number,
            color = numberColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = title,
            color = textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = subtitle,
            color = textSecondary,
            fontSize = 12.sp
        )
    }
}


// =============================================================
// WEEKLY ACTIVITY CARD
// =============================================================

@Composable
private fun WeeklyActivityCard(
    summary: LearningSummary,
    surfaceColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    borderColor: Color,
    progressBackground: Color,
    darkTheme: Boolean
) {

    val days = summary.week.map { it.label to it.count }

    // Minimal 1 supaya minggu tanpa scan tidak membagi dengan nol.
    val maxValue = summary.week.chartMax()
    val maxBarHeight = 50.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(15.dp)
            )
            .background(surfaceColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(15.dp)
            )
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp
            )
    ) {

        // =====================================================
        // HEADER
        // =====================================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Aktivitas Mingguan",
                color = textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "jumlah scan / hari",
                color = textSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        // =====================================================
        // GRAPH
        // =====================================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp),

            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {

            days.forEach { (day, value) ->

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // -------------------------------------------------
                    // VALUE
                    // -------------------------------------------------

                    Text(
                        text = value.toString(),
                        color = if (value == maxValue) {
                            Teal
                        } else {
                            textSecondary
                        },
                        fontSize = 11.sp,
                        lineHeight = 10.sp,
                        fontWeight = if (value == maxValue) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    // -------------------------------------------------
                    // BAR
                    // -------------------------------------------------

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(maxBarHeight),

                        contentAlignment = Alignment.BottomCenter
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(
                                    maxBarHeight *
                                            (
                                                    value.toFloat()
                                                            / maxValue.toFloat()
                                                    )
                                )
                                .clip(
                                    RoundedCornerShape(6.dp)
                                )
                                .background(
                                    if (value == maxValue) {
                                        Teal
                                    } else {
                                        if (darkTheme) {
                                            Color(0xFF2B4C8F)
                                        } else {
                                            Color(0xFFE4F0FD)
                                        }
                                    }
                                )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    // -------------------------------------------------
                    // DAY
                    // -------------------------------------------------

                    Text(
                        text = day,
                        color = if (value == maxValue) {
                            Teal
                        } else {
                            textSecondary
                        },
                        fontSize = 11.sp,
                        lineHeight = 10.sp,
                        fontWeight = if (value == maxValue) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        // =====================================================
        // TOTAL MINGGU
        // =====================================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(
                    RoundedCornerShape(8.dp)
                )
                .background(
                    if (darkTheme) {
                        DarkSurfaceVariant
                    } else {
                        LightBackground
                    }
                )
                .padding(horizontal = 12.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Total minggu ini",
                color = textSecondary,
                fontSize = 12.sp
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "${summary.weekTotalScans} scan · ${summary.weekUniqueWords} kata",
                color = Teal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}