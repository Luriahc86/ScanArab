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
import androidx.compose.material.icons.rounded.MailOutline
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
    onProfileClick: () -> Unit,

    onContactClick: () -> Unit = {}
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

    val contactBackground =
        if (darkTheme) {
            Color(0xFF1D2F5E)
        } else {
            Color(0xFFE4F0FD)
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
                    .height(48.dp)
                    .clip(
                        RoundedCornerShape(12.dp)
                    )
                    .background(searchBackground)
                    .padding(horizontal = 12.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari",
                    tint = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp)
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
                        fontSize = 13.sp
                    ),

                    decorationBox = { innerTextField ->
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Cari pertanyaan...",
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 13.sp
                                )
                            }

                            innerTextField()
                        }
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

                    answer =
                        "Buka menu Scan, arahkan kamera ke teks Arab, " +
                                "lalu tekan tombol capture. Pastikan teks " +
                                "cukup terang dan terlihat jelas di dalam " +
                                "bingkai scan.",

                    initiallyExpanded = true,

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )

                FAQItem(
                    question = "Apakah bisa digunakan tanpa internet?",

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )

                FAQItem(
                    question = "Bagaimana cara menyimpan hasil scan?",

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
                    question = "Bagaimana cara mengubah foto profil?",

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )

                FAQItem(
                    question = "Apakah data belajar saya aman?",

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

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )

                FAQItem(
                    question = "Bagaimana cara melaporkan bug?",

                    primaryText = primaryTextColor,
                    secondaryText = secondaryTextColor,
                    border = borderColor
                )
            }

            Spacer(
                modifier = Modifier.height(13.dp)
            )

            // =================================================
            // CONTACT SUPPORT
            // =================================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(12.dp)
                    )
                    .background(contactBackground)
                    .padding(
                        horizontal = 16.dp,
                        vertical = 14.dp
                    ),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(
                            RoundedCornerShape(9.dp)
                        )
                        .background(green),

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Rounded.MailOutline,
                        contentDescription = "Hubungi support",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.width(11.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Masih ada pertanyaan?",
                        color = primaryTextColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Hubungi tim support kami",
                        color = secondaryTextColor,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(9.dp)
                        )
                        .background(green)
                        .clickable {
                            onContactClick()
                        }
                        .padding(
                            horizontal = 13.dp,
                            vertical = 8.dp
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "Hubungi",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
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