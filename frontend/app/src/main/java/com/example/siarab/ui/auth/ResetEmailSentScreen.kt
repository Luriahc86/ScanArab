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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
private val InfoBackground = Color(0xFFEAF5F2)
private val SoftButton = Color(0xFFF7F4EE)

@Composable
fun ResetEmailSentScreen(
    email: String = "email@example.com",
    onBackClick: () -> Unit = {},
    onResendClick: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {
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
                .height(122.dp)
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

                    Text(
                        text = "Kami akan kirimkan link reset",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // =========================
        // CONTENT
        // =========================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(106.dp))

            // Success icon
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(
                        color = Color(0xFFE3F4ED),
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Email terkirim",
                    tint = SiarabTeal,
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Email Terkirim!",
                color = SiarabText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Link reset dikirim ke",
                color = SiarabSecondaryText,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = email,
                color = SiarabText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Cek folder inbox atau spam.",
                color = SiarabSecondaryText,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Information card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = InfoBackground,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(
                        horizontal = 18.dp,
                        vertical = 13.dp
                    )
            ) {
                Text(
                    text = "Link berlaku 30 menit. Jika tidak menerima, " +
                            "coba kirim ulang.",
                    modifier = Modifier.fillMaxWidth(),
                    color = SiarabTeal,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Resend button
            Button(
                onClick = onResendClick,
                modifier = Modifier
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SoftButton,
                    contentColor = SiarabSecondaryText
                )
            ) {
                Text(
                    text = "Kirim Ulang",
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Back to log
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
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