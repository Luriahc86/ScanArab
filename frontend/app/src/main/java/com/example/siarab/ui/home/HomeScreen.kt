package com.example.siarab.ui.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.BrandConfetti
import com.example.siarab.ui.components.ScanArabMark
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.model.DailyQuizTarget
import com.example.siarab.ui.model.DayCount
import com.example.siarab.ui.model.LearningSummary
import com.example.siarab.ui.model.chartMax
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.DarkScanArabColors
import com.example.siarab.ui.theme.LightScanArabColors
import com.example.siarab.ui.theme.NightInk
import com.example.siarab.ui.theme.ScanArabColors
import com.example.siarab.ui.theme.SkyBlue
import com.example.siarab.ui.theme.SunnyYellow

@Composable
fun HomeScreen(
    darkTheme: Boolean,
    userName: String = "",
    // Data dari GET /stats/me + /quiz/summary; dimuat oleh AppNavigation.
    summary: LearningSummary = LearningSummary.Empty,
    onScanClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onStatisticsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    val colors =
        if (darkTheme) DarkScanArabColors else LightScanArabColors

    // HP layar sempit (< 360dp): ukuran elemen sedikit diperkecil
    val compact = LocalConfiguration.current.screenWidthDp < 360

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {

        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    // tinggi bottom bar + jarak
                    bottom = 112.dp
                )
        ) {

            HomeHeader(
                userName = userName,
                colors = colors,
                onProfileClick = onProfileClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            ScanHeroCard(
                compact = compact,
                onScanClick = onScanClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            // =================================================
            // FEATURE SHORTCUTS
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                FeatureShortcut(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.History,
                    title = "Riwayat",
                    subtitle = "Kata discan",
                    accent = colors.sky,
                    accentSoft = colors.skySoft,
                    colors = colors,
                    compact = compact,
                    onClick = onHistoryClick
                )

                FeatureShortcut(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Quiz,
                    title = "Quiz",
                    subtitle = "Latihan",
                    accent = colors.coral,
                    accentSoft = colors.coralSoft,
                    colors = colors,
                    compact = compact,
                    onClick = onQuizClick
                )

                FeatureShortcut(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Insights,
                    title = "Statistik",
                    subtitle = "Progres",
                    accent = colors.grape,
                    accentSoft = colors.grapeSoft,
                    colors = colors,
                    compact = compact,
                    onClick = onStatisticsClick
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // =================================================
            // LEARNING SUMMARY
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Ringkasan Belajar",
                    color = colors.textPrimary,
                    fontFamily = Baloo2,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Lihat semua",
                    color = colors.primary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = onStatisticsClick
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LearningSummaryCard(
                summary = summary,
                colors = colors
            )
        }

        // =====================================================
        // BOTTOM NAVIGATION
        // =====================================================

        SiARABBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            selectedItem = "home",
            darkTheme = darkTheme,
            onHomeClick = {},
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onScanClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}


// =============================================================
// HEADER
// =============================================================

@Composable
private fun HomeHeader(
    userName: String,
    colors: ScanArabColors,
    onProfileClick: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(modifier = Modifier.weight(1f)) {

            Text(
                text = "Ahlan wa sahlan,",
                color = colors.textSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = userName,
                color = colors.textPrimary,
                fontFamily = Baloo2,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Avatar: inisial di atas kuning, seperti ikon brand
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SunnyYellow)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Buka profil",
                    onClick = onProfileClick
                ),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = userName.firstOrNull()?.uppercase() ?: "A",
                color = NightInk,
                fontFamily = Baloo2,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        }
    }
}


// =============================================================
// SCAN HERO
// =============================================================

@Composable
private fun ScanHeroCard(
    compact: Boolean,
    onScanClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(SkyBlue)
            .clickable(
                role = Role.Button,
                onClickLabel = "Buka kamera scan",
                onClick = onScanClick
            )
    ) {

        BrandConfetti(
            modifier = Modifier.matchParentSize(),
            rightSideOnly = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = "Scan Kosa Kata",
                    color = Color.White,
                    fontFamily = Baloo2,
                    fontSize = if (compact) 21.sp else 24.sp,
                    lineHeight = if (compact) 25.sp else 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Arahkan kamera ke teks Arab dan lihat artinya langsung.",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SunnyYellow)
                        .padding(
                            start = 14.dp,
                            end = 16.dp,
                            top = 10.dp,
                            bottom = 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = NightInk,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Mulai Scan",
                        color = NightInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            ScanArabMark(size = if (compact) 64.dp else 88.dp)
        }
    }
}


// =============================================================
// FEATURE SHORTCUT
// =============================================================

@Composable
private fun FeatureShortcut(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    accentSoft: Color,
    colors: ScanArabColors,
    compact: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(if (compact) 10.dp else 12.dp)
    ) {

        Box(
            modifier = Modifier
                .size(if (compact) 36.dp else 40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(accentSoft),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = if (compact) 14.sp else 15.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = subtitle,
            color = colors.textSecondary,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}


// =============================================================
// LEARNING SUMMARY
// =============================================================

@Composable
private fun LearningSummaryCard(
    summary: LearningSummary,
    colors: ScanArabColors
) {

    val quizToday = summary.quizToday
    val remaining = (DailyQuizTarget - quizToday).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            SummaryItem(
                modifier = Modifier.weight(1f),
                value = summary.uniqueWords.toString(),
                label = "Kosa kata dipelajari",
                accent = colors.leaf,
                background = colors.leafSoft,
                colors = colors
            )

            SummaryItem(
                modifier = Modifier.weight(1f),
                value = summary.quizAnswered.toString(),
                label = "Soal quiz dijawab",
                accent = colors.coral,
                background = colors.coralSoft,
                colors = colors
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // =================================================
        // PROGRESS QUIZ
        // =================================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Target quiz hari ini",
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "$quizToday / $DailyQuizTarget",
                color = colors.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { (quizToday.toFloat() / DailyQuizTarget).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = colors.primary,
            trackColor = colors.primarySoft,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (remaining == 0) {
                "Target hari ini tercapai!"
            } else {
                "$remaining soal lagi untuk mencapai target"
            },
            color = colors.textSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // =================================================
        // AKTIVITAS MINGGUAN
        // =================================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Aktivitas mingguan",
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "scan / hari",
                color = colors.textSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        WeeklyActivityChart(
            days = summary.week,
            colors = colors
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
    accent: Color,
    background: Color,
    colors: ScanArabColors
) {

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {

        Text(
            text = value,
            color = accent,
            fontFamily = Baloo2,
            fontSize = 30.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// =============================================================
// WEEKLY ACTIVITY
// =============================================================

@Composable
private fun WeeklyActivityChart(
    days: List<DayCount>,
    colors: ScanArabColors
) {

    val values = days.map { it.count }
    val labels = days.map { it.label }
    // Minimal 1 supaya minggu tanpa scan tidak membagi dengan nol (NaN -> crash).
    val max = days.chartMax()
    val todayIndex = days.indexOfFirst { it.isToday }

    // Batang memakai weight sehingga lebarnya mengikuti kartu,
    // tetap proporsional dari HP kecil sampai tablet.
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {

        values.forEachIndexed { index, value ->

            val isToday = index == todayIndex

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = value.toString(),
                    color =
                        if (isToday) colors.primary
                        else colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(
                                (value.toFloat() / max).coerceAtLeast(0.08f)
                            )
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isToday) colors.primary
                                else colors.primarySoft
                            )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = labels[index],
                    color =
                        if (isToday) colors.textPrimary
                        else colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight =
                        if (isToday) FontWeight.ExtraBold
                        else FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}
