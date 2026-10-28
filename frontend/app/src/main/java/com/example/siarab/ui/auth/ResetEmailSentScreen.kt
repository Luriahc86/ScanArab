package com.example.siarab.ui.auth

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
private val LightInfoBackground = Color(0xFFE4F0FD)
private val LightSuccessBackground = Color(0xFFDDF4E8)
private val LightButtonBackground = Color(0xFFFFF6DF)

private val DarkBackground = Color(0xFF17152E)
private val DarkSurface = Color(0xFF221F42)
private val DarkText = Color(0xFFF7F4FF)
private val DarkSecondaryText = Color(0xFFABA5D3)
private val DarkInfoBackground = Color(0xFF1D2F5E)
private val DarkSuccessBackground = Color(0xFF1D2F5E)
private val DarkButtonBackground = Color(0xFF2D2956)


// =============================================================
// RESET EMAIL SENT SCREEN
// =============================================================

@Composable
fun ResetEmailSentScreen(
    darkTheme: Boolean,

    email: String = "email@example.com",

    onBackClick: () -> Unit = {},
    onResendClick: () -> Unit = {},
    onResetClick: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {

    // =========================================================
    // THEME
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

    val primaryTextColor =
        if (darkTheme) {
            DarkText
        } else {
            LightText
        }

    val secondaryTextColor =
        if (darkTheme) {
            DarkSecondaryText
        } else {
            LightSecondaryText
        }

    val infoBackgroundColor =
        if (darkTheme) {
            DarkInfoBackground
        } else {
            LightInfoBackground
        }

    val successBackgroundColor =
        if (darkTheme) {
            DarkSuccessBackground
        } else {
            LightSuccessBackground
        }

    val resendButtonBackgroundColor =
        if (darkTheme) {
            DarkButtonBackground
        } else {
            LightButtonBackground
        }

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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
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
                        text = "Lupa Password?",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Kami akan kirimkan kode reset",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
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
                .padding(
                    horizontal = 24.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(106.dp)
            )

            // =================================================
            // SUCCESS ICON
            // =================================================

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(
                        color = successBackgroundColor,
                        shape = RoundedCornerShape(18.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Email terkirim",
                    tint = SiarabTeal,
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // =================================================
            // TITLE
            // =================================================

            Text(
                fontFamily = Baloo2,
                text = "Cek Email Kamu",
                color = primaryTextColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Jika terdaftar, kode dikirim ke",
                color = secondaryTextColor,
                fontSize = 12.sp
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = email,
                color = primaryTextColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Cek folder inbox atau spam.",
                color = secondaryTextColor,
                fontSize = 12.sp
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // =================================================
            // INFORMATION CARD
            // =================================================

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = infoBackgroundColor
            ) {

                Text(
                    text =
                        "Masa berlaku kode tercantum di email. Jika tidak menerima, " +
                                "coba kirim ulang.",

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 18.dp,
                            vertical = 13.dp
                        ),

                    color = SiarabTeal,
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // RESEND BUTTON
            // =================================================

            Button(
                onClick = onResendClick,

                modifier = Modifier
                    .height(44.dp),

                shape = RoundedCornerShape(10.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = resendButtonBackgroundColor,
                    contentColor = secondaryTextColor
                )
            ) {

                Text(
                    text = "Kirim Ulang",
                    fontSize = 12.sp
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // BACK TO LOGIN
            // =================================================

            Button(onClick = onResetClick, colors = ButtonDefaults.buttonColors(containerColor = SiarabTeal)) {
                Text("Masukkan Kode Reset")
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Ingat password? ",
                    color = secondaryTextColor,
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
