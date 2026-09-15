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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.CameraAlt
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

private val QuizGreen = Color(0xFF3A8F82)
private val QuizDarkGreen = Color(0xFF2D796F)
private val Background = Color(0xFFF7F5F1)
private val TextPrimary = Color(0xFF24312F)
private val TextSecondary = Color(0xFF7A8582)
private val CardBorder = Color(0xFFE1DDD6)
private val SoftGreen = Color(0xFFE5F1ED)
private val SoftYellow = Color(0xFFF5ECD7)
private val ProgressBackground = Color(0xFFDCD8D1)

@Composable
fun QuizScreen(
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onTakePhotoClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onMultipleChoiceClick: () -> Unit = {},
    onMatchingClick: () -> Unit = {}
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {

            // =========================
            // HEADER
            // =========================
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

            // =========================
            // CONTENT
            // =========================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 18.dp,
                        vertical = 18.dp
                    )
            ) {

                // =========================
                // PILIHAN GANDA
                // =========================
                QuizTypeCard(
                    icon = Icons.Default.HelpOutline,
                    iconBackground = SoftGreen,
                    iconTint = QuizGreen,
                    title = "Pilihan Ganda",
                    description = "Uji pemahaman arti kosa kata dari 10\nsoal",
                    firstInfo = "10 Soal",
                    secondInfo = "~5 menit",
                    secondInfoBackground = SoftYellow,
                    onClick = onMultipleChoiceClick
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================
                // MATCHING
                // =========================
                QuizTypeCard(
                    icon = Icons.Default.GridView,
                    iconBackground = SoftYellow,
                    iconTint = Color(0xFFD0A74D),
                    title = "Matching Kata",
                    description = "Cocokkan kata Arab dengan gambar\nyang tepat",
                    firstInfo = "4 Pasang",
                    firstInfoBackground = SoftYellow,
                    secondInfo = "~3 menit",
                    secondInfoBackground = SoftGreen,
                    onClick = onMatchingClick
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // =========================
                // PERFORMA TERAKHIR
                // =========================
                Text(
                    text = "Performa Terakhir",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(
                        start = 4.dp,
                        bottom = 8.dp
                    )
                )

                PerformanceCard()
            }
        }

        // =========================
        // BOTTOM NAVIGATION
        // =========================
        SiARABBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            selectedItem = "quiz",
            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onTakePhotoClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}

// =====================================================
// QUIZ TYPE CARD
// =====================================================

@Composable
private fun QuizTypeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBackground: Color,
    iconTint: Color,
    title: String,
    description: String,
    firstInfo: String,
    secondInfo: String,
    firstInfoBackground: Color = SoftGreen,
    secondInfoBackground: Color = SoftGreen,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // ICON
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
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

        // TEXT
        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = description,
                color = TextSecondary,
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
                    background = firstInfoBackground
                )

                InfoChip(
                    text = secondInfo,
                    background = secondInfoBackground
                )
            }
        }

        // ARROW
        Icon(
            imageVector = Icons.Default.ArrowForwardIos,
            contentDescription = null,
            tint = Color(0xFFD2D0CB),
            modifier = Modifier.size(13.dp)
        )
    }
}

// =====================================================
// INFO CHIP
// =====================================================

@Composable
private fun InfoChip(
    text: String,
    background: Color
) {

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .padding(
                horizontal = 9.dp,
                vertical = 5.dp
            )
    ) {
        Text(
            text = text,
            color = QuizGreen,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// =====================================================
// PERFORMANCE CARD
// =====================================================

@Composable
private fun PerformanceCard() {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        PerformanceItem(
            modifier = Modifier.weight(1f),
            title = "Pilihan Ganda",
            score = "7/10",
            progress = 0.7f
        )

        PerformanceItem(
            modifier = Modifier.weight(1f),
            title = "Matching",
            score = "4/4",
            progress = 1f
        )
    }
}

// =====================================================
// PERFORMANCE ITEM
// =====================================================

@Composable
private fun PerformanceItem(
    modifier: Modifier,
    title: String,
    score: String,
    progress: Float
) {

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF7F4EE))
            .padding(
                horizontal = 9.dp,
                vertical = 8.dp
            )
    ) {

        Text(
            text = title,
            color = TextSecondary,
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ProgressBackground)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(QuizGreen)
            )
        }
    }
}