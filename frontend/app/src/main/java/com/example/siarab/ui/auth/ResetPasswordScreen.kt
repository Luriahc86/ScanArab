package com.example.siarab.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.siarab.data.ApiResult
import com.example.siarab.data.ScanArabRepository
import com.example.siarab.ui.admin.AdminPage
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import kotlinx.coroutines.launch

@Composable
fun ResetPasswordScreen(email: String, repository: ScanArabRepository, onBack: () -> Unit, onSuccess: () -> Unit) {
    var token by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    AdminPage("Reset Kata Sandi", onBack) {
        Text("Permintaan reset diterima untuk $email. Jika email terdaftar dan pengiriman tersedia, masukkan kode dari email.")
        OutlinedTextField(token, { token = it }, label = { Text("Kode dari email") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Kata sandi baru (8–72 karakter)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(confirm, { confirm = it }, label = { Text("Konfirmasi kata sandi") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
        ErrorMessage(error)
        info?.let { Text(it) }
        Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
            if (!busy) {
                error = when {
                    token.isBlank() -> "Masukkan kode dari email."
                    password.length !in 8..72 -> "Kata sandi harus 8–72 karakter."
                    password != confirm -> "Konfirmasi kata sandi tidak sama."
                    else -> null
                }
                if (error == null) {
                    busy = true
                    scope.launch {
                        try {
                            when (val result = repository.resetPassword(token, password)) {
                                is ApiResult.Success -> onSuccess()
                                is ApiResult.Failure -> error = result.message
                            }
                        } finally { busy = false }
                    }
                }
            }
        }) { ButtonLoading(busy, "Simpan kata sandi baru") }
        TextButton(enabled = !busy, onClick = {
            if (!busy) {
                busy = true
                error = null
                info = null
                scope.launch {
                    try {
                        when (val result = repository.forgotPassword(email)) {
                            is ApiResult.Success -> info = "Permintaan ulang diterima. Periksa email jika layanan pengiriman tersedia."
                            is ApiResult.Failure -> error = result.message
                        }
                    } finally { busy = false }
                }
            }
        }) { Text("Minta kode lagi") }
    }
}
