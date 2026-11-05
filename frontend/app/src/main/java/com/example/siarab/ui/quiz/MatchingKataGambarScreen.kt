package com.example.siarab.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.data.*
import com.example.siarab.ui.components.*
import com.example.siarab.ui.admin.AdminPage
import com.example.siarab.ui.theme.ScanArabTheme
import com.example.siarab.ui.theme.BalooBhaijaan2
import kotlinx.coroutines.launch

@Composable
fun MatchingKataGambarScreen(
    darkTheme: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit,
    loadQuestions: suspend () -> ApiResult<MatchingQuizDto>,
    submitAnswers: suspend (List<MatchingAnswerBody>) -> ApiResult<QuizSubmitDto>
) {
    val state = remember { MatchingQuizState() }
    var attempt by remember { mutableIntStateOf(0) }
    var loadedImages by remember(attempt) { mutableStateOf<Set<Int>>(emptySet()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(attempt) { state.load(loadQuestions) }
    BackHandler(enabled = state.submitting) { }
    fun navigate(action: () -> Unit) { if (!state.submitting) action() }
    val colors = ScanArabTheme.colors
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.weight(1f)) {
            AdminPage("Matching Gambar", { navigate(onBackClick) }) {
                if (state.loading) CircularProgressIndicator()
                ErrorMessage(state.error)
                when {
                    state.result != null -> {
                        val result = state.result!!
                        Text("Hasil tersimpan", style = MaterialTheme.typography.headlineSmall)
                        Text("${result.correct} dari ${result.total} pasangan benar", style = MaterialTheme.typography.titleMedium)
                        Text("Nilai ${result.score}", style = MaterialTheme.typography.headlineMedium)
                        Button(onClick = { attempt++ }, modifier = Modifier.fillMaxWidth()) { Text("Mulai sesi berikutnya") }
                    }
                    state.quiz != null -> {
                        val quiz = state.quiz!!
                        Text("Pilih tulisan Arab, lalu pilih gambar pasangannya. Setiap gambar digunakan satu kali.", color = colors.textSecondary)
                        Text("${state.answers.size} / ${quiz.pairs.size} pasangan dipilih")
                        quiz.pairs.forEach { pair ->
                            val number = quiz.images.indexOfFirst { it.imageId == state.answers[pair.questionId] }.takeIf { it >= 0 }?.plus(1)
                            OutlinedCard(onClick = { state.selectQuestion(pair.questionId) }, enabled = !state.submitting,
                                border = BorderStroke(2.dp, if (state.selectedQuestion == pair.questionId) colors.primary else colors.border),
                                shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pair.arabic, modifier = Modifier.weight(1f), fontFamily = BalooBhaijaan2, fontSize = 26.sp)
                                    Text(number?.let { "Gambar $it" } ?: "Pilih pasangan", Modifier.padding(start = 8.dp).widthIn(max = 110.dp))
                                }
                            }
                        }
                        key(attempt) {
                            quiz.images.chunked(2).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    row.forEach { image ->
                                        val number = quiz.images.indexOf(image) + 1
                                        OutlinedCard(onClick = { state.selectImage(image.imageId) },
                                            enabled = !state.submitting && image.imageId in loadedImages,
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier.weight(1f).semantics { contentDescription = "Pilih gambar $number" }) {
                                            QuestionImage(image.imageUrl, "Gambar $number") { loaded ->
                                                loadedImages = if (loaded) loadedImages + image.imageId else loadedImages - image.imageId
                                            }
                                            Text("Gambar $number", Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                        }
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        Button(onClick = { scope.launch { state.submit(submitAnswers) } },
                            enabled = state.complete && !state.submitting && quiz.images.all { it.imageId in loadedImages },
                            modifier = Modifier.fillMaxWidth()) {
                            ButtonLoading(state.submitting, if (state.error != null) "Coba simpan lagi" else "Simpan hasil")
                        }
                        if (state.error != null) Text("Hasil belum tersimpan. Pilihan pasangan tetap disimpan di layar ini.", color = colors.textSecondary)
                    }
                    !state.loading -> OutlinedButton(onClick = { attempt++ }, modifier = Modifier.fillMaxWidth()) { Text("Muat ulang soal") }
                }
            }
        }
        SiARABBottomBar(selectedItem = "quiz", darkTheme = darkTheme,
            onHomeClick = { navigate(onHomeClick) }, onHistoryClick = { navigate(onHistoryClick) },
            onTakePhotoClick = { navigate(onTakePhotoClick) }, onQuizClick = { navigate(onQuizClick) }, onProfileClick = { navigate(onProfileClick) })
    }
}
