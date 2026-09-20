package com.example.siarab.ui.auth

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width

// =============================================================
// COLORS
// =============================================================

private val SiarabTeal = Color(0xFF3A8F82)
private val SiarabDarkTeal = Color(0xFF2D796F)

private val LightBackground = Color(0xFFF7F5F1)
private val LightSurface = Color.White
private val LightText = Color(0xFF24312F)
private val LightSecondaryText = Color(0xFF7A8582)
private val LightBorder = Color(0xFFDCD8D1)

private val DarkBackground = Color(0xFF101C2B)
private val DarkSurface = Color(0xFF1C2D40)
private val DarkField = Color(0xFF203348)
private val DarkText = Color(0xFFF5F7F6)
private val DarkSecondaryText = Color(0xFF9EACB8)
private val DarkBorder = Color(0xFF34485B)


// =============================================================
// REGISTER SCREEN
// =============================================================

@Composable
fun RegisterScreen(
    darkTheme: Boolean,

    onBackClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {

    // =========================================================
    // STATE
    // =========================================================

    var name by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    // =========================================================
    // THEME COLORS
    // =========================================================

    val backgroundColor =
        if (darkTheme) {
            DarkBackground
        } else {
            LightBackground
        }

    val surfaceColor =
        if (darkTheme) {
            DarkSurface
        } else {
            LightSurface
        }

    val fieldBackgroundColor =
        if (darkTheme) {
            DarkField
        } else {
            LightSurface
        }

    val textPrimaryColor =
        if (darkTheme) {
            DarkText
        } else {
            LightText
        }

    val textSecondaryColor =
        if (darkTheme) {
            DarkSecondaryText
        } else {
            LightSecondaryText
        }

    val borderColor =
        if (darkTheme) {
            DarkBorder
        } else {
            LightBorder
        }

    // =========================================================
    // ROOT
    // =========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(
                rememberScrollState()
            )
    ) {

        // =====================================================
        // HEADER
        // =====================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            SiarabDarkTeal,
                            SiarabTeal
                        )
                    )
                )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 18.dp,
                        vertical = 18.dp
                    ),

                verticalAlignment = Alignment.CenterVertically
            ) {

                // -------------------------------------------------
                // BACK
                // -------------------------------------------------

                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(42.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Column {

                    Text(
                        text = "Buat Akun Baru",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Bergabung bersama SiARAB",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // =====================================================
        // FORM
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 18.dp
                )
                .padding(
                    top = 18.dp,
                    bottom = 28.dp
                )
        ) {

            // =================================================
            // NAMA
            // =================================================

            FormLabel(
                text = "Nama Lengkap",
                color = textPrimaryColor
            )

            OutlinedTextField(
                value = name,

                onValueChange = {
                    name = it
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = RoundedCornerShape(12.dp),

                placeholder = {
                    Text(
                        text = "Nama lengkap kamu",
                        color = textSecondaryColor
                    )
                },

                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Nama",
                        tint = textSecondaryColor
                    )
                },

                colors = registerFieldColors(
                    textColor = textPrimaryColor,
                    secondaryColor = textSecondaryColor,
                    borderColor = borderColor,
                    fieldBackground = fieldBackgroundColor
                )
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // =================================================
            // EMAIL
            // =================================================

            FormLabel(
                text = "Email",
                color = textPrimaryColor
            )

            OutlinedTextField(
                value = email,

                onValueChange = {
                    email = it
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = RoundedCornerShape(12.dp),

                placeholder = {
                    Text(
                        text = "email@example.com",
                        color = textSecondaryColor
                    )
                },

                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = textSecondaryColor
                    )
                },

                colors = registerFieldColors(
                    textColor = textPrimaryColor,
                    secondaryColor = textSecondaryColor,
                    borderColor = borderColor,
                    fieldBackground = fieldBackgroundColor
                )
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // =================================================
            // PASSWORD
            // =================================================

            FormLabel(
                text = "Kata Sandi",
                color = textPrimaryColor
            )

            OutlinedTextField(
                value = password,

                onValueChange = {
                    password = it
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = RoundedCornerShape(12.dp),

                placeholder = {
                    Text(
                        text = "Minimal 8 karakter",
                        color = textSecondaryColor
                    )
                },

                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = textSecondaryColor
                    )
                },

                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (passwordVisible) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },

                            contentDescription =
                                if (passwordVisible) {
                                    "Sembunyikan password"
                                } else {
                                    "Tampilkan password"
                                },

                            tint = textSecondaryColor
                        )
                    }
                },

                visualTransformation =
                    if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },

                colors = registerFieldColors(
                    textColor = textPrimaryColor,
                    secondaryColor = textSecondaryColor,
                    borderColor = borderColor,
                    fieldBackground = fieldBackgroundColor
                )
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // =================================================
            // CONFIRM PASSWORD
            // =================================================

            FormLabel(
                text = "Konfirmasi Kata Sandi",
                color = textPrimaryColor
            )

            OutlinedTextField(
                value = confirmPassword,

                onValueChange = {
                    confirmPassword = it
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = RoundedCornerShape(12.dp),

                placeholder = {
                    Text(
                        text = "Ulangi kata sandi",
                        color = textSecondaryColor
                    )
                },

                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Konfirmasi password",
                        tint = textSecondaryColor
                    )
                },

                trailingIcon = {
                    IconButton(
                        onClick = {
                            confirmPasswordVisible =
                                !confirmPasswordVisible
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (confirmPasswordVisible) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },

                            contentDescription =
                                if (confirmPasswordVisible) {
                                    "Sembunyikan password"
                                } else {
                                    "Tampilkan password"
                                },

                            tint = textSecondaryColor
                        )
                    }
                },

                visualTransformation =
                    if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },

                colors = registerFieldColors(
                    textColor = textPrimaryColor,
                    secondaryColor = textSecondaryColor,
                    borderColor = borderColor,
                    fieldBackground = fieldBackgroundColor
                )
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // =================================================
            // TERMS
            // =================================================

            Text(
                text =
                    "Dengan mendaftar, kamu menyetujui Syarat & Ketentuan " +
                            "dan Kebijakan Privasi SiARAB.",

                color = textSecondaryColor,
                fontSize = 10.sp,
                lineHeight = 15.sp
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // =================================================
            // REGISTER BUTTON
            // =================================================

            Button(
                onClick = onRegisterClick,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = SiarabTeal,
                    contentColor = Color.White
                )
            ) {

                Text(
                    text = "Daftar Sekarang",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // LOGIN
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Sudah punya akun? ",
                    color = textSecondaryColor,
                    fontSize = 12.sp
                )

                Text(
                    text = "Masuk",
                    color = SiarabTeal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,

                    modifier = Modifier.clickable {
                        onLoginClick()
                    }
                )
            }
        }
    }
}


// =============================================================
// FORM LABEL
// =============================================================

@Composable
private fun FormLabel(
    text: String,
    color: Color
) {

    Text(
        text = text,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,

        modifier = Modifier.padding(
            bottom = 6.dp
        )
    )
}


// =============================================================
// FIELD COLORS
// =============================================================

@Composable
private fun registerFieldColors(
    textColor: Color,
    secondaryColor: Color,
    borderColor: Color,
    fieldBackground: Color
) =
    OutlinedTextFieldDefaults.colors(

        focusedTextColor = textColor,
        unfocusedTextColor = textColor,

        focusedContainerColor = fieldBackground,
        unfocusedContainerColor = fieldBackground,

        focusedBorderColor = SiarabTeal,
        unfocusedBorderColor = borderColor,

        focusedLabelColor = SiarabTeal,
        unfocusedLabelColor = secondaryColor,

        cursorColor = SiarabTeal,

        focusedLeadingIconColor = secondaryColor,
        unfocusedLeadingIconColor = secondaryColor,

        focusedTrailingIconColor = secondaryColor,
        unfocusedTrailingIconColor = secondaryColor
    )