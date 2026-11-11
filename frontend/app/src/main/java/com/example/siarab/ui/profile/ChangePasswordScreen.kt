package com.example.siarab.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.components.SiARABBottomBar
import androidx.compose.foundation.layout.width
import com.example.siarab.ui.theme.Baloo2

// =============================================================
// COLORS
// =============================================================

private val Green = Color(0xFF2F8FF0)
private val GreenDark = Color(0xFF1F6FD0)

private val LightBackground = Color(0xFFFFF6DF)
private val LightSurface = Color.White
private val LightText = Color(0xFF2B2560)
private val LightSecondary = Color(0xFF6E6897)
private val LightBorder = Color(0xFFF0E3C2)

private val DarkBackground = Color(0xFF17152E)
private val DarkSurface = Color(0xFF221F42)
private val DarkField = Color(0xFF2D2956)
private val DarkText = Color(0xFFF7F4FF)
private val DarkSecondary = Color(0xFFABA5D3)
private val DarkBorder = Color(0xFF3B366A)


// =============================================================
// CHANGE PASSWORD SCREEN
// =============================================================

@Composable
fun ChangePasswordScreen(
    darkTheme: Boolean = false,

    onBackClick: () -> Unit,
    onSaveClick: (String, String, String) -> Unit,

    isLoading: Boolean = false,
    errorMessage: String? = null,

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
    var validationError by remember { mutableStateOf<String?>(null) }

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
                .verticalScroll(rememberScrollState())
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

            ErrorMessage(
                message = validationError ?: errorMessage,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Button(
                onClick = {
                    validationError = when {
                        oldPassword.isBlank() -> "Masukkan password lama."
                        oldPassword.toByteArray(Charsets.UTF_8).size > 72 -> "Password lama maksimal 72 byte."
                        newPassword.length < 8 -> "Password baru minimal 8 karakter."
                        newPassword.toByteArray(Charsets.UTF_8).size > 72 -> "Password baru maksimal 72 byte."
                        confirmPassword != newPassword -> "Konfirmasi password baru belum cocok."
                        oldPassword == newPassword -> "Password baru harus berbeda dari password lama."
                        else -> null
                    }
                    if (validationError == null) onSaveClick(oldPassword, newPassword, confirmPassword)
                },

                enabled = !isLoading,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),

                shape = RoundedCornerShape(11.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenDark,

                    disabledContainerColor =
                        if (darkTheme) {
                            Color(0xFF2D2956)
                        } else {
                            Color(0xFFE4D3A8)
                        },

                    contentColor = Color.White,

                    disabledContentColor =
                        if (darkTheme) {
                            Color(0xFFABA5D3)
                        } else {
                            Color(0xFF6E6897)
                        }
                )
            ) {

                ButtonLoading(
                    isLoading = isLoading,
                    text = "Simpan"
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
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,

            modifier = Modifier
                .fillMaxWidth(),

            singleLine = true,

            placeholder = {
                Text(
                    text = placeholder,
                    color = secondaryColor,
                    fontSize = 13.sp
                )
            },

            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Lock,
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
                                Icons.Rounded.Visibility
                            } else {
                                Icons.Rounded.VisibilityOff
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
