package com.example.siarab.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.theme.ScanArabTheme

@Composable
fun AdminPage(title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = ScanArabTheme.colors.background, contentColor = ScanArabTheme.colors.textPrimary) {
    Column(Modifier.fillMaxSize().background(ScanArabTheme.colors.background)
        .imePadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onBack != null) IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali")
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, color = ScanArabTheme.colors.textPrimary)
        }
        content()
    }
    }
}

@Composable
fun AdminHomeScreen(name: String, busy: Boolean, onQuestions: () -> Unit, onAccounts: () -> Unit, onLogout: () -> Unit) {
    AdminPage("Panel Admin") {
        Text(name, color = ScanArabTheme.colors.textPrimary)
        listOf(Triple("Manajemen Soal", Icons.Rounded.Quiz, onQuestions), Triple("Manajemen Akun", Icons.Rounded.People, onAccounts)).forEach { (title, icon, action) ->
            Card(onClick = action, enabled = !busy, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(icon, null, tint = ScanArabTheme.colors.primary)
                    Text(title)
                }
            }
        }
        OutlinedButton(onClick = onLogout, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            ButtonLoading(busy, "Keluar dari Akun")
        }
    }
}
