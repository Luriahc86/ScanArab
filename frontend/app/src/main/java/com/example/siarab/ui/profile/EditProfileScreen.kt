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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PersonOutline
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
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.theme.Baloo2

// =============================================================
// COLORS
// =============================================================

private val Green = Color(0xFF2F8FF0)
private val GreenDark = Color(0xFF1F6FD0)

private val LightBackground = Color(0xFFFFF6DF)
private val LightSurface = Color.White
private val LightTextPrimary = Color(0xFF2B2560)
private val LightTextSecondary = Color(0xFF6E6897)
private val LightBorder = Color(0xFFF0E3C2)

private val DarkBackground = Color(0xFF17152E)
private val DarkSurface = Color(0xFF221F42)
private val DarkTextPrimary = Color(0xFFF7F4FF)
private val DarkTextSecondary = Color(0xFFABA5D3)
private val DarkBorder = Color(0xFF3B366A)
private val DarkFieldBackground = Color(0xFF2D2956)


// =============================================================
// EDIT PROFILE SCREEN
// =============================================================

@Composable
fun EditProfileScreen(
    darkTheme: Boolean = false,

    onBackClick: () -> Unit,
    onSaveClick: (String, String) -> Unit,

    initialName: String = "",
    initialEmail: String = "",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onChangePhotoClick: () -> Unit = {},

    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    var name by remember {
        mutableStateOf(initialName)
    }

    var email by remember {
        mutableStateOf(initialEmail)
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
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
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
                        fontFamily = Baloo2,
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
                        fontSize = 12.sp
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
                        fontFamily = Baloo2,
                        text = name.trim().firstOrNull()?.uppercase() ?: "?",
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
                        .background(Color(0xFFFFD23F))
                        .clickable {
                            onChangePhotoClick()
                        },

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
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
                fontSize = 13.sp,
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
                    fontSize = 13.sp,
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
                            imageVector = Icons.Rounded.PersonOutline,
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                // Backend belum menyediakan ganti email, jadi hanya ditampilkan.
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                    },

                    readOnly = true,
                    enabled = false,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),

                    singleLine = true,

                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Email,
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

            ErrorMessage(
                message = errorMessage,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Button(
                onClick = {
                    onSaveClick(
                        name,
                        email
                    )
                },

                enabled = !isLoading && name.isNotBlank(),

                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenDark,
                    contentColor = Color.White
                )
            ) {

                ButtonLoading(
                    isLoading = isLoading,
                    text = "Simpan Perubahan"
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