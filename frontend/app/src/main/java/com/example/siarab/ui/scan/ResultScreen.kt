package com.example.siarab.ui.scan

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.theme.SiarabDarkBackground
import com.example.siarab.ui.theme.SiarabDarkBorder
import com.example.siarab.ui.theme.SiarabDarkSecondaryText
import com.example.siarab.ui.theme.SiarabDarkSurface
import com.example.siarab.ui.theme.SiarabDarkText
import com.example.siarab.ui.theme.SiarabLightBackground
import com.example.siarab.ui.theme.SiarabLightBorder
import com.example.siarab.ui.theme.SiarabLightSecondaryText
import com.example.siarab.ui.theme.SiarabLightSurface
import com.example.siarab.ui.theme.SiarabLightText
import com.example.siarab.ui.theme.SiarabTeal

private val Gold = Color(0xFFD3A450)

@Composable
fun ResultScreen(
    darkTheme: Boolean = false,

    // Data hasil scan. Sementara masih contoh,
    // nanti diisi dari respons backend /recognize.
    arabic: String = "كِتَابٌ",
    transliteration: String = "Kitābun",
    translation: String = "Buku",
    confidence: Float = 0.92f,

    onBackClick: () -> Unit = {},
    onListenClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onScanAgainClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    val background =
        if (darkTheme) SiarabDarkBackground else SiarabLightBackground

    val surface =
        if (darkTheme) SiarabDarkSurface else SiarabLightSurface

    val border =
        if (darkTheme) SiarabDarkBorder else SiarabLightBorder

    val textPrimary =
        if (darkTheme) SiarabDarkText else SiarabLightText

    val textSecondary =
        if (darkTheme) SiarabDarkSecondaryText else SiarabLightSecondaryText

    val saveBackground =
        if (darkTheme) Color(0xFF3A3424) else Color(0xFFF2E8C9)

    val confidencePercent = (confidence * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        // =========================================================
        // HEADER
        // =========================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SiarabTeal)
                .padding(bottom = 24.dp)
        ) {

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 8.dp,
                            vertical = 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "Hasil Scan",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = arabic,
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = transliteration,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = translation,
                    color = Color.White,
                    fontSize = 24.sp,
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // -------------------------
            // TINGKAT KEYAKINAN
            // -------------------------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(surface)
                    .border(1.dp, border, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tingkat Keyakinan",
                        color = textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "$confidencePercent%",
                        color = SiarabTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { confidence },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = SiarabTeal,
                    trackColor = border
                )
            }

            // -------------------------
            // TOMBOL AKSI
            // -------------------------
            ResultActionButton(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                label = "Dengarkan",
                background = surface,
                contentColor = textPrimary,
                borderColor = border,
                onClick = onListenClick
            )

            ResultActionButton(
                icon = Icons.Default.Save,
                label = "Simpan",
                background = saveBackground,
                contentColor = Gold,
                borderColor = null,
                onClick = onSaveClick
            )

            ResultActionButton(
                icon = null,
                label = "Scan Ulang",
                background = Color.Transparent,
                contentColor = SiarabTeal,
                borderColor = SiarabTeal,
                onClick = onScanAgainClick
            )
        }

        // =========================================================
        // BOTTOM NAVIGATION (sama dengan layar lain)
        // =========================================================
        SiARABBottomBar(
            selectedItem = "",
            darkTheme = darkTheme,
            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onScanAgainClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}

@Composable
private fun ResultActionButton(
    icon: ImageVector?,
    label: String,
    background: Color,
    contentColor: Color,
    borderColor: Color?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(background)
            .then(
                if (borderColor != null) {
                    Modifier.border(1.dp, borderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
            text = label,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
