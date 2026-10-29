package com.example.siarab.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.admin.AdminPage
import com.example.siarab.ui.theme.ScanArabTheme

/** Matching tidak boleh dinilai sebagai arti/transliterasi. Kontrak pasangan gambar belum tersedia. */
@Composable
fun MatchingKataGambarScreen(
    darkTheme: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(ScanArabTheme.colors.background)) {
        Box(Modifier.weight(1f)) {
            AdminPage("Matching Gambar", onBackClick) {
                Text("Matching gambar belum tersedia.", style = MaterialTheme.typography.titleMedium)
                Text("Kuis membutuhkan sedikitnya 4 soal bergambar dari server. Jumlahnya belum dapat diperiksa karena layanan soal gambar belum tersedia.", color = ScanArabTheme.colors.textSecondary)
                Text("Silakan kembali ke pilihan ganda untuk berlatih.", color = ScanArabTheme.colors.textSecondary)
                Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) { Text("Kembali ke kuis") }
            }
        }
        SiARABBottomBar(selectedItem = "quiz", darkTheme = darkTheme,
            onHomeClick = onHomeClick, onHistoryClick = onHistoryClick,
            onTakePhotoClick = onTakePhotoClick, onQuizClick = onQuizClick, onProfileClick = onProfileClick)
    }
}
