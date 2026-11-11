package com.example.siarab.ui.auth

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.siarab.ui.theme.ScanArabTheme
import com.example.siarab.data.ApiResult
import com.example.siarab.data.ScanArabRepository
import com.example.siarab.data.StoredUser
import com.example.siarab.ui.components.ErrorMessage
import kotlinx.coroutines.launch

@Composable
fun SessionCheckScreen(repository: ScanArabRepository, onReady: (StoredUser?) -> Unit) {
    var attempt by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(attempt) {
        busy = true
        error = null
        try {
            if (!repository.isLoggedIn) onReady(null)
            else when (val result = repository.refreshProfile()) {
                is ApiResult.Success -> onReady(result.data)
                is ApiResult.Failure -> {
                    if (!repository.isLoggedIn) onReady(null)
                    else error = result.message
                }
            }
        } finally { busy = false }
    }
    val colors = ScanArabTheme.colors
    Box(Modifier.fillMaxSize().background(colors.background).padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (busy) {
                CircularProgressIndicator(color = colors.primary)
                Text("Memeriksa sesi akun…", color = colors.textPrimary, textAlign = TextAlign.Center)
            }
            ErrorMessage(error)
            if (!busy && error != null) {
                Text("Sesi belum dapat diperiksa. Data login tetap tersimpan.", color = colors.textPrimary, textAlign = TextAlign.Center)
                Button(onClick = { attempt++ }) { Text("Coba lagi") }
                TextButton(onClick = {
                    if (!busy) {
                        busy = true
                        scope.launch { repository.logout(); onReady(null) }
                    }
                }) { Text("Keluar dari akun") }
            }
        }
    }
}
