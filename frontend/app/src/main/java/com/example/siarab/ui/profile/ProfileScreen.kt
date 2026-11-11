package com.example.siarab.ui.profile

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import com.example.siarab.ui.components.ErrorMessage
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.model.LearningSummary
import com.example.siarab.ui.theme.Baloo2

// =============================================================
// COLORS
// =============================================================

private val ProfileGreen = Color(0xFF2F8FF0)

private val LightBackground = Color(0xFFFFF6DF)
private val LightSurface = Color.White
private val LightTextPrimary = Color(0xFF2B2560)
private val LightTextSecondary = Color(0xFF6E6897)
private val LightBorder = Color(0xFFF0E3C2)
private val LightIconBackground = Color(0xFFE4F0FD)

private val DarkBackground = Color(0xFF17152E)
private val DarkSurface = Color(0xFF221F42)
private val DarkTextPrimary = Color(0xFFF7F4FF)
private val DarkTextSecondary = Color(0xFFABA5D3)
private val DarkBorder = Color(0xFF3B366A)
private val DarkIconBackground = Color(0xFF1D2F5E)

private val LogoutBackgroundLight = Color(0xFFFFE5E5)
private val LogoutBackgroundDark = Color(0xFF45233A)
private val LogoutText = Color(0xFFFF5A5F)


// =============================================================
// PROFILE SCREEN
// =============================================================

