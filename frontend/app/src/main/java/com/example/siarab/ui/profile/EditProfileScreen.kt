package com.example.siarab.ui.profile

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar

// =============================================================
// COLORS
// =============================================================

private val Green = Color(0xFF3A8F82)
private val GreenDark = Color(0xFF2F7E73)

private val LightBackground = Color(0xFFF7F5F1)
private val LightSurface = Color.White
private val LightTextPrimary = Color(0xFF24312F)
private val LightTextSecondary = Color(0xFF7A8582)
private val LightBorder = Color(0xFFE0DCD5)

private val DarkBackground = Color(0xFF101C2B)
private val DarkSurface = Color(0xFF1C2D40)
private val DarkTextPrimary = Color(0xFFF5F7F6)
private val DarkTextSecondary = Color(0xFF9EACB8)
private val DarkBorder = Color(0xFF34485B)
private val DarkFieldBackground = Color(0xFF203348)


// =============================================================
// EDIT PROFILE SCREEN
// =============================================================

@Composable
fun EditProfileScreen(
    darkTheme: Boolean = false,

    onBackClick: () -> Unit,
    onSaveClick: (String, String) -> Unit,
    onChangePhotoClick: () -> Unit = {},

    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    var name by remember {
        mutableStateOf("Ahmad Fauzi")
    }

    var email by remember {
        mutableStateOf("ahmad.fauzi@university.ac.id")
    }

    // =========================================================
    // THEME COLORS
    // =========================================================

    val backgroundColor =
        if (darkTheme) DarkBackground else LightBackground

    val surfaceColor =
        if (darkTheme) DarkSurface else LightSurface

    val textPrimary =
        if (darkTheme) DarkTextPrimary else LightTextPrimary

    val textSecondary =
        if (darkTheme) DarkTextSecondary else LightTextSecondary

    val borderColor =
        if (darkTheme) DarkBorder else LightBorder

    val fieldBackground =
        if (darkTheme) DarkFieldBackground else LightSurface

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
                .background(Green)
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 14.dp,
                    bottom = 24.dp
                )
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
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

                Spacer(
                    modifier = Modifier.width(14.dp)
                )

                Column {

                    Text(
                        text = "Edit Profil",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Perbarui informasi akun kamu",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp
                    )
                }
            }
        }

        // =====================================================
        // CONTENT
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(22.dp)
            )

            // =================================================
            // FOTO PROFIL
            // =================================================

            Box(
                modifier = Modifier.size(84.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .align(Alignment.TopStart)
                        .clip(
                            RoundedCornerShape(20.dp)
                        )
                        .background(Green),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "A",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.BottomEnd)
                        .clip(
                            RoundedCornerShape(7.dp)
                        )
                        .background(Color(0xFFD1A75B))
                        .clickable {
                            onChangePhotoClick()
                        },

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Ganti foto",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = "Ganti Foto Profil",
                color = Green,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,

                modifier = Modifier.clickable {
                    onChangePhotoClick()
                }
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // =================================================
            // FORM CARD
            // =================================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(16.dp)
                    )
                    .background(surfaceColor)
                    .border(
                        width = 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(
                        horizontal = 16.dp,
                        vertical = 18.dp
                    )
            ) {

                // ---------------------------------------------
                // NAMA
                // ---------------------------------------------

                Text(
                    text = "Nama Lengkap",
                    color = textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),

                    singleLine = true,

                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.PersonOutline,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },

                    shape = RoundedCornerShape(11.dp),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,

                        focusedContainerColor = fieldBackground,
                        unfocusedContainerColor = fieldBackground,

                        focusedBorderColor = Green,
                        unfocusedBorderColor = borderColor,

                        focusedLeadingIconColor = Green,
                        unfocusedLeadingIconColor = textSecondary,

                        cursorColor = Green
                    )
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                // ---------------------------------------------
                // EMAIL
                // ---------------------------------------------

                Text(
                    text = "Email",
                    color = textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),

                    singleLine = true,

                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },

                    shape = RoundedCornerShape(11.dp),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,

                        focusedContainerColor = fieldBackground,
                        unfocusedContainerColor = fieldBackground,

                        focusedBorderColor = Green,
                        unfocusedBorderColor = borderColor,

                        focusedLeadingIconColor = Green,
                        unfocusedLeadingIconColor = textSecondary,

                        cursorColor = Green
                    )
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // =================================================
            // SIMPAN
            // =================================================

            Button(
                onClick = {
                    onSaveClick(
                        name,
                        email
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenDark,
                    contentColor = Color.White
                )
            ) {

                Text(
                    text = "Simpan Perubahan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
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