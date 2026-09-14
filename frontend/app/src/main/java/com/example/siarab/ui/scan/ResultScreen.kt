package com.example.siarab.ui.scan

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFFF7F5F1)
private val Teal = Color(0xFF3A8F82)
private val DarkTeal = Color(0xFF2D796F)
private val TextDark = Color(0xFF24312F)
private val TextMuted = Color(0xFF7A8582)
private val Border = Color(0xFFDED9D1)
private val SoftGold = Color(0xFFF2E8C9)
private val Gold = Color(0xFFD3A450)
private val White = Color.White

@Composable
fun ResultScreen(
    onBackClick: () -> Unit = {},
    onListenClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onScanAgainClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        // =========================================================
        // HEADER
        // =========================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(214.dp)
                .background(
                    color = Teal
                )
        ) {

            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(
                        start = 14.dp,
                        top = 28.dp
                    )
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Color.White.copy(alpha = 0.18f)
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = White
                )
            }

            Text(
                text = "Hasil Scan",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 39.dp),
                color = White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 23.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Arabic
                Text(
                    text = "كِتَابٌ",
                    color = White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(1.dp)
                )

                // Transliteration
                Text(
                    text = "Kitabun",
                    color = White.copy(alpha = 0.80f),
                    fontSize = 11.sp
                )

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                // Translation
                Text(
                    text = "Buku",
                    color = White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // =========================================================
        // CONTENT
        // =========================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(14.dp))

            // -------------------------
            // CONFIDENCE CARD
            // -------------------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(White)
                    .padding(
                        horizontal = 14.dp,
                        vertical = 12.dp
                    )
            ) {

                Column {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tingkat Keyakinan",
                            color = TextMuted,
                            fontSize = 10.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "92%",
                            color = Teal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    LinearProgressIndicator(
                        progress = { 0.92f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = Color(0xFF53B88D),
                        trackColor = Color(0xFFE8ECE9)
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Text(
                        text = "Pengenalan berhasil dengan baik",
                        color = TextMuted,
                        fontSize = 8.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(11.dp)
            )

            // -------------------------
            // LISTEN BUTTON
            // -------------------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(43.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(White)
                    .clickable {
                        onListenClick()
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Dengarkan",
                        tint = TextDark,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(
                        modifier = Modifier.size(8.dp)
                    )

                    Text(
                        text = "Dengarkan",
                        color = TextDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(11.dp)
            )

            // -------------------------
            // SAVE BUTTON
            // -------------------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(43.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SiarabSaveBackground())
                    .clickable {
                        onSaveClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Simpan",
                        tint = Gold,
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(
                        modifier = Modifier.size(7.dp)
                    )

                    Text(
                        text = "Simpan",
                        color = Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(11.dp)
            )

            // -------------------------
            // SCAN AGAIN
            // -------------------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(43.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Background)
                    .clickable {
                        onScanAgainClick()
                    }
                    .then(
                        Modifier
                            .padding(0.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Scan Ulang",
                    color = Teal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // =========================================================
        // BOTTOM NAVIGATION
        // =========================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(White)
                .padding(
                    horizontal = 10.dp,
                    vertical = 7.dp
                ),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            ResultNavItem(
                icon = Icons.Default.Home,
                label = "Beranda",
                onClick = onHomeClick
            )

            ResultNavItem(
                icon = Icons.Default.History,
                label = "History",
                onClick = onHistoryClick
            )

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Teal)
                    .clickable {
                        onScanAgainClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Scan",
                    tint = White,
                    modifier = Modifier.size(23.dp)
                )
            }

            ResultNavItem(
                icon = Icons.Default.Quiz,
                label = "Quiz",
                onClick = onQuizClick
            )

            ResultNavItem(
                icon = Icons.Default.Person,
                label = "Profil",
                onClick = onProfileClick
            )
        }
    }
}

@Composable
private fun ResultNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable {
                onClick()
            }
            .padding(horizontal = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF71807B),
            modifier = Modifier.size(18.dp)
        )

        Spacer(
            modifier = Modifier.height(3.dp)
        )

        Text(
            text = label,
            color = Color(0xFF71807B),
            fontSize = 8.sp
        )
    }
}

@Composable
private fun SiarabSaveBackground(): Color {
    return SoftGold
}