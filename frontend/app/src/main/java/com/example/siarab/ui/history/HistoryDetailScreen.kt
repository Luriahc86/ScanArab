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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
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

// =============================================================
// COLORS
// =============================================================

private val DetailGreen = Color(0xFF3A8F82)
private val Background = Color(0xFFF7F5F1)
private val CardWhite = Color.White

private val TextDark = Color(0xFF24312F)
private val TextMuted = Color(0xFF7A8582)
private val DividerColor = Color(0xFFE9E5DE)


// =============================================================
// DETAIL HISTORY SCREEN
// =============================================================

@Composable
fun HistoryDetailScreen(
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // =================================================
            // HEADER
            // =================================================

            DetailHeader(
                arabic = arabic,
                transliteration = transliteration,
                translation = translation,
                onBackClick = onBackClick
            )

            // =================================================
            // CONTENT
            // =================================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = 90.dp
                    )
            ) {

                // -------------------------------------------------
                // DENGARKAN
                // -------------------------------------------------

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(CardWhite)
                        .clickable {
                            onListenClick()
                        }
                        .padding(horizontal = 12.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Dengarkan",
                        tint = TextDark,
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = "Dengarkan",
                        color = TextDark,
                        fontSize = 10.sp,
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
                    date = date
                )
            }
        }

        // =====================================================
        // BOTTOM NAVIGATION
        // =====================================================

        DetailBottomNavigation(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),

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
                .clip(RoundedCornerShape(9.dp))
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
    date: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(CardWhite)
            .padding(
                start = 13.dp,
                end = 13.dp,
                top = 13.dp,
                bottom = 10.dp
            )
    ) {

        Text(
            text = "Informasi",
            color = TextDark,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        DetailDivider()

        DetailRow(
            label = "Transliterasi",
            value = transliteration
        )

        DetailDivider()

        DetailRow(
            label = "Arti",
            value = translation
        )

        DetailDivider()

        DetailRow(
            label = "Tanggal Scan",
            value = date
        )
    }
}


// =============================================================
// DETAIL ROW
// =============================================================

@Composable
private fun DetailRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = label,
            color = Color(0xFF7D8F9E),
            fontSize = 9.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            color = TextDark,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


// =============================================================
// DIVIDER
// =============================================================

@Composable
private fun DetailDivider() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerColor)
    )
}


// =============================================================
// BOTTOM NAVIGATION
// =============================================================

@Composable
private fun DetailBottomNavigation(
    modifier: Modifier,

    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(
                horizontal = 12.dp,
                vertical = 7.dp
            ),

        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {

        DetailBottomItem(
            icon = Icons.Default.Home,
            label = "Beranda",
            selected = false,
            onClick = onHomeClick
        )

        DetailBottomItem(
            icon = Icons.Default.History,
            label = "History",
            selected = true,
            onClick = onHistoryClick
        )

        // =====================================================
        // FLOATING AMBIL FOTO
        // =====================================================

        Box(
            modifier = Modifier
                .size(
                    width = 64.dp,
                    height = 76.dp
                ),

            contentAlignment = Alignment.BottomCenter
        ) {

            Box(
                modifier = Modifier
                    .offset(y = (-14).dp)
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(DetailGreen)
                    .clickable {
                        onTakePhotoClick()
                    },

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Ambil Foto",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "Ambil Foto",
                color = DetailGreen,
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        DetailBottomItem(
            icon = Icons.Default.Quiz,
            label = "Quiz",
            selected = false,
            onClick = onQuizClick
        )

        DetailBottomItem(
            icon = Icons.Default.Person,
            label = "Profil",
            selected = false,
            onClick = onProfileClick
        )
    }
}


// =============================================================
// BOTTOM ITEM
// =============================================================

@Composable
private fun DetailBottomItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .clickable {
                onClick()
            }
            .padding(horizontal = 8.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) {
                DetailGreen
            } else {
                TextMuted
            },
            modifier = Modifier.size(18.dp)
        )

        Spacer(
            modifier = Modifier.height(3.dp)
        )

        Text(
            text = label,
            color = if (selected) {
                DetailGreen
            } else {
                TextMuted
            },
            fontSize = 8.sp,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}