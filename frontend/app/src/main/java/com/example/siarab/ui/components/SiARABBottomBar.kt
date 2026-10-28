package com.example.siarab.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.theme.DarkScanArabColors
import com.example.siarab.ui.theme.LightScanArabColors
import com.example.siarab.ui.theme.NightInk
import com.example.siarab.ui.theme.SunnyYellow
import com.example.siarab.ui.theme.SunnyYellowDeep

@Composable
fun SiARABBottomBar(
    modifier: Modifier = Modifier,
    selectedItem: String,
    darkTheme: Boolean = false,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    val colors =
        if (darkTheme) DarkScanArabColors else LightScanArabColors

    val barShape = RoundedCornerShape(
        topStart = 26.dp,
        topEnd = 26.dp
    )

    val navigationInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp + navigationInset)
    ) {

        // =====================================================
        // BAR
        // =====================================================

        // One continuous surface includes the system gesture area; no bottom border.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clip(barShape)
                .background(colors.surface)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Home,
                    label = "Beranda",
                    selected = selectedItem == "home",
                    selectedColor = colors.primary,
                    selectedBackground = colors.primarySoft,
                    mutedColor = colors.textSecondary,
                    onClick = onHomeClick
                )

                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.History,
                    label = "Riwayat",
                    selected = selectedItem == "history",
                    selectedColor = colors.primary,
                    selectedBackground = colors.primarySoft,
                    mutedColor = colors.textSecondary,
                    onClick = onHistoryClick
                )

                // ruang untuk tombol scan
                Spacer(modifier = Modifier.width(76.dp))

                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Quiz,
                    label = "Quiz",
                    selected = selectedItem == "quiz",
                    selectedColor = colors.primary,
                    selectedBackground = colors.primarySoft,
                    mutedColor = colors.textSecondary,
                    onClick = onQuizClick
                )

                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Person,
                    label = "Profil",
                    selected = selectedItem == "profile",
                    selectedColor = colors.primary,
                    selectedBackground = colors.primarySoft,
                    mutedColor = colors.textSecondary,
                    onClick = onProfileClick
                )
            }
        }

        // =====================================================
        // SCAN BUTTON (bentuk mengikuti ikon logo)
        // =====================================================

        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(width = 64.dp, height = 68.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SunnyYellowDeep)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Scan teks Arab",
                        onClick = onTakePhotoClick
                    )
            ) {

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SunnyYellow),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = "Scan",
                        tint = NightInk,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Scan",
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    selected: Boolean,
    selectedColor: Color,
    selectedBackground: Color,
    mutedColor: Color,
    onClick: () -> Unit
) {

    val contentColor by animateColorAsState(
        targetValue = if (selected) selectedColor else mutedColor,
        label = "navContent"
    )

    val pillColor by animateColorAsState(
        targetValue = if (selected) selectedBackground else Color.Transparent,
        label = "navPill"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 30.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(pillColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = label,
            color = contentColor,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight =
                if (selected) FontWeight.ExtraBold
                else FontWeight.SemiBold
        )
    }
}
