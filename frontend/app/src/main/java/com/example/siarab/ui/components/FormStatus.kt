package com.example.siarab.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import com.example.siarab.ui.theme.ScanArabTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =============================================================
// STATUS FORM & MUAT DATA
// =============================================================
// Dipakai bersama layar yang memanggil API: kotak pesan error,
// isi tombol saat loading, dan tampilan "gagal memuat".

private val ErrorText = Color(0xFFD93A3F)
private val ErrorBackground = Color(0xFFFFE5E5)
private val Teal = Color(0xFF2F8FF0)

@Composable
fun ErrorMessage(
    message: String?,
    modifier: Modifier = Modifier
) {
    if (message.isNullOrBlank()) return

    Text(
        text = message,
        color = ScanArabTheme.colors.coral,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ScanArabTheme.colors.coralSoft)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    )
}

@Composable
fun ButtonLoading(
    isLoading: Boolean,
    text: String
) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = LocalContentColor.current,
            strokeWidth = 2.dp
        )
    } else {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun InlineLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), color = Teal, strokeWidth = 3.dp)
    }
}

@Composable
fun LoadingOrError(
    isLoading: Boolean,
    errorMessage: String?,
    textColor: Color,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = Teal)
                Text("Memuat...", color = textColor, fontSize = 14.sp)
            }
        } else if (errorMessage != null) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = errorMessage,
                    color = textColor,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) {
                    Text("Coba Lagi")
                }
            }
        }
    }
}
