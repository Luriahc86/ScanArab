package com.example.siarab.ui.admin

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.data.*
import com.example.siarab.ui.components.*
import com.example.siarab.ui.theme.BalooBhaijaan2
import com.example.siarab.ui.theme.ScanArabTheme
import kotlinx.coroutines.launch

@Composable
fun AdminQuestionsScreen(repository: ScanArabRepository, onBack: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var page by rememberSaveable { mutableIntStateOf(1) }
    var attempt by remember { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableStateOf("list") }
    var selectedId by rememberSaveable { mutableIntStateOf(-1) }
    var resultPage by remember { mutableStateOf<QuestionPageDto?>(null) }
    var detail by remember { mutableStateOf<BankQuestionDto?>(null) }
    var loading by remember { mutableStateOf(true) }
    var deleting by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<BankQuestionDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val type = if (tab == 0) QuestionTypes.MULTIPLE_CHOICE else QuestionTypes.MATCHING

    fun showList() { mode = "list"; attempt++ }
    LaunchedEffect(tab, page, attempt, mode, selectedId) {
        // Editor yang direstorasi dengan ID tetap memuat data detail bila diperlukan.
        if (mode == "edit" && (selectedId < 0 || detail != null)) return@LaunchedEffect
        loading = true
        error = null
        try {
            if (mode == "list") {
                resultPage = null
                when (val result = repository.questions(type, page)) {
                    is ApiResult.Success -> resultPage = result.data
                    is ApiResult.Failure -> error = result.message
                }
            } else {
                detail = null
                when (val result = repository.question(selectedId)) {
                    is ApiResult.Success -> detail = result.data
                    is ApiResult.Failure -> error = result.message
                }
            }
        } finally { loading = false }
    }

    if (mode == "edit" && (selectedId < 0 || detail != null)) {
        key(selectedId, type) {
            val editor = rememberSaveable(saver = QuestionEditorState.Saver) { QuestionEditorState(type, detail.takeIf { selectedId >= 0 }) }
            QuestionEditor(editor, repository, onBack = { showList() }, onSaved = {
                message = "Soal berhasil disimpan."
                page = 1
                showList()
            })
        }
        return
    }
    BackHandler(enabled = mode != "list" || deleting) { if (!deleting) showList() }
    AdminPage(if (mode == "list") "Manajemen Soal" else "Detail Soal", { if (!deleting) { if (mode == "list") onBack() else showList() } }) {
        ErrorMessage(error)
        message?.let { Text(it, color = ScanArabTheme.colors.primary) }
        if (loading) CircularProgressIndicator()
        OutlinedButton(onClick = { attempt++ }, enabled = !loading && !deleting) { Text("Muat ulang") }
        if (mode != "list") {
            detail?.let { question ->
                QuestionContent(question)
                Button(onClick = { mode = "edit" }, enabled = !loading && !deleting) { Text("Edit soal") }
                OutlinedButton(onClick = { pending = question }, enabled = !loading && !deleting) { Text("Hapus soal") }
            }
        } else {
            resultPage?.summary?.let { summary ->
                Text("Total bank: ${summary.totalQuestions} / ${summary.maximumQuestions} soal", style = MaterialTheme.typography.titleMedium)
                Text("Pilihan Ganda ${summary.multipleChoice} · Matching Gambar ${summary.matchingImage}")
                if (summary.totalQuestions < summary.minimumQuestions) Text("Bank belum mencapai ${summary.minimumQuestions} soal gabungan.", color = ScanArabTheme.colors.coral)
                if (summary.totalQuestions >= summary.maximumQuestions) Text("Bank penuh. Hapus soal lama untuk menambah soal baru.")
            }
            Text("Acuan 40–70 soal adalah total gabungan kedua jenis, bukan jumlah per sesi kuis.", color = ScanArabTheme.colors.textSecondary)
            TabRow(selectedTabIndex = tab) {
                listOf("Pilihan Ganda", "Matching Gambar").forEachIndexed { index, title ->
                    Tab(selected = tab == index, enabled = !deleting, onClick = { tab = index; page = 1; message = null }, text = { Text(title) })
                }
            }
            val summary = resultPage?.summary
            Button(onClick = { selectedId = -1; detail = null; mode = "edit"; message = null },
                enabled = !loading && !deleting && error == null && summary != null && summary.totalQuestions < summary.maximumQuestions,
                modifier = Modifier.fillMaxWidth()) { Text("Tambah soal") }
            if (!loading && error == null && resultPage?.items?.isEmpty() == true) Text("Belum ada soal pada tab ini.")
            resultPage?.items?.forEach { question ->
                Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuestionContent(question)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { selectedId = question.id; detail = null; mode = "detail"; message = null }, enabled = !loading && !deleting) { Text("Lihat soal") }
                            TextButton(onClick = { pending = question }, enabled = !loading && !deleting) { Text("Hapus soal") }
                        }
                    }
                }
            }
            resultPage?.pagination?.let { pagination ->
                Text("Halaman ${pagination.currentPage} / ${pagination.totalPages.coerceAtLeast(1)}")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { page-- }, enabled = page > 1 && !loading && !deleting) { Text("Sebelumnya") }
                    OutlinedButton(onClick = { page++ }, enabled = page < pagination.totalPages && !loading && !deleting) { Text("Berikutnya") }
                }
            }
        }
    }
    pending?.let { question ->
        AlertDialog(onDismissRequest = { if (!deleting) pending = null }, title = { Text("Hapus soal?") },
            text = { Column { Text("Soal ${question.arabic} beserta gambarnya akan dihapus permanen."); ErrorMessage(error) } },
            confirmButton = { TextButton(enabled = !deleting, onClick = {
                if (!deleting) {
                    deleting = true
                    error = null
                    scope.launch {
                        try {
                            when (val result = repository.deleteQuestion(question.id)) {
                                is ApiResult.Success -> {
                                    pending = null
                                    message = "Soal berhasil dihapus."
                                    if (resultPage?.items?.size == 1 && page > 1) page--
                                    showList()
                                }
                                is ApiResult.Failure -> error = result.message
                            }
                        } finally { deleting = false }
                    }
                }
            }) { ButtonLoading(deleting, "Hapus") } },
            dismissButton = { TextButton(onClick = { pending = null }, enabled = !deleting) { Text("Batal") } })
    }
}

