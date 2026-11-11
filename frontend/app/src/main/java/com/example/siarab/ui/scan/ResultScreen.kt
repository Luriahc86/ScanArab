package com.example.siarab.ui.scan

import com.example.siarab.ui.theme.ScanArabTheme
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.BalooBhaijaan2

private val Background = Color(0xFFFFF6DF)
private val Teal = Color(0xFF2F8FF0)
private val DarkTeal = Color(0xFF1F6FD0)
private val TextDark = Color(0xFF2B2560)
private val TextMuted = Color(0xFF6E6897)
private val Border = Color(0xFFF0E3C2)
private val SoftGold = Color(0xFFFFF0BF)
private val Gold = Color(0xFFA07A00)
private val White = Color.White

@Composable
fun ResultScreen(
    darkTheme: Boolean = false,
    isMock: Boolean = false,
    arabic: String = "",
    transliteration: String = "",
    translation: String = "",
    // 0 - 100
    confidencePercent: Int = 0,
    // POST /recognize otomatis menyimpan ke riwayat kalau user login.
    savedToHistory: Boolean = false,
    guestMode: Boolean = false,

    onBackClick: () -> Unit = {},
    onListenClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onScanAgainClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val colors = ScanArabTheme.colors
    val Background = colors.background
    val TextDark = colors.textPrimary
    val TextMuted = colors.textSecondary
    val Gold = colors.textPrimary
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        // =========================================================
        // HEADER
        // =========================================================
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 214.dp)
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
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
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
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 76.dp, bottom = 23.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Arabic
                Text(
                    fontFamily = BalooBhaijaan2,
                    text = arabic,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    color = White,
                    fontSize = 42.sp,
                    lineHeight = 56.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(1.dp)
                )

                // Transliteration
                Text(
                    text = transliteration,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    color = White.copy(alpha = 0.80f),
                    fontSize = 13.sp
                )

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                // Translation
                Text(
                    fontFamily = Baloo2,
                    text = translation,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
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
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(14.dp))
            if (isMock) Text("Hasil contoh (OCR mock). Ini bukan hasil pengenalan OCR asli.", color = colors.coral, modifier = Modifier.padding(bottom = 12.dp))

            // -------------------------
            // CONFIDENCE CARD
            // -------------------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(colors.surface)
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
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "$confidencePercent%",
                            color = Teal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    LinearProgressIndicator(
                        progress = { confidencePercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = Color(0xFF1FAF6B),
                        trackColor = Color(0xFFF0E3C2)
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Text(
                        text = when {
                            confidencePercent >= 80 -> "Pengenalan berhasil dengan baik"
                            confidencePercent >= 50 -> "Hasil cukup yakin, cek kembali tulisannya"
                            else -> "Kurang yakin, coba foto lebih dekat dan terang"
                        },
                        color = TextMuted,
                        fontSize = 11.sp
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
                    .background(colors.surface)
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
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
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
                        fontSize = 13.sp,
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
                    .clickable(enabled = savedToHistory) {
                        onSaveClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = "Simpan",
                        tint = Gold,
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(
                        modifier = Modifier.size(7.dp)
                    )

                    Text(
                        text = if (savedToHistory) {
                            "Tersimpan · Lihat di Riwayat"
                        } else {
                            "Tidak tersimpan ke riwayat"
                        },
                        color = Gold,
                        fontSize = 13.sp,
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        }
        // =========================================================
        // BOTTOM NAVIGATION
        // =========================================================
        if (!guestMode) SiARABBottomBar(
            darkTheme = darkTheme,
            selectedItem = "",
            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onScanAgainClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}

@Composable
private fun SiarabSaveBackground(): Color {
    return ScanArabTheme.colors.surfaceVariant
}