@Composable
fun ProfileScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,

    userName: String = "",
    email: String = "",
    summary: LearningSummary = LearningSummary.Empty,
    summaryLoading: Boolean = false,
    summaryError: String? = null,
    onRetry: () -> Unit = {},
    isLoggingOut: Boolean = false,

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

    // =========================================================
    // THEME COLORS
    // =========================================================

    val backgroundColor =
        if (darkTheme) DarkBackground else LightBackground

    val surfaceColor =
        if (darkTheme) DarkSurface else LightSurface

    val textPrimaryColor =
        if (darkTheme) DarkTextPrimary else LightTextPrimary

    val textSecondaryColor =
        if (darkTheme) DarkTextSecondary else LightTextSecondary

    val borderColor =
        if (darkTheme) DarkBorder else LightBorder

    val iconBackgroundColor =
        if (darkTheme) DarkIconBackground else LightIconBackground

    val logoutBackgroundColor =
        if (darkTheme) LogoutBackgroundDark else LogoutBackgroundLight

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

        ProfileHeader(
            userName = userName,
            email = email,
            summary = summary,
            summaryLoading = summaryLoading,
            summaryAvailable = !summaryLoading && summaryError == null
        )
        ErrorMessage(summaryError)
        if (summaryError != null) TextButton(onClick = onRetry, enabled = !summaryLoading) { Text("Coba lagi") }


        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 18.dp,
                    vertical = 14.dp
                )
        ) {

            // =================================================
            // AKUN
            // =================================================

            SectionTitle(
                text = "AKUN",
                color = textSecondaryColor
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            ProfileMenuCard(
                backgroundColor = surfaceColor
            ) {

                ProfileMenuItem(
                    icon = Icons.Rounded.Edit,
                    title = "Edit Profil",
                    textColor = textPrimaryColor,
                    iconBackground = iconBackgroundColor,
                    arrowColor = textSecondaryColor,
                    onClick = onEditProfileClick
                )

                MenuDivider(
                    color = borderColor
                )

                ProfileMenuItem(
                    icon = Icons.Rounded.Lock,
                    title = "Ganti Password",
                    textColor = textPrimaryColor,
                    iconBackground = iconBackgroundColor,
                    arrowColor = textSecondaryColor,
                    onClick = onChangePasswordClick
                )

                MenuDivider(
                    color = borderColor
                )

                ProfileMenuItem(
                    icon = Icons.Rounded.BarChart,
                    title = "Statistik Pembelajaran",
                    textColor = textPrimaryColor,
                    iconBackground = iconBackgroundColor,
                    arrowColor = textSecondaryColor,
                    onClick = onStatisticsClick
                )
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // =================================================
            // PREFERENSI
            // =================================================

            SectionTitle(
                text = "PREFERENSI",
                color = textSecondaryColor
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            ProfileMenuCard(
                backgroundColor = surfaceColor
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(53.dp)
                        .padding(horizontal = 14.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    MenuIcon(
                        icon = Icons.Rounded.DarkMode,
                        iconBackground = iconBackgroundColor
                    )

                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Text(
                        text = "Mode Gelap",
                        color = textPrimaryColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = darkTheme,
                        onCheckedChange = { enabled ->
                            onDarkThemeChange(enabled)
                        },

                        modifier = Modifier.size(
                            width = 38.dp,
                            height = 24.dp
                        ),

                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ProfileGreen,

                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFF0E3C2),

                            uncheckedBorderColor = Color.Transparent,

                            checkedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            // =================================================
            // LAINNYA
            // =================================================

            SectionTitle(
                text = "LAINNYA",
                color = textSecondaryColor
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            ProfileMenuCard(
                backgroundColor = surfaceColor
            ) {

                ProfileMenuItem(
                    icon = Icons.Rounded.Info,
                    title = "Tentang ScanArab",
                    textColor = textPrimaryColor,
                    iconBackground = iconBackgroundColor,
                    arrowColor = textSecondaryColor,
                    onClick = onAboutClick
                )

                MenuDivider(
                    color = borderColor
                )

                ProfileMenuItem(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = "Bantuan & FAQ",
                    textColor = textPrimaryColor,
                    iconBackground = iconBackgroundColor,
                    arrowColor = textSecondaryColor,
                    onClick = onHelpClick
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // LOGOUT
            // =================================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .clip(
                        RoundedCornerShape(11.dp)
                    )
                    .background(logoutBackgroundColor)
                    .clickable(enabled = !isLoggingOut) {
                        onLogoutClick()
                    },

                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "Keluar",
                    tint = LogoutText,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = if (isLoggingOut) "Sedang keluar..." else "Keluar dari Akun",
                    color = LogoutText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // =================================================
            // FOOTER
            // =================================================

            Text(
                text = "ScanArab © 2026",

                modifier = Modifier.fillMaxWidth(),

                textAlign = TextAlign.Center,

                color = textSecondaryColor,
                fontSize = 11.sp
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
// PROFILE HEADER
// =============================================================

@Composable
private fun ProfileHeader(
    userName: String,
    email: String,
    summary: LearningSummary,
    summaryLoading: Boolean,
    summaryAvailable: Boolean
) {

    // Inisial dari dua kata pertama nama, misal "Ahmad Fauzi" -> "AF".
    val initials = userName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProfileGreen)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 16.dp,
                    bottom = 18.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // -------------------------------------------------
            // AVATAR
            // -------------------------------------------------

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color.White),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    fontFamily = Baloo2,
                    text = initials,
                    color = ProfileGreen,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                fontFamily = Baloo2,
                text = userName,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = email,
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 12.sp
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // -------------------------------------------------
            // PROFILE STATISTICS
            // -------------------------------------------------

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .clip(
                        RoundedCornerShape(12.dp)
                    )
                    .background(
                        Color.White.copy(alpha = 0.16f)
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                if (summaryLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    }
                } else {
                    ProfileStat(
                        modifier = Modifier.weight(1f),
                        value = if (summaryAvailable) summary.uniqueWords.toString() else "-",
                        label = "Kosa Kata"
                    )
                }


            }
        }
    }
}


// =============================================================
// PROFILE STAT
// =============================================================

@Composable
private fun ProfileStat(
    modifier: Modifier,
    value: String,
    label: String
) {

    Column(
        modifier = modifier.padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = value,
            color = Color.White,
            fontFamily = Baloo2,
            fontSize = 20.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = label,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// =============================================================
// SECTION TITLE
// =============================================================

@Composable
private fun SectionTitle(
    text: String,
    color: Color
) {

    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,

        modifier = Modifier.padding(
            start = 3.dp
        )
    )
}


// =============================================================
// MENU CARD
// =============================================================

@Composable
private fun ProfileMenuCard(
    backgroundColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(13.dp)
            )
            .background(backgroundColor)
    ) {
        content()
    }
}


// =============================================================
// MENU ITEM
// =============================================================

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    textColor: Color,
    iconBackground: Color,
    arrowColor: Color,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(53.dp)
            .clickable {
                onClick()
            }
            .padding(horizontal = 14.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        MenuIcon(
            icon = icon,
            iconBackground = iconBackground
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Text(
            text = title,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = arrowColor,
            modifier = Modifier.size(14.dp)
        )
    }
}


// =============================================================
// MENU ICON
// =============================================================

@Composable
private fun MenuIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBackground: Color
) {

    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(
                RoundedCornerShape(9.dp)
            )
            .background(iconBackground),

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


// =============================================================
// DIVIDER
// =============================================================

@Composable
private fun MenuDivider(
    color: Color
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}
