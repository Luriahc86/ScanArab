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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.foundation.layout.width
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.model.formatPersonName
import com.example.siarab.ui.model.personNameError
import com.example.siarab.ui.theme.Baloo2

// =============================================================
// COLORS
// =============================================================

private val SiarabTeal = Color(0xFF2F8FF0)
private val SiarabDarkTeal = Color(0xFF1F6FD0)

private val LightBackground = Color(0xFFFFF6DF)
private val LightSurface = Color.White
private val LightText = Color(0xFF2B2560)
private val LightSecondaryText = Color(0xFF6E6897)
private val LightBorder = Color(0xFFF0E3C2)

private val DarkBackground = Color(0xFF17152E)
private val DarkSurface = Color(0xFF221F42)
private val DarkField = Color(0xFF2D2956)
private val DarkText = Color(0xFFF7F4FF)
private val DarkSecondaryText = Color(0xFFABA5D3)
private val DarkBorder = Color(0xFF3B366A)


// =============================================================
// REGISTER SCREEN
// =============================================================

@Composable
fun RegisterScreen(
    darkTheme: Boolean,

    onBackClick: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRegisterClick: (name: String, email: String, password: String) -> Unit = { _, _, _ -> },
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
                .background(SiarabTeal)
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
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Column {

                    Text(
                        fontFamily = Baloo2,
                        text = "Buat Akun Baru",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Bergabung bersama ScanArab",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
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
                    name = formatPersonName(it)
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
                        imageVector = Icons.Rounded.Person,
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
                        imageVector = Icons.Rounded.Email,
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
                        imageVector = Icons.Rounded.Lock,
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
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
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
                        imageVector = Icons.Rounded.Lock,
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
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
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
                            "dan Kebijakan Privasi ScanArab.",

                color = textSecondaryColor,
                fontSize = 12.sp,
                lineHeight = 15.sp
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // =================================================
            // REGISTER BUTTON
            // =================================================

            // Cek ringan di HP dulu; aturan lengkap tetap divalidasi backend.
            val nameValidation = personNameError(name)
            val localError = when {
                name.isNotEmpty() && nameValidation != null -> nameValidation
                password.isNotEmpty() && password.length !in 8..72 ->
                    "Kata sandi harus 8–72 karakter."
                name.trim().length > 100 -> "Nama maksimal 100 karakter."
                confirmPassword.isNotEmpty() && confirmPassword != password ->
                    "Konfirmasi kata sandi belum sama."
                else -> null
            }

            ErrorMessage(
                message = localError ?: errorMessage,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Button(
                onClick = {
                    onRegisterClick(name, email, password)
                },

                enabled = !isLoading &&
                        localError == null &&
                        nameValidation == null &&
                        email.isNotBlank() &&
                        password.isNotBlank() &&
                        confirmPassword.isNotBlank(),

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = SiarabTeal,
                    contentColor = Color.White
                )
            ) {

                ButtonLoading(
                    isLoading = isLoading,
                    text = "Daftar Sekarang"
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
        fontSize = 13.sp,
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
