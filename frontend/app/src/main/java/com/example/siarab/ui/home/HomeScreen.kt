package com.example.siarab.ui.home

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar

@Composable
fun HomeScreen(
    darkTheme: Boolean,
    userName: String = "Ahmad Fauzi",
    onScanClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onStatisticsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    // =========================================================
    // COLORS
    // =========================================================

    val background =
        if (darkTheme)
            Color(0xFF101C2B)
        else
            Color(0xFFF7F5F1)

    val textPrimary =
        if (darkTheme)
            Color(0xFFF5F7F6)
        else
            Color(0xFF24312F)

    val textSecondary =
        if (darkTheme)
            Color(0xFF9EACB8)
        else
            Color(0xFF7A8582)

    val surface =
        if (darkTheme)
            Color(0xFF1C2D40)
        else
            Color.White

    val softSurface =
        if (darkTheme)
            Color(0xFF203348)
        else
            Color(0xFFF7F5F1)

    val teal =
        Color(0xFF3A8F82)

    val darkTeal =
        Color(0xFF2D796F)

    val white =
        Color.White

    val progressTrack =
        if (darkTheme)
            Color(0xFF34485B)
        else
            Color(0xFFE9E7E1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .statusBarsPadding()
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 12.dp,
                    bottom = 105.dp
                )
        ) {

            // =================================================
            // HEADER
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = "Halo,",
                        color = textSecondary,
                        fontSize = 12.sp
                    )

                    Text(
                        text = "$userName 👋",
                        color = textPrimary,
                        fontSize = 20.sp,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(3.dp)
                    )

                    Text(
                        text =
                            "Siap belajar kosa kata hari ini?",
                        color = textSecondary,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(
                            RoundedCornerShape(12.dp)
                        )
                        .background(teal),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            userName
                                .firstOrNull()
                                ?.uppercase()
                                ?: "A",
                        color = white,
                        fontWeight =
                            FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )

            // =================================================
            // MAIN SCAN CARD
            // =================================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(
                        RoundedCornerShape(18.dp)
                    )
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                darkTeal,
                                teal
                            )
                        )
                    )
                    .clickable {
                        onScanClick()
                    }
            ) {

                Column(
                    modifier = Modifier
                        .padding(17.dp)
                        .align(
                            Alignment.TopStart
                        )
                ) {

                    Box(
                        modifier = Modifier
                            .clip(
                                RoundedCornerShape(7.dp)
                            )
                            .background(
                                Color.White.copy(
                                    alpha = 0.20f
                                )
                            )
                            .padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            )
                    ) {

                        Text(
                            text = "FITUR UTAMA",
                            color = white,
                            fontSize = 9.sp,
                            fontWeight =
                                FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(13.dp)
                    )

                    Text(
                        text = "Scan Kosa Kata",
                        color = white,
                        fontSize = 17.sp,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(5.dp)
                    )

                    Text(
                        text =
                            "Kenali teks Arab dan lihat artinya\nsecara instan",
                        color =
                            white.copy(
                                alpha = 0.92f
                            ),
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Color.White.copy(
                                    alpha = 0.18f
                                )
                            )
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.CameraAlt,
                            contentDescription =
                                "Kamera",
                            tint = white,
                            modifier =
                                Modifier.size(14.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(5.dp)
                        )

                        Text(
                            text = "Buka Kamera",
                            color = white,
                            fontSize = 10.sp,
                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(
                            Alignment.CenterEnd
                        )
                        .padding(
                            end = 25.dp
                        )
                        .size(58.dp),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint =
                            white.copy(
                                alpha = 0.65f
                            ),
                        modifier =
                            Modifier.size(48.dp)
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )

            // =================================================
            // FEATURE SHORTCUTS
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                FeatureShortcut(
                    modifier =
                        Modifier.weight(1f),
                    icon =
                        Icons.Default.History,
                    title = "History",
                    subtitle = "Riwayat scan",
                    background =
                        if (darkTheme)
                            Color(0xFF26364A)
                        else
                            Color(0xFFE2E4E8),
                    iconColor =
                        if (darkTheme)
                            Color(0xFF9FB5E8)
                        else
                            Color(0xFF25417F),
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    iconBackground =
                        if (darkTheme)
                            Color(0xFF34485B)
                        else
                            Color.White.copy(
                                alpha = 0.7f
                            ),
                    onClick =
                        onHistoryClick
                )

                FeatureShortcut(
                    modifier =
                        Modifier.weight(1f),
                    icon =
                        Icons.Default.Quiz,
                    title = "Quiz",
                    subtitle = "Uji kemampuan",
                    background =
                        if (darkTheme)
                            Color(0xFF3D2B35)
                        else
                            Color(0xFFEADADA),
                    iconColor =
                        if (darkTheme)
                            Color(0xFFE69BA5)
                        else
                            Color(0xFF8D1D2C),
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    iconBackground =
                        if (darkTheme)
                            Color(0xFF553B45)
                        else
                            Color.White.copy(
                                alpha = 0.7f
                            ),
                    onClick =
                        onQuizClick
                )

                FeatureShortcut(
                    modifier =
                        Modifier.weight(1f),
                    icon =
                        Icons.Default.BarChart,
                    title = "Statistik",
                    subtitle = "Perkembangan",
                    background =
                        if (darkTheme)
                            Color(0xFF3C3527)
                        else
                            Color(0xFFF0E5C8),
                    iconColor =
                        if (darkTheme)
                            Color(0xFFE3C77E)
                        else
                            Color(0xFF88651C),
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    iconBackground =
                        if (darkTheme)
                            Color(0xFF52462E)
                        else
                            Color.White.copy(
                                alpha = 0.7f
                            ),
                    onClick =
                        onStatisticsClick
                )
            }

            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )

            // =================================================
            // LEARNING SUMMARY
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Ringkasan Belajar",
                    color = textPrimary,
                    fontSize = 13.sp,
                    fontWeight =
                        FontWeight.Bold,
                    modifier =
                        Modifier.weight(1f)
                )

                Text(
                    text = "Lihat semua",
                    color = teal,
                    fontSize = 10.sp
                )
            }

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(17.dp)
                    )
                    .background(surface)
                    .padding(14.dp)
            ) {

                // =================================================
                // SUMMARY
                // =================================================

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(9.dp)
                ) {

                    SummaryItem(
                        modifier =
                            Modifier.weight(1f),
                        value = "24",
                        label = "Kosa Kata",
                        subLabel = "dipelajari",
                        background =
                            softSurface,
                        teal = teal,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    SummaryItem(
                        modifier =
                            Modifier.weight(1f),
                        value = "3",
                        label = "Quiz",
                        subLabel = "diselesaikan",
                        background =
                            softSurface,
                        teal = teal,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )
                }

                Column(
                    modifier =
                        Modifier.padding(
                            top = 90.dp
                        )
                ) {

                    // =================================================
                    // PROGRESS QUIZ
                    // =================================================

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Progress Quiz",
                            color = textPrimary,
                            fontSize = 11.sp,
                            fontWeight =
                                FontWeight.SemiBold,
                            modifier =
                                Modifier.weight(1f)
                        )

                        Text(
                            text = "3 / 10",
                            color = teal,
                            fontSize = 10.sp,
                            fontWeight =
                                FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    LinearProgressIndicator(
                        progress = {
                            0.3f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(
                                RoundedCornerShape(8.dp)
                            ),
                        color = teal,
                        trackColor =
                            progressTrack
                    )

                    Spacer(
                        modifier =
                            Modifier.height(5.dp)
                    )

                    Text(
                        text =
                            "7 quiz tersisa minggu ini",
                        color = textSecondary,
                        fontSize = 9.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )

                    // =================================================
                    // AKTIVITAS MINGGUAN
                    // =================================================

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text =
                                "Aktivitas Mingguan",
                            color = textPrimary,
                            fontSize = 11.sp,
                            fontWeight =
                                FontWeight.SemiBold,
                            modifier =
                                Modifier.weight(1f)
                        )

                        Text(
                            text =
                                "kata discan / hari",
                            color = textSecondary,
                            fontSize = 8.sp
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(9.dp)
                    )

                    WeeklyActivityChart(
                        teal = teal,
                        mutedBackground =
                            if (darkTheme)
                                Color(0xFF263A45)
                            else
                                Color(0xFFE8F0ED),
                        textSecondary =
                            textSecondary
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )
        }

        // =====================================================
        // BOTTOM NAVIGATION
        // =====================================================

        SiARABBottomBar(
            modifier =
                Modifier.align(
                    Alignment.BottomCenter
                ),
            selectedItem = "home",
            darkTheme = darkTheme,

            onHomeClick = {},

            onHistoryClick =
                onHistoryClick,

            onTakePhotoClick =
                onScanClick,

            onQuizClick =
                onQuizClick,

            onProfileClick =
                onProfileClick
        )
    }
}


