package com.example.siarab.ui.auth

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.layout.statusBarsPadding

private val SiarabTeal = Color(0xFF2F8F83)
private val SiarabDarkTeal = Color(0xFF24756C)
private val SiarabLightBackground = Color(0xFFF7F8F6)
private val SiarabText = Color(0xFF24302E)
private val SiarabSecondaryText = Color(0xFF74807D)
private val SiarabBorder = Color(0xFFE2E7E5)
private val SiarabSoftTeal = Color(0xFFE8F4F1)

@Composable
fun LoginScreen(
    onLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {}
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SiarabLightBackground)
            .verticalScroll(rememberScrollState())
    ) {

        // =========================
        // HEADER
        // =========================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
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

                // Logo
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "س",
                        color = SiarabTeal,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "SiARAB",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Belajar Bahasa Arab dengan lebih interaktif",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.sp
                )
            }
        }

        // =========================
        // LOGIN CARD
        // =========================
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
                color = Color.White,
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
                        color = SiarabText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Masuk untuk melanjutkan pembelajaran",
                        color = SiarabSecondaryText,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // EMAIL
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        label = {
                            Text("Email")
                        },
                        placeholder = {
                            Text("Masukkan email")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email",
                                tint = SiarabTeal
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SiarabTeal,
                            unfocusedBorderColor = SiarabBorder,
                            focusedLabelColor = SiarabTeal,
                            unfocusedLabelColor = SiarabSecondaryText,
                            cursorColor = SiarabTeal
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // PASSWORD
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        label = {
                            Text("Kata Sandi")
                        },
                        placeholder = {
                            Text("Masukkan kata sandi")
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
                                    tint = SiarabSecondaryText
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
                            focusedBorderColor = SiarabTeal,
                            unfocusedBorderColor = SiarabBorder,
                            focusedLabelColor = SiarabTeal,
                            unfocusedLabelColor = SiarabSecondaryText,
                            cursorColor = SiarabTeal
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // FORGOT PASSWORD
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

                    Spacer(modifier = Modifier.height(20.dp))

                    // LOGIN BUTTON
                    Button(
                        onClick = onLoginClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SiarabTeal
                        )
                    ) {
                        Text(
                            text = "Masuk",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // DIVIDER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(SiarabBorder)
                        )

                        Text(
                            text = "  atau  ",
                            color = SiarabSecondaryText,
                            fontSize = 12.sp
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(SiarabBorder)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // REGISTER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Belum punya akun? ",
                            color = SiarabSecondaryText,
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

        Spacer(modifier = Modifier.height(30.dp))

        // =========================
        // FITUR UNGGULAN
        // =========================
        Column(
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {

            Text(
                text = "Fitur Unggulan",
                color = SiarabText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = "◉",
                    title = "Scan",
                    subtitle = "Kosa Kata"
                )

                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = "◈",
                    title = "History",
                    subtitle = "Pembelajaran"
                )

                FeatureCard(
                    modifier = Modifier.weight(1f),
                    icon = "✓",
                    title = "Quiz",
                    subtitle = "Interaktif"
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun FeatureCard(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    subtitle: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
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
                    .background(SiarabSoftTeal),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    color = SiarabTeal,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = SiarabText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = SiarabSecondaryText,
                fontSize = 10.sp
            )
        }
    }
}

/**
 * Membuat card login sedikit menimpa area header,
 * seperti desain modern pada Figma.
 */