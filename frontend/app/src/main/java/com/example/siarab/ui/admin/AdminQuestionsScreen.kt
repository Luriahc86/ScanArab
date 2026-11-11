package com.example.siarab.ui.admin

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.example.siarab.data.*
import com.example.siarab.ui.components.ButtonLoading
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.components.InlineLoading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminQuestionsScreen(repository: ScanArabRepository, onBack: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var page by rememberSaveable { mutableIntStateOf(1) }
    var searchDraft by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var data by remember { mutableStateOf<AdminQuestionPageDto?>(null) }
    var loadedQuery by remember { mutableStateOf<Triple<String, Int, String>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var deleting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<AdminQuestionDto?>(null) }
    var pendingDelete by remember { mutableStateOf<AdminQuestionDto?>(null) }
    val type = if (tab == 0) "multiple_choice" else "matching_image"
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(type, page, search, refresh) {
        loading = true
        error = null
        val requestedQuery = Triple(type, page, search)
        if (loadedQuery != requestedQuery) data = null
        try {
            when (val result = repository.adminQuestions(type, page, search)) {
                is ApiResult.Success -> {
                    data = result.data
                    loadedQuery = requestedQuery
                    if (page > 1 && result.data.items.isEmpty()) page--
                }
                is ApiResult.Failure -> error = result.message
            }
        } finally { loading = false }
    }

    if (editorOpen) {
        AdminQuestionEditor(repository, type, editing,
            onChanged = { refresh++ },
            onBack = { editorOpen = false },
            onSaved = { editorOpen = false; notice = "Soal berhasil disimpan." }
        )
        return
    }

    AdminPage("Manajemen Soal", onBack) {
        data?.summary?.let { summary ->
            Text("Bank soal: ${summary.totalQuestions}/${summary.maximumQuestions}", style = MaterialTheme.typography.titleMedium)
            Text("Pilihan Ganda: ${summary.multipleChoice} · Matching Gambar: ${summary.matchingImage}")
            Text("Target minimal ${summary.minimumQuestions} soal gabungan.")
        }
        TabRow(selectedTabIndex = tab) {
            listOf("Pilihan Ganda", "Matching Gambar").forEachIndexed { index, label ->
                Tab(selected = tab == index, enabled = !deleting,
                    onClick = { tab = index; page = 1; notice = null }, text = { Text(label) })
            }
        }
        OutlinedTextField(searchDraft, { searchDraft = it.take(100) }, label = { Text("Cari soal") },
            singleLine = true, enabled = !deleting, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { search = searchDraft.trim(); page = 1; refresh++ }, enabled = !loading && !deleting) { Text("Cari") }
            OutlinedButton(onClick = { refresh++ }, enabled = !loading && !deleting) { Text("Muat ulang") }
        }
        val bankFull = data?.summary?.let { it.totalQuestions >= it.maximumQuestions } ?: false
        Button(onClick = { editing = null; editorOpen = true }, enabled = !loading && !deleting && !bankFull,
            modifier = Modifier.fillMaxWidth()) { Text("Tambah soal") }
        if (bankFull) Text("Bank soal penuh. Hapus soal yang tidak diperlukan sebelum menambah.")
        ErrorMessage(error)
        notice?.let { Text(it) }
        if (loading) InlineLoading()
        if (!loading && error == null && data?.items?.isEmpty() == true) Text("Belum ada soal untuk pilihan ini.")
        data?.items?.forEach { question ->
            key(question.id) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(question.arabic, style = MaterialTheme.typography.headlineSmall)
                        question.meaning?.let { Text(it) }
                        question.transliteration?.let { Text(it) }
                        if (question.type == "matching_image") {
                            if (question.imageUrl == null) Text("Gambar belum diunggah; soal belum tersedia untuk kuis.")
                            else TextButton(onClick = {
                                runCatching { uriHandler.openUri(question.imageUrl) }
                                    .onFailure { error = "Gambar tidak dapat dibuka." }
                            }) { Text("Lihat gambar") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { editing = question; editorOpen = true }, enabled = !loading && !deleting) { Text("Edit") }
                            TextButton(onClick = { pendingDelete = question }, enabled = !loading && !deleting) { Text("Hapus") }
                        }
                    }
                }
            }
        }
        data?.pagination?.let { pagination ->
            Text("Halaman ${pagination.currentPage} / ${pagination.totalPages.coerceAtLeast(1)} · ${pagination.totalItems} soal")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { page-- }, enabled = page > 1 && !loading && !deleting) { Text("Sebelumnya") }
                OutlinedButton(onClick = { page++ }, enabled = page < pagination.totalPages && !loading && !deleting) { Text("Berikutnya") }
            }
        }
    }
    pendingDelete?.let { question ->
        AlertDialog(onDismissRequest = { if (!deleting) pendingDelete = null },
            title = { Text("Hapus soal?") }, text = { Text("Soal ${question.arabic} beserta gambarnya akan dihapus permanen.") },
            confirmButton = {
                TextButton(enabled = !deleting, onClick = delete@ {
                    if (deleting) return@delete
                    deleting = true
                    error = null
                    scope.launch {
                        try {
                            when (val result = repository.deleteAdminQuestion(question.id)) {
                                is ApiResult.Success -> { notice = "Soal dihapus."; refresh++ }
                                is ApiResult.Failure -> error = result.message
                            }
                            pendingDelete = null
                        } finally { deleting = false }
                    }
                }) { ButtonLoading(deleting, "Hapus") }
            }, dismissButton = { TextButton(onClick = { pendingDelete = null }, enabled = !deleting) { Text("Batal") } })
    }
}

