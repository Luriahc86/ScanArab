package com.example.siarab.ui.auth

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.siarab.data.ApiResult
import com.example.siarab.data.ScanArabRepository
import com.example.siarab.data.StoredUser
import com.example.siarab.ui.admin.AdminPage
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
    AdminPage("ScanArab") {
        Text("Memeriksa sesi akun…")
        if (busy) CircularProgressIndicator()
        ErrorMessage(error)
        if (!busy && error != null) {
            Text("Sesi belum dapat diperiksa. Data login tetap tersimpan.")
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
