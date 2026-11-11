package com.example.siarab.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.siarab.data.*
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.components.InlineLoading
import com.example.siarab.ui.model.formatPersonName
import com.example.siarab.ui.model.personNameError
import kotlinx.coroutines.launch

@Composable
fun AdminAccountsScreen(repository: ScanArabRepository, onBack: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(1) }
    var searchDraft by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var data by remember { mutableStateOf<PageDto<UserDto>?>(null) }
    var loadedQuery by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var deleting by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<UserDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<UserDto?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(page, search, refresh) {
        loading = true
        error = null
        val requestedQuery = page to search
        if (loadedQuery != requestedQuery) data = null
        try {
            when (val result = repository.adminUsers(page, search)) {
                is ApiResult.Success -> { data = result.data; loadedQuery = requestedQuery }
                is ApiResult.Failure -> error = result.message
            }
        } finally { loading = false }
    }
    if (editorOpen) {
        AdminAccountEditor(repository, editing, onBack = { editorOpen = false }, onSaved = {
            editorOpen = false
            notice = "Akun berhasil disimpan."
            refresh++
        })
        return
    }
    AdminPage("Manajemen Akun", onBack) {
        Text("Kelola akun pengguna. Akun admin dilindungi dari perubahan di halaman ini.")
        OutlinedTextField(searchDraft, { searchDraft = it.take(100) }, label = { Text("Cari nama, email, atau username") },
            singleLine = true, enabled = !deleting, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { search = searchDraft.trim(); page = 1; refresh++ }, enabled = !loading && !deleting) { Text("Cari") }
            OutlinedButton(onClick = { refresh++ }, enabled = !loading && !deleting) { Text("Muat ulang") }
        }
        Button(onClick = { editing = null; editorOpen = true }, enabled = !deleting, modifier = Modifier.fillMaxWidth()) { Text("Tambah akun user") }
        ErrorMessage(error)
        notice?.let { Text(it) }
        if (loading) InlineLoading()
        if (!loading && error == null && data?.items?.isEmpty() == true) Text("Tidak ada akun untuk pencarian ini.")
        data?.items?.forEach { user ->
            key(user.id) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(user.fullName?.ifBlank { null } ?: user.username, style = MaterialTheme.typography.titleMedium)
                        Text(user.email)
                        Text("Username: ${user.username}")
                        Text(if (user.isActive) "Aktif" else "Nonaktif")
                        if (user.role == "admin" || user.isAdmin == true) Text("Admin · dilindungi")
                        else if (user.role == "user" || (user.role == null && user.isAdmin == false)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { editing = user; editorOpen = true }, enabled = !loading && !deleting) { Text("Edit") }
                                TextButton(onClick = { pending = user }, enabled = user.isActive && !loading && !deleting) { Text("Nonaktifkan") }
                            }
                        }
                    }
                }
            }
        }
        data?.pagination?.let { pagination ->
            Text("Halaman ${pagination.currentPage} / ${pagination.totalPages.coerceAtLeast(1)} · ${pagination.totalItems} akun")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { page-- }, enabled = page > 1 && !loading && !deleting) { Text("Sebelumnya") }
                OutlinedButton(onClick = { page++ }, enabled = page < pagination.totalPages && !loading && !deleting) { Text("Berikutnya") }
            }
        }
    }
    pending?.let { user ->
        AlertDialog(onDismissRequest = { if (!deleting) pending = null },
            title = { Text("Nonaktifkan ${user.username}?") },
            text = { Text("Akses login akan dinonaktifkan dan sesi akun dicabut. Data pengguna tetap tersimpan.") },
            confirmButton = {
                TextButton(enabled = !deleting, onClick = deactivate@ {
                    if (deleting) return@deactivate
                    deleting = true
                    error = null
                    scope.launch {
                        try {
                            when (val result = repository.deactivateUser(user.id)) {
                                is ApiResult.Success -> { notice = "Akun dinonaktifkan."; refresh++ }
                                is ApiResult.Failure -> error = result.message
                            }
                            pending = null
                        } finally { deleting = false }
                    }
                }) { ButtonLoading(deleting, "Nonaktifkan") }
            }, dismissButton = { TextButton(onClick = { pending = null }, enabled = !deleting) { Text("Batal") } })
    }
}

@Composable
private fun AdminAccountEditor(repository: ScanArabRepository, initial: UserDto?, onBack: () -> Unit, onSaved: () -> Unit) {
    var email by rememberSaveable { mutableStateOf(initial?.email.orEmpty()) }
    var username by rememberSaveable { mutableStateOf(initial?.username.orEmpty()) }
    var name by rememberSaveable { mutableStateOf(initial?.fullName.orEmpty()) }
    // Passwords stay only in memory; do not save them in the activity state bundle.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var reactivate by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    BackHandler { if (!saving) onBack() }

    AdminPage(if (initial == null) "Tambah akun user" else "Edit akun user", onBack = { if (!saving) onBack() }) {
        ErrorMessage(error)
        OutlinedTextField(name, { name = formatPersonName(it) }, label = { Text("Nama lengkap") }, enabled = !saving, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email *") }, enabled = !saving, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(username, { username = it }, label = { Text("Username *") }, enabled = !saving, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text(if (initial == null) "Password *" else "Password baru (opsional)") },
            enabled = !saving, singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(confirmation, { confirmation = it }, label = { Text("Konfirmasi password") },
            enabled = !saving, singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
        if (initial != null) Text("Kosongkan password jika tidak ingin mengubahnya. Reset password akan mengeluarkan pengguna dari sesi lamanya.")
        if (initial != null && !initial.isActive) Row {
            Checkbox(checked = reactivate, onCheckedChange = { reactivate = it }, enabled = !saving)
            Text("Aktifkan kembali akun", modifier = Modifier.padding(top = 12.dp))
        }
        Button(enabled = !saving, modifier = Modifier.fillMaxWidth(), onClick = save@ {
            if (saving) return@save
            error = when {
                email.trim().isEmpty() -> "Email wajib diisi."
                username.trim().length !in 3..50 -> "Username harus berisi 3–50 karakter."
                personNameError(name) != null -> personNameError(name)
                (initial == null || password.isNotEmpty()) && password.length !in 8..72 -> "Password harus berisi 8–72 karakter."
                password != confirmation -> "Konfirmasi password belum cocok."
                else -> null
            }
            if (error == null) {
                saving = true
                scope.launch {
                    try {
                        val result = if (initial == null) {
                            repository.createAdminUser(AdminUserCreateBody(email.trim(), username.trim(), password, name.trim().ifBlank { null }))
                        } else {
                            repository.updateAdminUser(initial.id, AdminUserUpdateBody(
                                email.trim(), username.trim(), name.trim(), password.ifEmpty { null },
                                if (reactivate) true else null
                            ))
                        }
                        when (result) {
                            is ApiResult.Success -> { password = ""; confirmation = ""; onSaved() }
                            is ApiResult.Failure -> error = result.message
                        }
                    } finally { saving = false }
                }
            }
        }) { ButtonLoading(saving, "Simpan akun") }
        OutlinedButton(onClick = onBack, enabled = !saving, modifier = Modifier.fillMaxWidth()) { Text("Batal") }
    }
}
