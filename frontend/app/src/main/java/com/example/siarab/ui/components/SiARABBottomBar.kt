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

private val Background = Color(0xFFF7F5F1)
private val Teal = Color(0xFF3A8F82)
private val TextMuted = Color(0xFF7A8582)
private val White = Color.White
private val SelectedBackground = Color(0xFFE5EEEA)

@Composable
fun SiARABBottomBar(
    modifier: Modifier = Modifier,
    selectedItem: String,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp)
            .background(Background)
    ) {

        // =====================================================
        // NAVIGATION BAR
        // =====================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(
                    horizontal = 10.dp,
                    vertical = 5.dp
                ),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom
        ) {

            // BERANDA
            BottomNavItem(
                icon = Icons.Default.Home,
                label = "Beranda",
                selected = selectedItem == "home",
                onClick = onHomeClick
            )

            // HISTORY
            BottomNavItem(
                icon = Icons.Default.History,
                label = "History",
                selected = selectedItem == "history",
                onClick = onHistoryClick
            )

            // RUANG UNTUK TOMBOL AMBIL FOTO
            Spacer(
                modifier = Modifier.width(64.dp)
            )

            // QUIZ
            BottomNavItem(
                icon = Icons.Default.Quiz,
                label = "Quiz",
                selected = selectedItem == "quiz",
                onClick = onQuizClick
            )

            // PROFIL
            BottomNavItem(
                icon = Icons.Default.Person,
                label = "Profil",
                selected = selectedItem == "profile",
                onClick = onProfileClick
            )
        }

        // =====================================================
        // AMBIL FOTO - FLOATING BUTTON
        // =====================================================
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-4).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Teal)
                    .clickable {
                        onTakePhotoClick()
                    },
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Ambil Foto",
                    tint = White,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = "Ambil Foto",
                color = Teal,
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
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .size(
                width = 56.dp,
                height = 58.dp
            )
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) {
                    SelectedBackground
                } else {
                    Color.Transparent
                }
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 4.dp,
                vertical = 5.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) {
                Teal
            } else {
                TextMuted
            },
            modifier = Modifier.size(19.dp)
        )

        Spacer(
            modifier = Modifier.height(3.dp)
        )

        Text(
            text = label,
            color = if (selected) {
                Teal
            } else {
                TextMuted
            },
            fontSize = 8.sp,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}