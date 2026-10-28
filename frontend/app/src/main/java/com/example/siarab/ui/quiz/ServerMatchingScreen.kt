package com.example.siarab.ui.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.siarab.data.*
import kotlinx.coroutines.launch

@Composable
fun ServerMatchingScreen(
    repository: ScanArabRepository,
    darkTheme: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var items by remember { mutableStateOf<List<MatchingItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var pending by remember { mutableStateOf<List<QuizAnswerBody>?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    suspend fun save(answers: List<QuizAnswerBody>) {
        pending = answers
        saving = true
        when (val result = repository.submitQuiz(answers)) {
            is ApiResult.Success -> { pending = null; error = null }
            is ApiResult.Failure -> { pending = answers; error = "Hasil belum tersimpan: ${result.message}" }
        }
        saving = false
    }
    LaunchedEffect(attempt) {
        loading = true
        error = null
        when (val result = repository.matchingQuestions()) {
            is ApiResult.Success -> items = result.data.map { MatchingItem(it.id, it.arabic, "", "", it.imageUrl!!) }
            is ApiResult.Failure -> error = result.message
        }
        loading = false
    }
    if (loading || items.size < 4) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Mencocokkan kata dan gambar", style = MaterialTheme.typography.headlineSmall)
            if (loading) CircularProgressIndicator()
            else {
                Text(error ?: "Belum cukup soal bergambar. Admin perlu mengunggah gambar untuk minimal 4 soal.")
                Button(onClick = { attempt++ }) { Text("Muat ulang") }
            }
            TextButton(onClick = onBackClick) { Text("Kembali") }
        }
    } else {
        MatchingKataGambarScreen(darkTheme, items, onFinished = { answers ->
            scope.launch { save(answers.map { QuizAnswerBody(it.key, "matching_image", it.value.toString()) }) }
        }, onBackClick, onHomeClick, onHistoryClick, onTakePhotoClick, onQuizClick, onProfileClick)
        if (pending != null) AlertDialog(onDismissRequest = {}, title = { Text("Hasil kuis") },
            text = { Text(if (saving) "Menyimpan hasil..." else error.orEmpty()) },
            confirmButton = { TextButton(enabled = !saving, onClick = { scope.launch { pending?.let { save(it) } } }) { Text("Coba simpan lagi") } },
            dismissButton = { TextButton(enabled = !saving, onClick = { pending = null }) { Text("Tutup") } })
    }
}
