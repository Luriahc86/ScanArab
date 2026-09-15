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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.statusBarsPadding

private val SiarabTeal = Color(0xFF3A8F82)
private val SiarabDarkTeal = Color(0xFF2D796F)
private val SiarabBackground = Color(0xFFF7F5F1)
private val SiarabText = Color(0xFF24312F)
private val SiarabSecondaryText = Color(0xFF7A8582)
private val SiarabBorder = Color(0xFFDCD8D1)
private val InfoBackground = Color(0xFFEAF5F2)

@Composable
fun ForgotPasswordScreen(
    onBackClick: () -> Unit = {},
    onSendResetClick: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SiarabBackground)
    ) {

        // =========================
        // HEADER
        // =========================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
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

                Spacer(modifier = Modifier.size(8.dp))

                Column {
                    Text(
                        text = "Lupa Password?",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Kami akan kirimkan link reset",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {

            // =========================
            // INFORMATION CARD
            // =========================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = InfoBackground
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 18.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(
                                color = Color(0xFFDCEFEB),
                                shape = RoundedCornerShape(50.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email",
                            tint = SiarabTeal,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Masukkan email yang terdaftar dan kami akan\n" +
                                "mengirimkan tautan untuk mengatur ulang kata sandi\n" +
                                "kamu.",
                        color = SiarabSecondaryText,
                        fontSize = 11.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // =========================
            // EMAIL
            // =========================
            Text(
                text = "Email Terdaftar",
                color = SiarabText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = {
                    Text(
                        text = "email@example.com",
                        color = SiarabSecondaryText
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = SiarabSecondaryText
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SiarabTeal,
                    unfocusedBorderColor = SiarabBorder,
                    cursorColor = SiarabTeal
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // =========================
            // RESET BUTTON
            // =========================
            Button(
                onClick = onSendResetClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE3DED5),
                    contentColor = SiarabSecondaryText
                )
            ) {
                Text(
                    text = "Kirim Link Reset",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // =========================
            // BACK TO LOGIN
            // =========================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Ingat password? ",
                    color = SiarabSecondaryText,
                    fontSize = 12.sp
                )

                Text(
                    text = "Kembali ke Login",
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