package com.example.siarab.ui.profile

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.width

private val ProfileGreen = Color(0xFF3A8F82)
private val ProfileDarkGreen = Color(0xFF2D796F)
private val Background = Color(0xFFF7F5F1)
private val TextPrimary = Color(0xFF24312F)
private val TextSecondary = Color(0xFF7A8582)
private val Border = Color(0xFFE0DCD5)
private val IconBackground = Color(0xFFEAF5F2)
private val LogoutBackground = Color(0xFFFCEDEA)
private val LogoutText = Color(0xFFE86F68)

@Composable
fun ProfileScreen(
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onTakePhotoClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onChangePasswordClick: () -> Unit = {},
    onStatisticsClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onHelpClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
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
                .height(190.dp)
                .background(
                    color = ProfileGreen
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 18.dp,
                        vertical = 14.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // PROFILE AVATAR
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AF",
                        color = ProfileGreen,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text = "Ahmad Fauzi",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                Text(
                    text = "ahmad.fauzi@university.ac.id",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 9.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // =========================
                // PROFILE STATISTICS
                // =========================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(51.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Color.White.copy(alpha = 0.16f)
                        )
                ) {

                    ProfileStat(
                        modifier = Modifier.weight(1f),
                        value = "36",
                        label = "Kosa Kata"
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(51.dp)
                            .background(
                                Color.White.copy(alpha = 0.16f)
                            )
                    )

                    ProfileStat(
                        modifier = Modifier.weight(1f),
                        value = "8",
                        label = "Quiz Selesai"
                    )
                }
            }
        }

        // =========================
        // CONTENT
        // =========================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 18.dp
                )
                .padding(
                    top = 14.dp,
                    bottom = 90.dp
                )
        ) {

            // =========================
            // AKUN
            // =========================
            SectionTitle(
                text = "AKUN"
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            ProfileMenuCard {

                ProfileMenuItem(
                    icon = Icons.Default.Edit,
                    title = "Edit Profil",
                    onClick = onEditProfileClick
                )

                MenuDivider()

                ProfileMenuItem(
                    icon = Icons.Default.Lock,
                    title = "Ganti Password",
                    onClick = onChangePasswordClick
                )

                MenuDivider()

                ProfileMenuItem(
                    icon = Icons.Default.BarChart,
                    title = "Statistik Pembelajaran",
                    onClick = onStatisticsClick
                )
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // =========================
            // PREFERENSI
            // =========================
            SectionTitle(
                text = "PREFERENSI"
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            ProfileMenuCard {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(53.dp)
                        .padding(
                            horizontal = 14.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    MenuIcon(
                        icon = Icons.Default.DarkMode
                    )

                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Text(
                        text = "Mode Gelap",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = false,
                        onCheckedChange = {
                            // Nanti dihubungkan ke Theme
                        },
                        modifier = Modifier.size(
                            width = 38.dp,
                            height = 24.dp
                        ),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ProfileGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFDCD8D1),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // =========================
            // LAINNYA
            // =========================
            SectionTitle(
                text = "LAINNYA"
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            ProfileMenuCard {

                ProfileMenuItem(
                    icon = Icons.Default.Info,
                    title = "Tentang SiARAB",
                    onClick = onAboutClick
                )

                MenuDivider()

                ProfileMenuItem(
                    icon = Icons.Default.HelpOutline,
                    title = "Bantuan & FAQ",
                    onClick = onHelpClick
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =========================
            // LOGOUT
            // =========================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(LogoutBackground)
                    .clickable {
                        onLogoutClick()
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Keluar",
                    tint = LogoutText,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Keluar dari Akun",
                    color = LogoutText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // =========================
            // FOOTER
            // =========================
            Text(
                text = "SiARAB © 2026",
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = TextSecondary,
                fontSize = 8.sp
            )
        }
    }

    // =========================
    // BOTTOM NAVIGATION
    // =========================
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        SiARABBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            selectedItem = "profile",
            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onTakePhotoClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}

// =====================================================
// PROFILE STAT
// =====================================================

@Composable
private fun ProfileStat(
    modifier: Modifier,
    value: String,
    label: String
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = value,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 7.sp
        )
    }
}

// =====================================================
// SECTION TITLE
// =====================================================

@Composable
private fun SectionTitle(
    text: String
) {
    Text(
        text = text,
        color = TextSecondary,
        fontSize = 9.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(
            start = 3.dp
        )
    )
}

// =====================================================
// MENU CARD
// =====================================================

@Composable
private fun ProfileMenuCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White)
    ) {
        content()
    }
}

// =====================================================
// MENU ITEM
// =====================================================

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(53.dp)
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 14.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        MenuIcon(
            icon = icon
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Text(
            text = title,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFD2CEC7),
            modifier = Modifier.size(14.dp)
        )
    }
}

// =====================================================
// MENU ICON
// =====================================================

@Composable
private fun MenuIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {

    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(IconBackground),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ProfileGreen,
            modifier = Modifier.size(16.dp)
        )
    }
}

// =====================================================
// DIVIDER
// =====================================================

@Composable
private fun MenuDivider() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Border)
    )
}