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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar
import androidx.compose.foundation.layout.width

// =============================================================
// COLORS
// =============================================================

private val Green = Color(0xFF3A8F82)
private val GreenDark = Color(0xFF2F7E73)

private val LightBackground = Color(0xFFF7F5F1)
private val LightSurface = Color.White
private val LightText = Color(0xFF24312F)
private val LightSecondary = Color(0xFF7A8582)
private val LightBorder = Color(0xFFE0DCD5)

private val DarkBackground = Color(0xFF101C2B)
private val DarkSurface = Color(0xFF1C2D40)
private val DarkField = Color(0xFF203348)
private val DarkText = Color(0xFFF5F7F6)
private val DarkSecondary = Color(0xFF9EACB8)
private val DarkBorder = Color(0xFF34485B)


// =============================================================
// CHANGE PASSWORD SCREEN
// =============================================================

@Composable
fun ChangePasswordScreen(
    darkTheme: Boolean = false,

    onBackClick: () -> Unit,
    onSaveClick: (String, String, String) -> Unit,

    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    // =========================================================
    // STATE
    // =========================================================

    var oldPassword by remember {
        mutableStateOf("")
    }

    var newPassword by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var oldVisible by remember {
        mutableStateOf(false)
    }

    var newVisible by remember {
        mutableStateOf(false)
    }

    var confirmVisible by remember {
        mutableStateOf(false)
    }

    // =========================================================
    // THEME COLORS
    // =========================================================

    val backgroundColor =
        if (darkTheme) DarkBackground else LightBackground

    val surfaceColor =
        if (darkTheme) DarkSurface else LightSurface

    val fieldBackground =
        if (darkTheme) DarkField else LightSurface

    val textColor =
        if (darkTheme) DarkText else LightText

    val secondaryColor =
        if (darkTheme) DarkSecondary else LightSecondary

    val borderColor =
        if (darkTheme) DarkBorder else LightBorder

    // =========================================================
    // VALIDATION
    // =========================================================

    val passwordValid =
        oldPassword.isNotBlank() &&
                newPassword.length >= 8 &&
                confirmPassword == newPassword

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
                    bottom = 20.dp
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
                        text = "Ganti Password",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Buat password baru yang kuat",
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
                .padding(horizontal = 20.dp)
        ) {

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // =================================================
            // PASSWORD CARD
            // =================================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(15.dp)
                    )
                    .background(surfaceColor)
                    .padding(
                        horizontal = 16.dp,
                        vertical = 16.dp
                    ),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                PasswordInput(
                    label = "Password Lama",
                    value = oldPassword,
                    placeholder = "Masukkan password lama",

                    visible = oldVisible,

                    onValueChange = {
                        oldPassword = it
                    },

                    onVisibilityChange = {
                        oldVisible = !oldVisible
                    },

                    textColor = textColor,
                    secondaryColor = secondaryColor,
                    borderColor = borderColor,
                    fieldBackground = fieldBackground
                )

                PasswordInput(
                    label = "Password Baru",
                    value = newPassword,
                    placeholder = "Minimal 8 karakter",

                    visible = newVisible,

                    onValueChange = {
                        newPassword = it
                    },

                    onVisibilityChange = {
                        newVisible = !newVisible
                    },

                    textColor = textColor,
                    secondaryColor = secondaryColor,
                    borderColor = borderColor,
                    fieldBackground = fieldBackground
                )

                PasswordInput(
                    label = "Konfirmasi Password Baru",
                    value = confirmPassword,
                    placeholder = "Ulangi password baru",

                    visible = confirmVisible,

                    onValueChange = {
                        confirmPassword = it
                    },

                    onVisibilityChange = {
                        confirmVisible = !confirmVisible
                    },

                    textColor = textColor,
                    secondaryColor = secondaryColor,
                    borderColor = borderColor,
                    fieldBackground = fieldBackground
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // SIMPAN
            // =================================================

            Button(
                onClick = {
                    onSaveClick(
                        oldPassword,
                        newPassword,
                        confirmPassword
                    )
                },

                enabled = passwordValid,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),

                shape = RoundedCornerShape(11.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenDark,

                    disabledContainerColor =
                        if (darkTheme) {
                            Color(0xFF28394D)
                        } else {
                            Color(0xFFD9D9D9)
                        },

                    contentColor = Color.White,

                    disabledContentColor =
                        if (darkTheme) {
                            Color(0xFF7E93A8)
                        } else {
                            Color(0xFF8A8A8A)
                        }
                )
            ) {

                Text(
                    text = "Simpan",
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


// =============================================================
// PASSWORD INPUT
// =============================================================

@Composable
private fun PasswordInput(
    label: String,
    value: String,
    placeholder: String,

    visible: Boolean,

    onValueChange: (String) -> Unit,
    onVisibilityChange: () -> Unit,

    textColor: Color,
    secondaryColor: Color,
    borderColor: Color,
    fieldBackground: Color
) {

    Column {

        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,

            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),

            singleLine = true,

            placeholder = {
                Text(
                    text = placeholder,
                    color = secondaryColor,
                    fontSize = 11.sp
                )
            },

            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = secondaryColor,
                    modifier = Modifier.size(17.dp)
                )
            },

            trailingIcon = {
                IconButton(
                    onClick = onVisibilityChange
                ) {

                    Icon(
                        imageVector =
                            if (visible) {
                                Icons.Default.Visibility
                            } else {
                                Icons.Default.VisibilityOff
                            },

                        contentDescription =
                            if (visible) {
                                "Sembunyikan password"
                            } else {
                                "Tampilkan password"
                            },

                        tint = secondaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },

            visualTransformation =
                if (visible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },

            shape = RoundedCornerShape(10.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,

                focusedContainerColor = fieldBackground,
                unfocusedContainerColor = fieldBackground,

                focusedBorderColor = Green,
                unfocusedBorderColor = borderColor,

                cursorColor = Green,

                focusedLeadingIconColor = secondaryColor,
                unfocusedLeadingIconColor = secondaryColor,

                focusedTrailingIconColor = secondaryColor,
                unfocusedTrailingIconColor = secondaryColor
            )
        )
    }
}