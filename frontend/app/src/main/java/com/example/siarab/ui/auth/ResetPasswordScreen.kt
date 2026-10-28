package com.example.siarab.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.theme.Baloo2

@Composable
fun ResetPasswordScreen(
    darkTheme: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var token by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val background = if (darkTheme) Color(0xFF17152E) else Color(0xFFFFF6DF)
    val surface = if (darkTheme) Color(0xFF221F42) else Color.White
    val text = if (darkTheme) Color(0xFFF7F4FF) else Color(0xFF2B2560)
    val blue = Color(0xFF2F8FF0)
    Column(Modifier.fillMaxSize().background(background).imePadding().verticalScroll(rememberScrollState())) {
        Column(Modifier.fillMaxWidth().background(blue).padding(20.dp)) {
            TextButton(onClick = onBackClick, enabled = !isLoading) { Text("Kembali", color = Color.White) }
            Text("Reset Kata Sandi", fontFamily = Baloo2, fontSize = 24.sp, color = Color.White)
            Text("Gunakan kode dari email reset", color = Color.White)
        }
        Surface(Modifier.padding(20.dp).fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = surface, contentColor = text) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = text, unfocusedTextColor = text,
                    focusedLabelColor = blue, unfocusedLabelColor = text,
                    cursorColor = blue, focusedBorderColor = blue
                )
                OutlinedTextField(token, { token = it }, label = { Text("Kode reset dari email") }, enabled = !isLoading,
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                OutlinedTextField(password, { password = it }, label = { Text("Kata sandi baru") }, enabled = !isLoading,
                    singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                Text("Minimal 8 karakter", fontSize = 12.sp)
                OutlinedTextField(confirmation, { confirmation = it }, label = { Text("Ulangi kata sandi") }, enabled = !isLoading,
                    singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors,
                    isError = confirmation.isNotEmpty() && password != confirmation)
                if (errorMessage != null) Text(errorMessage, color = Color(0xFFFF5757))
                Button(onClick = { onSubmit(token.trim(), password) },
                    enabled = !isLoading && token.isNotBlank() && password.length >= 8 && password == confirmation,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = blue)) {
                    Text(if (isLoading) "Menyimpan..." else "Simpan Kata Sandi")
                }
            }
        }
    }
}
