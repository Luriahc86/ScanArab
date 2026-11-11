package com.example.siarab.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.theme.Baloo2


// =============================================================
// HELP SCREEN
// =============================================================

@Composable
fun HelpScreen(
    darkTheme: Boolean,

    onBackClick: () -> Unit,

    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    var searchQuery by remember {
        mutableStateOf("")
    }

    // =========================================================
    // THEME
    // =========================================================

    val backgroundColor =
        if (darkTheme) {
            Color(0xFF17152E)
        } else {
            Color(0xFFFFF6DF)
        }

    val surfaceColor =
        if (darkTheme) {
            Color(0xFF221F42)
        } else {
            Color.White
        }

    val primaryTextColor =
        if (darkTheme) {
            Color(0xFFF7F4FF)
        } else {
            Color(0xFF2B2560)
        }

    val secondaryTextColor =
        if (darkTheme) {
            Color(0xFFABA5D3)
        } else {
            Color(0xFF6E6897)
        }

    val borderColor =
        if (darkTheme) {
            Color(0xFF3B366A)
        } else {
            Color(0xFFF0E3C2)
        }

    val searchBackground =
        if (darkTheme) {
            Color(0xFF2D2956)
        } else {
            Color.White.copy(alpha = 0.22f)
        }

    val green = Color(0xFF2F8FF0)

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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(green)
                .padding(
                    horizontal = 18.dp,
                    vertical = 14.dp
                )
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                // -------------------------------------------------
                // BACK BUTTON
                // -------------------------------------------------

                Box(
                    modifier = Modifier
                        .size(34.dp)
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
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column {

                    Text(
                        fontFamily = Baloo2,
                        text = "Bantuan & FAQ",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Temukan jawaban untuk pertanyaanmu",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // -------------------------------------------------
            // SEARCH
            // -------------------------------------------------

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(39.dp)
                    .clip(
                        RoundedCornerShape(11.dp)
                    )
                    .background(searchBackground)
                    .padding(horizontal = 11.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari",
                    tint = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                androidx.compose.foundation.text.BasicTextField(
                    value = searchQuery,

                    onValueChange = {
                        searchQuery = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color.White,
                        fontSize = 12.sp
                    ),

                    decorationBox = { innerTextField ->

                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cari pertanyaan...",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 12.sp
                            )
                        }

                        innerTextField()
                    }
                )
            }
        }

        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 18.dp,
                    vertical = 14.dp
                )
        ) {

            // =================================================
            // PENGGUNAAN UMUM
            // =================================================

            CategoryTitle(
                text = "PENGGUNAAN UMUM",
                color = secondaryTextColor
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            FAQGroup(
                background = surfaceColor
            ) {

                FAQItem(
                    question = "Bagaimana cara memindai teks Arab?",

                    answer = "Buka menu Scan, arahkan kamera ke tulisan Arab, lalu tempatkan tulisan di dalam kotak scan. Ambil foto, periksa pratinjaunya, dan tekan Gunakan Foto. Pastikan tulisan terlihat jelas dan tidak buram.",

                    initiallyExpanded = true,

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )

                FAQItem(
                    question = "Apakah bisa digunakan tanpa internet?",

                    answer = "Fitur yang memerlukan server, seperti scan dan terjemahan, membutuhkan koneksi internet. Pastikan perangkat terhubung.",

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )

                FAQItem(
                    question = "Bagaimana cara menyimpan hasil scan?",

                    answer = "Saat kamu masuk ke akun, hasil scan yang berhasil diproses akan disimpan otomatis ke Riwayat. Buka menu Riwayat untuk melihatnya kembali.",

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )
            }

            Spacer(
                modifier = Modifier.height(13.dp)
            )

            // =================================================
            // AKUN & DATA
            // =================================================

            CategoryTitle(
                text = "AKUN & DATA",
                color = secondaryTextColor
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            FAQGroup(
                background = surfaceColor
            ) {

                FAQItem(
                    question = "Apakah data belajar saya aman?",

                    answer = "Akses akun dilindungi dengan password. Password disimpan dalam bentuk hash dan komunikasi aplikasi dengan server menggunakan HTTPS. Jangan bagikan password akunmu kepada orang lain.",

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )
            }

            Spacer(
                modifier = Modifier.height(13.dp)
            )

            // =================================================
            // TEKNIS
            // =================================================

            CategoryTitle(
                text = "TEKNIS",
                color = secondaryTextColor
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            FAQGroup(
                background = surfaceColor
            ) {

                FAQItem(
                    question = "Mengapa AR tidak berfungsi di perangkat saya?",

                    answer = "Saat ini fitur yang tersedia adalah pemindaian teks Arab melalui kamera dan pengenalan teks oleh server. Jika pemindaian tidak berjalan, periksa izin kamera, koneksi internet, dan pastikan tulisan terlihat jelas.",

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )

            }

            Spacer(
                modifier = Modifier.height(13.dp)
            )

        }

        // =====================================================
        // GLOBAL BOTTOM BAR
        // =====================================================

        SiARABBottomBar(
            modifier = Modifier.fillMaxWidth(),

            selectedItem = "profile",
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
// CATEGORY TITLE
// =============================================================

@Composable
private fun CategoryTitle(
    text: String,
    color: Color
) {

    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,

        modifier = Modifier.padding(
            start = 3.dp
        )
    )
}


// =============================================================
// FAQ GROUP
// =============================================================

@Composable
private fun FAQGroup(
    background: Color,
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(12.dp)
            )
            .background(background),

        content = content
    )
}


// =============================================================
// FAQ ITEM
// =============================================================

@Composable
private fun FAQItem(
    question: String,
    answer: String? = null,

    initiallyExpanded: Boolean = false,

    primaryText: Color,
    secondaryText: Color,
    border: Color
) {

    var expanded by remember {
        mutableStateOf(initiallyExpanded)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                }
                .padding(
                    horizontal = 14.dp,
                    vertical = 12.dp
                ),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = question,
                color = primaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,

                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector =
                    if (expanded) {
                        Icons.Rounded.KeyboardArrowUp
                    } else {
                        Icons.Rounded.KeyboardArrowDown
                    },

                contentDescription =
                    if (expanded) {
                        "Tutup"
                    } else {
                        "Buka"
                    },

                tint = secondaryText,
                modifier = Modifier.size(17.dp)
            )
        }

        if (expanded && answer != null) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(border)
            )

            Text(
                text = answer,
                color = secondaryText,
                fontSize = 12.sp,
                lineHeight = 17.sp,

                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 9.dp
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(border)
        )
    }
}