@Composable
private fun QuestionContent(question: BankQuestionDto) {
    Text(question.arabic, fontFamily = BalooBhaijaan2, fontSize = 28.sp)
    if (question.type == QuestionTypes.MATCHING) QuestionImage(question.imageUrl, "Gambar soal ${question.arabic}")
    else {
        Text(question.meaning.orEmpty(), style = MaterialTheme.typography.titleMedium)
        if (!question.transliteration.isNullOrBlank()) Text(question.transliteration)
    }
}

@Composable
private fun QuestionEditor(state: QuestionEditorState, repository: ScanArabRepository, onBack: () -> Unit, onSaved: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { /* Akses sementara masih bisa dipakai. */ }
            state.imageUri = uri.toString()
        }
    }
    BackHandler { if (!state.busy) onBack() }
    AdminPage(if (state.questionId == null) "Tambah Soal" else "Edit Soal", { if (!state.busy) onBack() }) {
        Text(if (state.isMatching) "Matching Gambar" else "Pilihan Ganda", style = MaterialTheme.typography.titleMedium)
        ErrorMessage(state.error)
        if (state.pendingImage) Text("Soal #${state.questionId} sudah tersimpan. Lengkapi gambar pada soal ini.")
        OutlinedTextField(state.arabic, { state.arabic = it }, label = { Text("Tulisan Arab") }, enabled = !state.busy,
            modifier = Modifier.fillMaxWidth(), supportingText = { Text("Maksimal 150 karakter") })
        if (!state.isMatching) {
            OutlinedTextField(state.meaning, { state.meaning = it }, label = { Text("Arti Indonesia (jawaban benar)") }, enabled = !state.busy, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.transliteration, { state.transliteration = it }, label = { Text("Transliterasi (opsional)") }, enabled = !state.busy, modifier = Modifier.fillMaxWidth())
            Text("Opsi jawaban kuis disediakan oleh server.", color = ScanArabTheme.colors.textSecondary)
        } else {
            QuestionImage(state.imageUri ?: state.imageUrl, "Gambar pilihan")
            OutlinedButton(onClick = { picker.launch(arrayOf("image/jpeg", "image/png", "image/webp")) }, enabled = !state.busy) { Text("Pilih gambar dari perangkat") }
            if (state.imageUri != null && state.imageUrl != null) TextButton(onClick = { state.imageUri = null }, enabled = !state.busy) { Text("Gunakan gambar lama") }
            Text("JPG, PNG, atau WEBP · Maksimal 5 MB", color = ScanArabTheme.colors.textSecondary)
        }
        Button(onClick = { scope.launch { if (state.save(repository) { readQuestionImage(context, it) }) onSaved() } }, enabled = !state.busy,
            modifier = Modifier.fillMaxWidth()) { ButtonLoading(state.busy, if (state.pendingImage) "Coba unggah gambar lagi" else "Simpan soal") }
    }
}
