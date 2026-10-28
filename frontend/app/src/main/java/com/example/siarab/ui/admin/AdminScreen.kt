package com.example.siarab.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.PeopleAlt
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.theme.ScanArabTheme
import com.example.siarab.ui.theme.BalooBhaijaan2
import com.example.siarab.ui.components.ScanArabMark
import com.example.siarab.ui.components.ScanArabWordmark
import com.example.siarab.ui.components.ErrorMessage
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.siarab.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminScreen(repository: ScanArabRepository, onLogout: () -> Unit) {
    val colors = ScanArabTheme.colors
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var accountsTab by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<QuestionDto>>(emptyList()) }
    var accounts by remember { mutableStateOf<List<UserDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var revision by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf(false) }
    var editId by remember { mutableStateOf<Int?>(null) }
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var third by remember { mutableStateOf("") }
    var quizType by remember { mutableStateOf("multiple_choice") }
    var editQuizType by remember { mutableStateOf("multiple_choice") }
    val visibleQuestions = questions.filter { it.quizType == quizType }
    var deleteId by remember { mutableStateOf<Int?>(null) }
    var imageId by remember { mutableStateOf<Int?>(null) }
    var pendingImage by remember { mutableStateOf<ByteArray?>(null) }
    val currentImage = questions.find { it.id == editId }?.imageUrl
    val formPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            loading = true
            val bytes = withContext(Dispatchers.IO) { loadImageForUpload(context, uri) }
            if (bytes == null) message = "Gambar tidak dapat dibaca. Pilih ulang."
            else { pendingImage = bytes; message = null }
            loading = false
        }
    }

    LaunchedEffect(revision, accountsTab) {
        loading = true
        message = null
        if (accountsTab) when (val result = repository.adminAccounts()) {
            is ApiResult.Success -> accounts = result.data
            is ApiResult.Failure -> message = result.message
        } else when (val result = repository.adminQuestions()) {
            is ApiResult.Success -> questions = result.data
            is ApiResult.Failure -> message = result.message
        }
        loading = false
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val id = imageId
        if (uri != null && id != null) scope.launch {
            loading = true
            val bytes = withContext(Dispatchers.IO) { loadImageForUpload(context, uri) }
            if (bytes == null) message = "Gambar tidak dapat dibaca. Pilih ulang."
            else when (val result = repository.uploadQuestionImage(id, bytes)) {
                is ApiResult.Success -> revision++
                is ApiResult.Failure -> message = result.message
            }
            loading = false
        }
    }

    fun openEditor(id: Int?, a: String = "", b: String = "", c: String = "") {
        editId = id; first = a; second = b; third = c; editQuizType = quizType
        pendingImage = null; message = null; editing = true
    }

    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Surface(
                color = colors.primary,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        ScanArabMark(size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        ScanArabWordmark(fontSize = 24.sp, onDark = true)
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = onLogout, enabled = !loading,
                            modifier = Modifier.background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Keluar dari akun", tint = Color.White)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Panel Admin", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Kelola soal dan akun pembelajar", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                }
            }
            Column(Modifier.weight(1f).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminTab("Soal", Icons.AutoMirrored.Rounded.MenuBook, !accountsTab, !loading, Modifier.weight(1f)) { accountsTab = false }
                    AdminTab("Akun", Icons.Rounded.PeopleAlt, accountsTab, !loading, Modifier.weight(1f)) { accountsTab = true }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (accountsTab) "Manajemen Akun" else "Manajemen Soal", style = MaterialTheme.typography.titleLarge)
                    Text(if (accountsTab) "${accounts.size} akun user • Akun admin dilindungi"
                        else "${questions.size}/70 soal • Target bank: 40–70 soal",
                        style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
                if (!accountsTab) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = quizType == "multiple_choice", enabled = !loading,
                            onClick = { quizType = "multiple_choice" }, label = { Text("Pilihan Ganda", style = MaterialTheme.typography.labelMedium) })
                        FilterChip(selected = quizType == "matching_image", enabled = !loading,
                            onClick = { quizType = "matching_image" }, label = { Text("Matching Gambar", style = MaterialTheme.typography.labelMedium) })
                    }
                    Text("${visibleQuestions.size} soal ${if (quizType == "multiple_choice") "pilihan ganda" else "matching gambar"}", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                } else {
                    Text("Kelola penghapusan akun user. Akun baru dibuat melalui pendaftaran.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
                if (!loading && message == null && !accountsTab && questions.size < 40) {
                    Text("Bank soal kurang dari target 40 soal.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!accountsTab) Button(
                        onClick = { openEditor(null) }, enabled = !loading && questions.size < 70,
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah soal")
                    }
                    TextButton(onClick = { revision++ }, enabled = !loading) { Text("Muat ulang") }
                }
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                ErrorMessage(message)
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!loading && message == null && (if (accountsTab) accounts.isEmpty() else visibleQuestions.isEmpty())) {
                        item {
                            Text(if (accountsTab) "Belum ada akun user." else "Belum ada soal. Tambahkan soal pertama.",
                                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 16.dp))
                        }
                    }
                    if (accountsTab) items(accounts, key = { it.id }) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            border = BorderStroke(1.dp, colors.border), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(user.fullName ?: user.username, style = MaterialTheme.typography.titleMedium)
                                Text(user.email, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                Text("@${user.username} • ${if (user.isActive) "Aktif" else "Nonaktif"}")
                                Row {
                                    TextButton(enabled = !loading, onClick = { deleteId = user.id }) { Text("Hapus", color = colors.coral) }
                                }
                            }
                        }
                    } else items(visibleQuestions, key = { it.id }) { q ->
                        Card(
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            border = BorderStroke(1.dp, colors.border), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(q.arabic, fontFamily = BalooBhaijaan2, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                if (q.quizType == "multiple_choice") Text("${q.phonetic.orEmpty()} • ${q.meaning}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                if (q.quizType == "matching_image" && q.imageUrl == null) {
                                    Text("Belum ada gambar. Unggah gambar agar soal tersedia di kuis.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                }
                                q.imageUrl?.let { com.example.siarab.ui.components.ServerImage(it, q.meaning) }
                                Row {
                                    TextButton(enabled = !loading, onClick = { openEditor(q.id, q.arabic, q.meaning, q.phonetic.orEmpty()) }) { Text("Lihat / Edit") }
                                    TextButton(enabled = !loading, onClick = { deleteId = q.id }) { Text("Hapus", color = colors.coral) }
                                }
                                Row {
                                    TextButton(enabled = !loading, onClick = { imageId = q.id; picker.launch("image/*") }) { Text(if (q.imageUrl == null) "Unggah gambar" else "Ganti gambar") }
                                    if (q.imageUrl != null) TextButton(enabled = !loading, onClick = {
                                        scope.launch {
                                            loading = true
                                            when (val result = repository.deleteQuestionImage(q.id)) {
                                                is ApiResult.Success -> revision++
                                                is ApiResult.Failure -> message = result.message
                                            }
                                            loading = false
                                        }
                                    }) { Text("Hapus gambar", color = colors.coral) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    if (editing) AlertDialog(
        containerColor = colors.surface, shape = RoundedCornerShape(24.dp),
        onDismissRequest = { if (!loading) editing = false },
        title = { Text("${if (editId == null) "Tambah" else "Edit"} soal") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), value = first, onValueChange = { first = it }, label = { Text("Teks Arab") }, enabled = !loading)
                if (editQuizType == "matching_image") {
                    val bitmap = remember(pendingImage) {
                        pendingImage?.let { android.graphics.BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
                    }
                    if (bitmap != null) Image(bitmap, "Gambar pasangan", Modifier.fillMaxWidth().height(140.dp))
                    else currentImage?.let { com.example.siarab.ui.components.ServerImage(it, "Gambar pasangan") }
                    OutlinedButton(enabled = !loading, onClick = { formPicker.launch("image/*") }) {
                        Text(if (pendingImage != null || currentImage != null) "Ganti gambar" else "Pilih gambar")
                    }
                    Text("Pasangkan tulisan Arab ini dengan gambar yang dipilih.", style = MaterialTheme.typography.bodySmall)
                } else {
                    OutlinedTextField(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), value = second, onValueChange = { second = it }, label = { Text("Arti Indonesia / jawaban") }, enabled = !loading)
                    OutlinedTextField(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), value = third, onValueChange = { third = it }, label = { Text("Transliterasi") }, enabled = !loading)
                    Text("Pilihan jawaban pengecoh dibuat otomatis dari bank soal pilihan ganda.", style = MaterialTheme.typography.bodySmall)
                }
                ErrorMessage(message)
            }
        },
        confirmButton = {
            TextButton(enabled = !loading && first.isNotBlank() && (if (editQuizType == "matching_image") pendingImage != null || currentImage != null else second.isNotBlank()), onClick = {
                scope.launch {
                    loading = true
                    val result = repository.saveQuestion(editId, QuestionBody(first.trim(), if (editQuizType == "matching_image") "" else second.trim(), if (editQuizType == "matching_image") null else third.trim(), editQuizType))
                    when (result) {
                        is ApiResult.Success -> {
                            editId = result.data.id
                            questions = questions.filterNot { it.id == result.data.id } + result.data
                            val bytes = pendingImage
                            val upload = if (bytes != null) repository.uploadQuestionImage(result.data.id, bytes) else null
                            if (upload is ApiResult.Failure) {
                                message = "Tulisan tersimpan, tetapi gambar gagal diunggah. Coba Simpan lagi: ${upload.message}"
                            } else {
                                pendingImage = null; quizType = editQuizType; editing = false; revision++
                            }
                        }
                        is ApiResult.Failure -> message = result.message
                    }
                    loading = false
                }
            }) { Text(if (loading) "Menyimpan…" else "Simpan") }
        },
        dismissButton = { TextButton(enabled = !loading, onClick = { editing = false }) { Text("Batal") } }
    )
    deleteId?.let { id ->
        AlertDialog(containerColor = colors.surface, shape = RoundedCornerShape(24.dp), onDismissRequest = { if (!loading) deleteId = null }, title = { Text("Hapus ${if (accountsTab) "akun" else "soal"}?") },
            text = { Text(if (accountsTab) "Akun dan riwayat belajarnya akan dihapus. Tindakan ini tidak dapat dibatalkan." else "Soal dan gambarnya akan dihapus dari bank soal user.") },
            confirmButton = { TextButton(enabled = !loading, onClick = {
                scope.launch {
                    loading = true
                    when (val result = if (accountsTab) repository.deleteAccount(id) else repository.deleteQuestion(id)) {
                        is ApiResult.Success -> revision++
                        is ApiResult.Failure -> message = result.message
                    }
                    deleteId = null; loading = false
                }
            }) { Text("Hapus", color = colors.coral) } },
            dismissButton = { TextButton(enabled = !loading, onClick = { deleteId = null }) { Text("Batal") } })
    }
}


@Composable
private fun AdminTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = ScanArabTheme.colors
    Surface(
        onClick = onClick, enabled = enabled, selected = selected,
        modifier = modifier, shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.primarySoft else colors.surface,
        contentColor = if (selected) colors.primary else colors.textSecondary,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.border)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
