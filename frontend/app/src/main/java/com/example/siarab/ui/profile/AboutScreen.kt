package com.example.siarab.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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

@Composable
fun AboutScreen(
    darkTheme: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    // =====================================================
    // THEME
    // =====================================================

    val background =
        if (darkTheme) Color(0xFF101C2B)
        else Color(0xFFF7F5F1)

    val surface =
        if (darkTheme) Color(0xFF1C2D40)
        else Color.White

    val primaryText =
        if (darkTheme) Color(0xFFF5F7F6)
        else Color(0xFF24312F)

    val secondaryText =
        if (darkTheme) Color(0xFF9EACB8)
        else Color(0xFF7A8582)

    val border =
        if (darkTheme) Color(0xFF34485B)
        else Color(0xFFE0DDD6)

    val featureIconBackground =
        if (darkTheme) Color(0xFF173B38)
        else Color(0xFFE8F1ED)

    val green = Color(0xFF3A8F82)

    // =====================================================
    // MAIN
    // =====================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        // =================================================
        // HEADER + CONTENT
        // SEMUANYA IKUT SCROLL
        // =================================================

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            // =============================================
            // HEADER
            // =============================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(green)
                    .padding(
                        top = 14.dp,
                        bottom = 20.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Tombol kembali
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {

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
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                // =========================================
                // LOGO
                // =========================================

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(
                            RoundedCornerShape(18.dp)
                        )
                        .background(
                            Color.White.copy(alpha = 0.10f)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(
                                RoundedCornerShape(12.dp)
                            )
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "ع",
                            color = green,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================================
                // NAMA APLIKASI
                // =========================================

                Text(
                    text = "SiARAB",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                Text(
                    text = "Sistem Interaktif Augmented Reality",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 9.sp
                )

                Text(
                    text = "untuk Pembelajaran Bahasa Arab",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 9.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================================
                // VERSI
                // =========================================

                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(20.dp)
                        )
                        .background(
                            Color.White.copy(alpha = 0.12f)
                        )
                        .padding(
                            horizontal = 14.dp,
                            vertical = 7.dp
                        )
                ) {

                    Text(
                        text = "Versi 1.0.0",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // =============================================
            // CONTENT
            // =============================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 18.dp,
                        vertical = 16.dp
                    )
            ) {

                // =========================================
                // TENTANG APLIKASI
                // =========================================

                AboutCard(
                    background = surface
                ) {

                    SectionTitle(
                        text = "Tentang Aplikasi",
                        color = primaryText
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text =
                            "SiARAB adalah aplikasi pembelajaran Bahasa Arab " +
                                    "berbasis Augmented Reality yang dirancang untuk " +
                                    "mahasiswa dan pelajar. Dengan teknologi pengenalan " +
                                    "teks (OCR) dan AR, pengguna dapat memindai teks Arab " +
                                    "dari buku atau lingkungan sekitar dan mendapatkan " +
                                    "terjemahan serta informasi gramatikal secara instan.",
                        color = secondaryText,
                        fontSize = 11.sp,
                        lineHeight = 21.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================================
                // FITUR UTAMA
                // =========================================

                AboutCard(
                    background = surface
                ) {

                    SectionTitle(
                        text = "Fitur Utama",
                        color = primaryText
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    FeatureItem(
                        icon = "📷",
                        title = "AR Scanner",
                        description =
                            "Pindai teks Arab secara real-time",
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        iconBackground = featureIconBackground
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    FeatureItem(
                        icon = "abc",
                        title = "Kosakata Lengkap",
                        description =
                            "1000+ kosakata dengan audio pengucapan",
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        iconBackground = featureIconBackground
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    FeatureItem(
                        icon = "🎯",
                        title = "Kuis Interaktif",
                        description =
                            "Dua mode: pilihan ganda & pencocokan",
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        iconBackground = featureIconBackground
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    FeatureItem(
                        icon = "📊",
                        title = "Statistik Belajar",
                        description =
                            "Pantau perkembangan belajar kamu",
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        iconBackground = featureIconBackground
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================================
                // INFORMASI
                // =========================================

                AboutCard(
                    background = surface
                ) {

                    SectionTitle(
                        text = "Informasi",
                        color = primaryText
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    InformationRow(
                        label = "Dikembangkan oleh",
                        value = "Tim Penelitian SiARAB",
                        primaryText = primaryText,
                        secondaryText = secondaryText
                    )

                    InformationDivider(
                        color = border
                    )

                    InformationRow(
                        label = "Platform",
                        value = "Android (Kotlin + Jetpack Compose)",
                        primaryText = primaryText,
                        secondaryText = secondaryText
                    )

                    InformationDivider(
                        color = border
                    )

                    InformationRow(
                        label = "Build",
                        value = "2026.09",
                        primaryText = primaryText,
                        secondaryText = secondaryText
                    )

                    InformationDivider(
                        color = border
                    )

                    InformationRow(
                        label = "Lisensi",
                        value = "Hak Cipta © 2026",
                        primaryText = primaryText,
                        secondaryText = secondaryText
                    )
                }

                // Ruang bawah supaya card terakhir
                // tidak terlalu mepet dengan navbar
                Spacer(
                    modifier = Modifier.height(20.dp)
                )
            }
        }

        // =================================================
        // BOTTOM NAVIGATION
        // TETAP DI BAWAH
        // =================================================

        SiARABBottomBar(
            selectedItem = "profile",
            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onTakePhotoClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}


// =========================================================
// CARD
// =========================================================

@Composable
private fun AboutCard(
    background: Color,
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(15.dp)
            )
            .background(background)
            .padding(16.dp),
        content = content
    )
}


// =========================================================
// SECTION TITLE
// =========================================================

@Composable
private fun SectionTitle(
    text: String,
    color: Color
) {

    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold
    )
}


// =========================================================
// FEATURE ITEM
// =========================================================

@Composable
private fun FeatureItem(
    icon: String,
    title: String,
    description: String,
    primaryText: Color,
    secondaryText: Color,
    iconBackground: Color
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(
                    RoundedCornerShape(9.dp)
                )
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = icon,
                fontSize =
                    if (icon == "abc")
                        9.sp
                    else
                        15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.width(11.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = primaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = description,
                color = secondaryText,
                fontSize = 9.sp
            )
        }
    }
}


// =========================================================
// INFORMATION ROW
// =========================================================

@Composable
private fun InformationRow(
    label: String,
    value: String,
    primaryText: Color,
    secondaryText: Color
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = label,
            color = secondaryText,
            fontSize = 10.sp
        )

        Text(
            text = value,
            color = primaryText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


// =========================================================
// DIVIDER
// =========================================================

@Composable
private fun InformationDivider(
    color: Color
) {

    Spacer(
        modifier = Modifier.height(9.dp)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )

    Spacer(
        modifier = Modifier.height(9.dp)
    )
}