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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.R

// =============================================================
// COLORS
// =============================================================

private val SiarabTeal = Color(0xFF2F8F83)
private val SiarabDarkTeal = Color(0xFF24756C)

private val LightBackground = Color(0xFFF7F8F6)
private val LightSurface = Color.White
private val LightText = Color(0xFF24302E)
private val LightSecondaryText = Color(0xFF74807D)
private val LightBorder = Color(0xFFE2E7E5)
private val LightSoftTeal = Color(0xFFE8F4F1)

private val DarkBackground = Color(0xFF101C2B)
private val DarkSurface = Color(0xFF1C2D40)
private val DarkField = Color(0xFF203348)
private val DarkText = Color(0xFFF5F7F6)
private val DarkSecondaryText = Color(0xFF9EACB8)
private val DarkBorder = Color(0xFF34485B)
private val DarkSoftTeal = Color(0xFF25473F)


// =============================================================
// LOGIN SCREEN
// =============================================================

@Composable
fun LoginScreen(
    darkTheme: Boolean,

    onLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {}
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

    val softTealColor =
        if (darkTheme) {
            DarkSoftTeal
        } else {
            LightSoftTeal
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
                .height(245.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            SiarabDarkTeal,
                            SiarabTeal
                        )
                    )
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 28.dp,
                        end = 28.dp,
                        top = 46.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // -------------------------------------------------
                // LOGO
                // -------------------------------------------------

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {

                    // Logo SIARAB (bentuk S yang sama dengan ikon aplikasi)
                    Icon(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "Logo SIARAB",
                        tint = SiarabTeal,
                        modifier = Modifier.size(72.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Text(
                    text = "SiARAB",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = "Belajar Bahasa Arab dengan lebih interaktif",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.sp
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
                                imageVector = Icons.Default.Email,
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
                                imageVector = Icons.Default.Lock,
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

                    Button(
                        onClick = onLoginClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SiarabTeal,
                            contentColor = Color.White
                        )
                    ) {

                        Text(
                            text = "Masuk",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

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
            modifier = Modifier.height(30.dp)
        )

        // =====================================================
        // FITUR UNGGULAN
        // =====================================================

        Column(
            modifier = Modifier.padding(
                horizontal = 20.dp
            )
        ) {

            Text(
                text = "Fitur Unggulan",
                color = textPrimaryColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CameraAlt,
                    title = "Scan",
                    subtitle = "Kosa Kata",
                    surfaceColor = surfaceColor,
                    textPrimaryColor = textPrimaryColor,
                    textSecondaryColor = textSecondaryColor,
                    softTealColor = softTealColor
                )

                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.History,
                    title = "History",
                    subtitle = "Pembelajaran",
                    surfaceColor = surfaceColor,
                    textPrimaryColor = textPrimaryColor,
                    textSecondaryColor = textSecondaryColor,
                    softTealColor = softTealColor
                )

                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Quiz,
                    title = "Quiz",
                    subtitle = "Interaktif",
                    surfaceColor = surfaceColor,
                    textPrimaryColor = textPrimaryColor,
                    textSecondaryColor = textSecondaryColor,
                    softTealColor = softTealColor
                )
            }
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )
    }
}


// =============================================================
// FEATURE CARD
// =============================================================

@Composable
private fun FeatureCard(
    modifier: Modifier,

    icon: ImageVector,
    title: String,
    subtitle: String,

    surfaceColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color,
    softTealColor: Color
) {

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        shadowElevation = 2.dp
    ) {

        Column(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 16.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(softTealColor),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SiarabTeal,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Text(
                text = title,
                color = textPrimaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = textSecondaryColor,
                fontSize = 10.sp
            )
        }
    }
}