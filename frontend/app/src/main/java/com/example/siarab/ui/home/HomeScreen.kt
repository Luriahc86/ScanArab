package com.example.siarab.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.foundation.layout.offset
import com.example.siarab.ui.components.SiARABBottomBar

private val Background = Color(0xFFF7F5F1)
private val TextDark = Color(0xFF24312F)
private val TextMuted = Color(0xFF7A8582)
private val Teal = Color(0xFF3A8F82)
private val DarkTeal = Color(0xFF2D796F)
private val White = Color.White

@Composable
fun HomeScreen(
    userName: String = "Ahmad Fauzi",
    onScanClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onStatisticsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        // =====================================================
        // CONTENT
        // =====================================================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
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
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Halo,",
                        color = TextMuted,
                        fontSize = 12.sp
                    )

                    Text(
                        text = "$userName 👋",
                        color = TextDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Siap belajar kosa kata hari ini?",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Teal),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.firstOrNull()?.uppercase() ?: "A",
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // =================================================
            // MAIN SCAN CARD
            // =================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                DarkTeal,
                                Teal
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
                        .align(Alignment.TopStart)
                ) {

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                Color.White.copy(alpha = 0.20f)
                            )
                            .padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            )
                    ) {
                        Text(
                            text = "FITUR UTAMA",
                            color = White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(13.dp))

                    Text(
                        text = "Scan Kosa Kata",
                        color = White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Kenali teks Arab dan lihat artinya\nsecara instan",
                        color = White.copy(alpha = 0.92f),
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Color.White.copy(alpha = 0.18f)
                            )
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Kamera",
                            tint = White,
                            modifier = Modifier.size(14.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = "Buka Kamera",
                            color = White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Decorative camera icon
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 25.dp)
                        .size(58.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = White.copy(alpha = 0.65f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // =================================================
            // FEATURE SHORTCUTS
            // =================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                FeatureShortcut(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.History,
                    title = "History",
                    subtitle = "Riwayat scan",
                    background = Color(0xFFE2E4E8),
                    iconColor = Color(0xFF25417F),
                    onClick = onHistoryClick
                )

                FeatureShortcut(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Quiz,
                    title = "Quiz",
                    subtitle = "Uji kemampuan",
                    background = Color(0xFFEADADA),
                    iconColor = Color(0xFF8D1D2C),
                    onClick = onQuizClick
                )

                FeatureShortcut(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.BarChart,
                    title = "Statistik",
                    subtitle = "Perkembangan",
                    background = Color(0xFFF0E5C8),
                    iconColor = Color(0xFF88651C),
                    onClick = onStatisticsClick
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // =================================================
            // LEARNING SUMMARY
            // =================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Ringkasan Belajar",
                    color = TextDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Lihat semua",
                    color = Teal,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(17.dp))
                    .background(White)
                    .padding(14.dp)
            ) {

                // =================================================
                // SUMMARY - HANYA 2 ITEM
                // STREAK SUDAH DIHAPUS
                // =================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {

                    SummaryItem(
                        modifier = Modifier.weight(1f),
                        value = "24",
                        label = "Kosa Kata",
                        subLabel = "dipelajari"
                    )

                    SummaryItem(
                        modifier = Modifier.weight(1f),
                        value = "3",
                        label = "Quiz",
                        subLabel = "diselesaikan"
                    )
                }

                Column(
                    modifier = Modifier.padding(top = 90.dp)
                ) {

                    // =================================================
                    // PROGRESS QUIZ
                    // =================================================
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Progress Quiz",
                            color = TextDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "3 / 10",
                            color = Teal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { 0.3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = Teal,
                        trackColor = Color(0xFFE9E7E1)
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "7 quiz tersisa minggu ini",
                        color = TextMuted,
                        fontSize = 9.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // =================================================
                    // AKTIVITAS MINGGUAN
                    // =================================================
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Aktivitas Mingguan",
                            color = TextDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "kata discan / hari",
                            color = TextMuted,
                            fontSize = 8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(9.dp))

                    WeeklyActivityChart()
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // =====================================================
        // BOTTOM NAVIGATION
        // =====================================================
        SiARABBottomBar(
            modifier = Modifier
                .align(Alignment.BottomCenter),

            selectedItem = "home",

            onHomeClick = {},

            onHistoryClick = onHistoryClick,

            onTakePhotoClick = onScanClick,

            onQuizClick = onQuizClick,

            onProfileClick = onProfileClick
        )
    }
}


// =============================================================
// FEATURE SHORTCUT
// =============================================================
@Composable
private fun FeatureShortcut(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    background: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(94.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .clickable {
                onClick()
            }
            .padding(10.dp)
    ) {

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    White.copy(alpha = 0.7f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = title,
            color = TextDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = subtitle,
            color = TextMuted,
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
    subLabel: String
) {
    Column(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Background)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = value,
            color = Teal,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            color = TextDark,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = subLabel,
            color = TextMuted,
            fontSize = 8.sp
        )
    }
}


// =============================================================
// WEEKLY ACTIVITY
// =============================================================
@Composable
private fun WeeklyActivityChart() {

    val values = listOf(
        0.35f,
        0.55f,
        0.18f,
        0.75f,
        0.95f,
        0.08f,
        0.2f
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
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {

        values.forEachIndexed { index, value ->

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height((58 * value + 10).dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (index == 4) {
                                Teal
                            } else {
                                Color(0xFFE8F0ED)
                            }
                        )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = labels[index],
                    color = TextMuted,
                    fontSize = 8.sp
                )
            }
        }
    }
}