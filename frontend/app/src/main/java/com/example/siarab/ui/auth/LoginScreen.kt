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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.BrandConfetti
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.components.ScanArabMark
import com.example.siarab.ui.components.ScanArabTagline
import com.example.siarab.ui.components.ScanArabWordmark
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
// LOGIN SCREEN
// =============================================================

@Composable
fun LoginScreen(
    darkTheme: Boolean,

    isLoading: Boolean = false,
    errorMessage: String? = null,

    onLoginClick: (identifier: String, password: String) -> Unit = { _, _ -> },
    onRegisterClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onGuestClick: () -> Unit = {}
) {

    // =========================================================
    // STATE
    // =========================================================

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }
    var showGuestDialog by remember { mutableStateOf(false) }
    if (showGuestDialog) {
        AlertDialog(
            onDismissRequest = { showGuestDialog = false },
            title = { Text("Halo Tamu ScanArab") },
            text = { Text("Anda akan memasuki mode tamu. Interaksi yang dilakukan tidak akan tersimpan. Jika ingin menyimpan hasil, silakan login atau buat akun ya, Sobat.") },
            dismissButton = { TextButton(onClick = { showGuestDialog = false }) { Text("Kembali ke login") } },
            confirmButton = { TextButton(onClick = { showGuestDialog = false; onGuestClick() }) { Text("Oke") } }
        )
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
                .clip(
                    RoundedCornerShape(
                        bottomStart = 32.dp,
                        bottomEnd = 32.dp
                    )
                )
                .background(SiarabTeal)
        ) {

            BrandConfetti(
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 28.dp,
                        end = 28.dp,
                        top = 36.dp,
                        bottom = 40.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // -------------------------------------------------
                // LOGO
                // -------------------------------------------------

                ScanArabMark(size = 84.dp)

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                ScanArabWordmark(
                    fontSize = 34.sp,
                    onDark = true
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                ScanArabTagline(
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        // =====================================================
        // LOGIN CARD
        // =====================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 10.dp
                )
        ) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = surfaceColor,
                shadowElevation = 8.dp
            ) {

                Column(
                    modifier = Modifier.padding(
                        horizontal = 22.dp,
                        vertical = 24.dp
                    )
                ) {

                    Text(
                        fontFamily = Baloo2,
                        text = "Selamat Datang!",
                        color = textPrimaryColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Masuk untuk melanjutkan pembelajaran",
                        color = textSecondaryColor,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )

                    // =================================================
                    // EMAIL
                    // =================================================

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),

                        label = {
                            Text(
                                text = "Email"
                            )
                        },

                        placeholder = {
                            Text(
                                text = "Masukkan email"
                            )
                        },

                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = "Email",
                                tint = SiarabTeal
                            )
                        },

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textPrimaryColor,
                            unfocusedTextColor = textPrimaryColor,

                            focusedContainerColor = fieldBackgroundColor,
                            unfocusedContainerColor = fieldBackgroundColor,

                            focusedBorderColor = SiarabTeal,
                            unfocusedBorderColor = borderColor,

                            focusedLabelColor = SiarabTeal,
                            unfocusedLabelColor = textSecondaryColor,

                            cursorColor = SiarabTeal,

                            focusedLeadingIconColor = SiarabTeal,
                            unfocusedLeadingIconColor = SiarabTeal
                        )
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // =================================================
                    // PASSWORD
                    // =================================================

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),

                        label = {
                            Text(
                                text = "Kata Sandi"
                            )
                        },

                        placeholder = {
                            Text(
                                text = "Masukkan kata sandi"
                            )
                        },

                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Password",
                                tint = SiarabTeal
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

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textPrimaryColor,
                            unfocusedTextColor = textPrimaryColor,

                            focusedContainerColor = fieldBackgroundColor,
                            unfocusedContainerColor = fieldBackgroundColor,

                            focusedBorderColor = SiarabTeal,
                            unfocusedBorderColor = borderColor,

                            focusedLabelColor = SiarabTeal,
                            unfocusedLabelColor = textSecondaryColor,

                            cursorColor = SiarabTeal,

                            focusedLeadingIconColor = SiarabTeal,
                            unfocusedLeadingIconColor = SiarabTeal,

                            focusedTrailingIconColor = textSecondaryColor,
                            unfocusedTrailingIconColor = textSecondaryColor
                        )
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    // =================================================
                    // FORGOT PASSWORD
                    // =================================================

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {

                        Text(
                            text = "Lupa Password?",
                            color = SiarabTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                onForgotPasswordClick()
                            }
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    // =================================================
                    // LOGIN BUTTON
                    // =================================================

                    ErrorMessage(
                        message = errorMessage,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = {
                            onLoginClick(email, password)
                        },
                        enabled = !isLoading &&
                                email.isNotBlank() &&
                                password.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SiarabTeal,
                            contentColor = Color.White
                        )
                    ) {

                        ButtonLoading(
                            isLoading = isLoading,
                            text = "Masuk"
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Text(
                        text = "Lanjut sebagai tamu",
                        color = SiarabTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally).clickable(enabled = !isLoading) { showGuestDialog = true }
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    // =================================================
                    // DIVIDER
                    // =================================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(borderColor)
                        )

                        Text(
                            text = "  atau  ",
                            color = textSecondaryColor,
                            fontSize = 12.sp
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(borderColor)
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    // =================================================
                    // REGISTER
                    // =================================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "Belum punya akun? ",
                            color = textSecondaryColor,
                            fontSize = 13.sp
                        )

                        Text(
                            text = "Daftar sekarang",
                            color = SiarabTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                onRegisterClick()
                            }
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )
    }
}

