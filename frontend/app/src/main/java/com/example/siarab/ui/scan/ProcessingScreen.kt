package com.example.siarab.ui.scan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.theme.Baloo2

private val Background = Color(0xFF100E22)
private val Teal = Color(0xFF2F8FF0)
private val White = Color.White
private val Muted = Color(0xFFABA5D3)
private val ErrorRed = Color(0xFFFF5A5F)

// Tampilan selama POST /recognize berjalan. Proses scan-nya sendiri
// dijalankan oleh AppNavigation; layar ini hanya menampilkan status.
// Kalau gagal, user selalu punya jalan keluar (coba lagi / foto ulang)
// sehingga layar tidak berputar selamanya.
@Composable
fun ProcessingScreen(
    errorMessage: String? = null,
    onRetryClick: () -> Unit = {},
    onRetakeClick: () -> Unit = {}
) {
    BackHandler(onBack = onRetakeClick)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 24.dp, end = 24.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Color(0xFF2D2956),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (errorMessage == null) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(34.dp),
                        color = Teal,
                        trackColor = Color(0xFF3B366A),
                        strokeWidth = 3.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            if (errorMessage == null) {

                Text(
                    text = "Mengenali teks Arab...",
                    color = White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Mohon tunggu sebentar",
                    color = Muted,
                    fontSize = 12.sp
                )

                Text(
                    fontFamily = Baloo2,
                    text = "•••",
                    color = Teal,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

            } else {

                Text(
                    text = "Scan gagal",
                    color = White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = errorMessage,
                    color = Muted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetakeClick,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Foto Ulang", color = White)
                    }

                    Button(
                        onClick = onRetryClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal)
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }
        }

        Text(
            text = "Scan Kosa Kata",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp),
            color = White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
