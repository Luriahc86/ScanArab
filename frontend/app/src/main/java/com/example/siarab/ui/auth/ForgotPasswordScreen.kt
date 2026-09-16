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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
private val LightInfoBackground = Color(0xFFEAF5F2)
private val LightInfoIconBackground = Color(0xFFDCEFEB)

private val DarkBackground = Color(0xFF101C2B)
private val DarkSurface = Color(0xFF1C2D40)
private val DarkField = Color(0xFF203348)
private val DarkText = Color(0xFFF5F7F6)
private val DarkSecondaryText = Color(0xFF9EACB8)
private val DarkBorder = Color(0xFF34485B)
private val DarkInfoBackground = Color(0xFF163B35)
private val DarkInfoIconBackground = Color(0xFF25473F)
private val DarkDisabledButton = Color(0xFF28394D)


// =============================================================
// FORGOT PASSWORD SCREEN
// =============================================================

@Composable
fun ForgotPasswordScreen(
    darkTheme: Boolean,

    onBackClick: () -> Unit = {},
    onSendResetClick: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {

    var email by remember {
        mutableStateOf("")
    }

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

    val fieldBackgroundColor =
        if (darkTheme) {
            DarkField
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

    val borderColor =
        if (darkTheme) {
            DarkBorder
        } else {
            LightBorder
        }

    val infoBackgroundColor =
        if (darkTheme) {
            DarkInfoBackground
        } else {
            LightInfoBackground
        }

    val infoIconBackgroundColor =
        if (darkTheme) {
            DarkInfoIconBackground
        } else {
            LightInfoIconBackground
        }

    val resetButtonColor =
        if (darkTheme) {
            DarkDisabledButton
        } else {
            Color(0xFFE3DED5)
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
                        text = "Lupa Password?",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(2.dp)
                    )

                    Text(
                        text = "Kami akan kirimkan link reset",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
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
                .padding(
                    horizontal = 24.dp,
                    vertical = 18.dp
                )
        ) {

            // =================================================
            // INFORMATION CARD
            // =================================================

            Surface(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp),

                color = infoBackgroundColor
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
                            .clip(
                                RoundedCornerShape(50.dp)
                            )
                            .background(
                                infoIconBackgroundColor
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

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text =
                            "Masukkan email yang terdaftar dan kami akan\n" +
                                    "mengirimkan tautan untuk mengatur ulang kata sandi\n" +
                                    "kamu.",

                        color = secondaryTextColor,
                        fontSize = 11.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // =================================================
            // EMAIL LABEL
            // =================================================

            Text(
                text = "Email Terdaftar",
                color = primaryTextColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,

                modifier = Modifier.padding(
                    bottom = 6.dp
                )
            )

            // =================================================
            // EMAIL FIELD
            // =================================================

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
                        color = secondaryTextColor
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
                    focusedTextColor = primaryTextColor,
                    unfocusedTextColor = primaryTextColor,

                    focusedContainerColor = fieldBackgroundColor,
                    unfocusedContainerColor = fieldBackgroundColor,

                    focusedBorderColor = SiarabTeal,
                    unfocusedBorderColor = borderColor,

                    cursorColor = SiarabTeal,

                    focusedLeadingIconColor = SiarabTeal,
                    unfocusedLeadingIconColor = secondaryTextColor
                )
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // RESET BUTTON
            // =================================================

            Button(
                onClick = onSendResetClick,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = resetButtonColor,
                    contentColor = secondaryTextColor
                )
            ) {

                Text(
                    text = "Kirim Link Reset",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // =================================================
            // BACK TO LOGIN
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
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