package com.example.siarab.ui.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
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

private val Background = Color(0xFFF7F5F1)
private val Teal = Color(0xFF3A8F82)
private val DarkTeal = Color(0xFF24756C)
private val TextPrimary = Color(0xFF24312F)
private val TextSecondary = Color(0xFF7A8582)
private val Border = Color(0xFFE0DCD5)
private val White = Color.White

@Composable
fun StatisticsScreen(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        // =========================
        // HEADER
        // =========================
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

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Statistik Pembelajaran",
                        color = White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Minggu ini · Sep 2026",
                        color = White.copy(alpha = 0.78f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // =========================
        // CONTENT
        // =========================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.Top
        ) {

            // =========================
            // STATISTIC CARDS
            // =========================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = "36",
                    title = "Kosa Kata",
                    subtitle = "dipelajari",
                    numberColor = Teal,
                    badgeBackground = Color(0xFFEAF5F2)
                )

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = "52",
                    title = "Total Scan",
                    subtitle = "dilakukan",
                    numberColor = Color(0xFF253B78),
                    badgeBackground = Color(0xFFE9ECF5)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = "8",
                    title = "Quiz",
                    subtitle = "diselesaikan",
                    numberColor = Color(0xFFA20F24),
                    badgeBackground = Color(0xFFF4E5E8)
                )

                StatisticCard(
                    modifier = Modifier.weight(1f),
                    number = "76%",
                    title = "Rata-rata",
                    subtitle = "skor quiz",
                    numberColor = Color(0xFF8A6500),
                    badgeBackground = Color(0xFFF5EEDB)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // =========================
            // AKTIVITAS MINGGUAN
            // =========================
            WeeklyActivityCard()
        }

        // =========================
        // BOTTOM NAVIGATION
        // =========================
        SiARABBottomBar(
            selectedItem = "home",
            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onTakePhotoClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}

// =====================================================
// STATISTIC CARD
// =====================================================

@Composable
private fun StatisticCard(
    modifier: Modifier,
    number: String,
    title: String,
    subtitle: String,
    numberColor: Color,
    badgeBackground: Color
) {
    Column(
        modifier = modifier
            .height(127.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(White)
            .border(
                width = 1.dp,
                color = Border,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(15.dp)
    ) {

        Box(
            modifier = Modifier
                .size(33.dp)
                .clip(RoundedCornerShape(9.dp))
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

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = number,
            color = numberColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = title,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = subtitle,
            color = TextSecondary,
            fontSize = 9.sp
        )
    }
}

// =====================================================
// WEEKLY ACTIVITY
// =====================================================

@Composable
private fun WeeklyActivityCard() {

    val days = listOf(
        "Sen" to 4,
        "Sel" to 7,
        "Rab" to 3,
        "Kam" to 9,
        "Jum" to 5,
        "Sab" to 2,
        "Min" to 6
    )

    val maxValue = 9
    val maxBarHeight = 50.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(White)
            .border(
                width = 1.dp,
                color = Border,
                shape = RoundedCornerShape(15.dp)
            )
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp
            )
    ) {

        // ==============================
        // HEADER
        // ==============================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Aktivitas Mingguan",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "jumlah scan / hari",
                color = TextSecondary,
                fontSize = 9.sp
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        // ==============================
        // GRAFIK
        // ==============================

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

                    // ANGKA
                    Text(
                        text = value.toString(),
                        color = if (value == maxValue) {
                            Teal
                        } else {
                            TextSecondary
                        },
                        fontSize = 8.sp,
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

                    // AREA BATANG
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
                                            (value.toFloat() / maxValue.toFloat())
                                )
                                .clip(
                                    RoundedCornerShape(6.dp)
                                )
                                .background(
                                    if (value == maxValue) {
                                        Teal
                                    } else {
                                        Color(0xFFE6F1EE)
                                    }
                                )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    // HARI
                    Text(
                        text = day,
                        color = if (value == maxValue) {
                            Teal
                        } else {
                            TextSecondary
                        },
                        fontSize = 8.sp,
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

        // ==============================
        // TOTAL MINGGU
        // ==============================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Background)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Total minggu ini",
                color = TextSecondary,
                fontSize = 10.sp
            )

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "36 kata",
                color = Teal,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}