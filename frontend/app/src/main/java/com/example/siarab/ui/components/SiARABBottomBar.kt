package com.example.siarab.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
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

    val background =
        if (darkTheme)
            Color(0xFF101C2B)
        else
            Color(0xFFF7F5F1)

    val teal =
        Color(0xFF3A8F82)

    val textMuted =
        if (darkTheme)
            Color(0xFF8D9BA8)
        else
            Color(0xFF7A8582)

    val selectedBackground =
        if (darkTheme)
            Color(0xFF1C4039)
        else
            Color(0xFFE5EEEA)

    // navigationBarsPadding: memberi jarak dari garis gesture Android
    // supaya label "Ambil Foto" tidak tertutup.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .navigationBarsPadding()
            .height(78.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(
                    horizontal = 10.dp,
                    vertical = 5.dp
                ),
            horizontalArrangement =
                Arrangement.SpaceAround,
            verticalAlignment =
                Alignment.Bottom
        ) {

            BottomNavItem(
                icon = Icons.Default.Home,
                label = "Beranda",
                selected = selectedItem == "home",
                darkTheme = darkTheme,
                selectedBackground = selectedBackground,
                teal = teal,
                textMuted = textMuted,
                onClick = onHomeClick
            )

            BottomNavItem(
                icon = Icons.Default.History,
                label = "History",
                selected = selectedItem == "history",
                darkTheme = darkTheme,
                selectedBackground = selectedBackground,
                teal = teal,
                textMuted = textMuted,
                onClick = onHistoryClick
            )

            Spacer(
                modifier = Modifier.width(64.dp)
            )

            BottomNavItem(
                icon = Icons.Default.Quiz,
                label = "Quiz",
                selected = selectedItem == "quiz",
                darkTheme = darkTheme,
                selectedBackground = selectedBackground,
                teal = teal,
                textMuted = textMuted,
                onClick = onQuizClick
            )

            BottomNavItem(
                icon = Icons.Default.Person,
                label = "Profil",
                selected = selectedItem == "profile",
                darkTheme = darkTheme,
                selectedBackground = selectedBackground,
                teal = teal,
                textMuted = textMuted,
                onClick = onProfileClick
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-4).dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(teal)
                    .clickable {
                        onTakePhotoClick()
                    },
                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector =
                        Icons.Default.CameraAlt,
                    contentDescription =
                        "Ambil Foto",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = "Ambil Foto",
                color = teal,
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    darkTheme: Boolean,
    selectedBackground: Color,
    teal: Color,
    textMuted: Color,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .size(
                width = 56.dp,
                height = 58.dp
            )
            .clip(
                RoundedCornerShape(10.dp)
            )
            .background(
                if (selected)
                    selectedBackground
                else
                    Color.Transparent
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 4.dp,
                vertical = 5.dp
            ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector = icon,
            contentDescription = label,
            tint =
                if (selected)
                    teal
                else
                    textMuted,
            modifier = Modifier.size(19.dp)
        )

        Spacer(
            modifier = Modifier.height(3.dp)
        )

        Text(
            text = label,
            color =
                if (selected)
                    teal
                else
                    textMuted,
            fontSize = 8.sp,
            fontWeight =
                if (selected)
                    FontWeight.Bold
                else
                    FontWeight.Normal
        )
    }
}