@Composable
private fun AdminQuestionEditor(
    repository: ScanArabRepository, type: String, initial: AdminQuestionDto?,
    onChanged: () -> Unit, onBack: () -> Unit, onSaved: () -> Unit
) {
    var savedQuestion by rememberSaveable { mutableStateOf(initial) }
    var arabic by rememberSaveable { mutableStateOf(initial?.arabic.orEmpty()) }
    var meaning by rememberSaveable { mutableStateOf(initial?.meaning.orEmpty()) }
    var transliteration by rememberSaveable { mutableStateOf(initial?.transliteration.orEmpty()) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var saving by remember { mutableStateOf(false) }
    var readingImage by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val questionType = savedQuestion?.type ?: type
    val matching = questionType == "matching_image"
    val busy = saving || readingImage
    BackHandler { if (!busy) onBack() }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            readingImage = true
            error = null
            scope.launch {
                try {
                    val bytes = withContext(Dispatchers.IO) { loadMatchingImageForUpload(context, uri) }
                    when {
                        bytes == null -> error = "Gambar tidak dapat dibaca. Pilih gambar lain."
                        bytes.size > 5 * 1024 * 1024 -> error = "Ukuran gambar maksimal 5 MB."
                        else -> imageBytes = bytes
                    }
                } finally { readingImage = false }
            }
        }
    }
    AdminPage(if (savedQuestion == null) "Tambah soal" else "Edit soal", onBack = { if (!busy) onBack() }) {
        Text(if (matching) "Matching Gambar" else "Pilihan Ganda")
        ErrorMessage(error)
        OutlinedTextField(arabic, { arabic = it }, label = { Text("Tulisan Arab *") }, enabled = !busy,
            supportingText = { Text("Maksimal 150 karakter") }, modifier = Modifier.fillMaxWidth())
        if (!matching) OutlinedTextField(meaning, { meaning = it }, label = { Text("Arti Indonesia / jawaban benar *") },
            enabled = !busy, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(transliteration, { transliteration = it }, label = { Text("Transliterasi (opsional)") },
            enabled = !busy, modifier = Modifier.fillMaxWidth())
        if (matching) {
            val preview = remember(imageBytes) {
                imageBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
            }
            if (preview != null) Image(preview, "Gambar soal yang dipilih", Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Fit)
            else savedQuestion?.imageUrl?.let { url ->
                TextButton(onClick = { runCatching { uriHandler.openUri(url) }.onFailure { error = "Gambar tidak dapat dibuka." } }) { Text("Lihat gambar tersimpan") }
            }
            OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, enabled = !busy) {
                ButtonLoading(readingImage, if (imageBytes != null || savedQuestion?.imageUrl != null) "Ganti gambar" else "Pilih gambar *")
            }
            Text("Gambar diperlukan agar soal muncul dalam kuis Matching.")
        }
        Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = save@ {
            if (saving || readingImage) return@save
            error = when {
                arabic.trim().isEmpty() -> "Tulisan Arab wajib diisi."
                arabic.trim().length > 150 -> "Tulisan Arab maksimal 150 karakter."
                !matching && meaning.trim().isEmpty() -> "Jawaban benar wajib diisi."
                meaning.trim().length > 255 -> "Arti Indonesia maksimal 255 karakter."
                transliteration.trim().length > 150 -> "Transliterasi maksimal 150 karakter."
                matching && imageBytes == null && savedQuestion?.imageUrl == null -> "Pilih gambar untuk soal Matching."
                else -> null
            }
            if (error == null) {
                saving = true
                scope.launch {
                    try {
                        when (val result = repository.saveAdminQuestion(savedQuestion?.id, questionType, arabic, meaning, transliteration, imageBytes)) {
                            is ApiResult.Failure -> error = result.message
                            is ApiResult.Success -> {
                                savedQuestion = result.data.question
                                onChanged()
                                if (result.data.imageError != null) {
                                    error = "Teks soal sudah tersimpan. Gambar belum tersimpan: ${result.data.imageError.message} Tekan Simpan untuk mencoba unggah lagi."
                                } else onSaved()
                            }
                        }
                    } finally { saving = false }
                }
            }
        }) { ButtonLoading(saving, "Simpan soal") }
        OutlinedButton(onClick = onBack, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Kembali") }
    }
}
