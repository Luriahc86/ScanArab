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
import com.example.siarab.data.ApiResult
import com.example.siarab.data.PageDto
import com.example.siarab.data.ScanArabRepository
import com.example.siarab.data.UserDto
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.theme.ScanArabTheme
import kotlinx.coroutines.launch

@Composable
fun AdminPage(title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = ScanArabTheme.colors.background, contentColor = ScanArabTheme.colors.textPrimary) {
    Column(Modifier.fillMaxSize().background(ScanArabTheme.colors.background)
        .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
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

@Composable
fun AdminAccountsScreen(repository: ScanArabRepository, onBack: () -> Unit) {
    var page by remember { mutableIntStateOf(1) }
    var attempt by remember { mutableIntStateOf(0) }
    var resultPage by remember { mutableStateOf<PageDto<UserDto>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var deleting by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<UserDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(page, attempt) {
        loading = true
        error = null
        try {
            when (val result = repository.adminUsers(page)) {
                is ApiResult.Success -> resultPage = result.data
                is ApiResult.Failure -> error = result.message
            }
        } finally { loading = false }
    }
    AdminPage("Manajemen Akun", onBack) {
        Text("Akun admin dilindungi. Penghapusan akun user saat ini menonaktifkan akses; data tetap disimpan oleh server.", color = ScanArabTheme.colors.textSecondary)
        ErrorMessage(error)
        message?.let { Text(it, color = ScanArabTheme.colors.primary) }
        OutlinedButton(onClick = { attempt++ }, enabled = !loading && !deleting) { Text("Muat ulang") }
        if (loading) CircularProgressIndicator()
        if (!loading && error == null && resultPage?.items?.isEmpty() == true) Text("Belum ada akun.")
        resultPage?.items?.forEach { user ->
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(user.fullName?.ifBlank { null } ?: user.username, style = MaterialTheme.typography.titleMedium)
                    Text(user.email)
                    Text(if (user.isActive) "Aktif" else "Nonaktif")
                    if (user.role == "admin" || user.isAdmin == true) Text("Admin · dilindungi")
                    else if (user.role == "user" || (user.role == null && user.isAdmin == false)) {
                        OutlinedButton(onClick = { pending = user }, enabled = user.isActive && !loading && !deleting) { Text("Hapus akun") }
                    }
                }
            }
        }
        resultPage?.pagination?.let { pagination ->
            Text("Halaman ${pagination.currentPage} / ${pagination.totalPages.coerceAtLeast(1)} · ${pagination.totalItems} akun")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { page-- }, enabled = page > 1 && !loading && !deleting) { Text("Sebelumnya") }
                OutlinedButton(onClick = { page++ }, enabled = page < pagination.totalPages && !loading && !deleting) { Text("Berikutnya") }
            }
        }
    }
    pending?.let { user ->
        AlertDialog(onDismissRequest = { if (!deleting) pending = null },
            title = { Text("Hapus akun ${user.username}?") },
            text = { Text("Akses akun akan dinonaktifkan dan sesinya dicabut. Data akun tidak dihapus permanen oleh server.") },
            confirmButton = {
                TextButton(enabled = !deleting, onClick = {
                    if (!deleting) {
                        deleting = true
                        error = null
                        scope.launch {
                            try {
                                when (val result = repository.deactivateUser(user.id)) {
                                    is ApiResult.Success -> {
                                        resultPage = resultPage?.copy(items = resultPage!!.items.map { if (it.id == user.id) result.data else it })
                                        message = "Akun berhasil dinonaktifkan."
                                        attempt++
                                    }
                                    is ApiResult.Failure -> error = result.message
                                }
                                pending = null
                            } finally { deleting = false }
                        }
                    }
                }) { ButtonLoading(deleting, "Hapus akun") }
            }, dismissButton = { TextButton(onClick = { pending = null }, enabled = !deleting) { Text("Batal") } })
    }
}

@Composable
fun AdminQuestionsScreen(onBack: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    AdminPage("Manajemen Soal", onBack) {
        Text("Bank soal: jumlah belum tersedia", style = MaterialTheme.typography.titleMedium)
        Text("Acuan 40–70 soal adalah total gabungan Pilihan Ganda dan Matching Gambar.", color = ScanArabTheme.colors.textSecondary)
        TabRow(selectedTabIndex = tab) {
            listOf("Pilihan Ganda", "Matching Gambar").forEachIndexed { index, label ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
            }
        }
        Text("Pengelolaan bank soal belum tersedia. Daftar, jumlah soal, dan perubahan belum dapat dimuat atau disimpan.", color = ScanArabTheme.colors.textSecondary)
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Tambah soal") }
        key(tab) {
            OutlinedTextField(value = "", onValueChange = {}, enabled = false, label = { Text("Tulisan Arab") }, modifier = Modifier.fillMaxWidth())
            if (tab == 0) {
                OutlinedTextField(value = "", onValueChange = {}, enabled = false, label = { Text("Arti Indonesia (jawaban benar)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = "", onValueChange = {}, enabled = false, label = { Text("Transliterasi") }, modifier = Modifier.fillMaxWidth())
                Text("Opsi jawaban kuis berasal dari server.", color = ScanArabTheme.colors.textSecondary)
            } else {
                OutlinedButton(onClick = {}, enabled = false) { Text("Pilih gambar dari perangkat") }
                Text("Unggah gambar belum tersedia.", color = ScanArabTheme.colors.textSecondary)
            }
        }
    }
}