// =============================================================
// FEATURE SHORTCUT
// =============================================================

@Composable
private fun FeatureShortcut(
    modifier: Modifier,
    icon:
    androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    background: Color,
    iconColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    iconBackground: Color,
    onClick: () -> Unit
) {

    Column(
        modifier = modifier
            .height(94.dp)
            .clip(
                RoundedCornerShape(14.dp)
            )
            .background(background)
            .clickable {
                onClick()
            }
            .padding(10.dp)
    ) {

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(
                    RoundedCornerShape(8.dp)
                )
                .background(iconBackground),
            contentAlignment =
                Alignment.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier =
                    Modifier.size(16.dp)
            )
        }

        Spacer(
            modifier =
                Modifier.height(7.dp)
        )

        Text(
            text = title,
            color = textPrimary,
            fontSize = 11.sp,
            fontWeight =
                FontWeight.Bold
        )

        Text(
            text = subtitle,
            color = textSecondary,
            fontSize = 8.sp
        )
    }
}


// =============================================================
// SUMMARY ITEM
// =============================================================

@Composable
private fun SummaryItem(
    modifier: Modifier,
    value: String,
    label: String,
    subLabel: String,
    background: Color,
    teal: Color,
    textPrimary: Color,
    textSecondary: Color
) {

    Column(
        modifier = modifier
            .height(66.dp)
            .clip(
                RoundedCornerShape(10.dp)
            )
            .background(background)
            .padding(
                vertical = 8.dp
            ),
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = value,
            color = teal,
            fontSize = 21.sp,
            fontWeight =
                FontWeight.Bold
        )

        Text(
            text = label,
            color = textPrimary,
            fontSize = 9.sp,
            fontWeight =
                FontWeight.SemiBold
        )

        Text(
            text = subLabel,
            color = textSecondary,
            fontSize = 8.sp
        )
    }
}


// =============================================================
// WEEKLY ACTIVITY
// =============================================================

@Composable
private fun WeeklyActivityChart(
    teal: Color,
    mutedBackground: Color,
    textSecondary: Color
) {

    val values = listOf(
        0.35f,
        0.55f,
        0.18f,
        0.75f,
        0.95f,
        0.08f,
        0.20f
    )

    val labels = listOf(
        "S",
        "S",
        "R",
        "K",
        "J",
        "S",
        "M"
    )

    Row(
        modifier =
            Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.SpaceBetween,
        verticalAlignment =
            Alignment.Bottom
    ) {

        values.forEachIndexed {
                index,
                value
            ->

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(
                            (58 * value + 10)
                                .dp
                        )
                        .clip(
                            RoundedCornerShape(6.dp)
                        )
                        .background(
                            if (index == 4)
                                teal
                            else
                                mutedBackground
                        )
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text = labels[index],
                    color = textSecondary,
                    fontSize = 8.sp
                )
            }
        }
    }
}