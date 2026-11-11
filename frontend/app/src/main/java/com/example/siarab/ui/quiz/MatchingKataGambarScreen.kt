package com.example.siarab.ui.quiz

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.siarab.BuildConfig
import com.example.siarab.data.*
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.theme.ScanArabTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

private val pictureClient = OkHttpClient.Builder()
    .resilientReads()
    .connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS)
    .followRedirects(false).followSslRedirects(false).build()

// Images are public uploads, but must come from the configured backend, without sending credentials.
private suspend fun loadMatchingPicture(url: String): Bitmap? = withContext(Dispatchers.IO) {
    val origin = BuildConfig.API_BASE_URL.toHttpUrlOrNull() ?: return@withContext null
    val target = url.toHttpUrlOrNull() ?: return@withContext null
    if (target.scheme != origin.scheme || target.host != origin.host || target.port != origin.port ||
        !target.encodedPath.startsWith("/uploads/")) return@withContext null
    try {
        pictureClient.newCall(Request.Builder().url(target).get().build()).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            val body = response.body ?: return@withContext null
            if (body.contentLength() > 5L * 1024 * 1024) return@withContext null
            val bytes = body.byteStream().use { stream ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (output.size() <= 5 * 1024 * 1024) {
                    val count = stream.read(buffer, 0, minOf(buffer.size, 5 * 1024 * 1024 + 1 - output.size()))
                    if (count < 0) break
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            if (bytes.size > 5 * 1024 * 1024) return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
            var sample = 1
            while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) sample *= 2
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
        }
    } catch (e: CancellationException) { throw e } catch (_: Exception) { null }
}

@Composable
fun MatchingKataGambarScreen(
    darkTheme: Boolean,
    guestMode: Boolean = false,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit,
    loadQuestions: suspend () -> ApiResult<MatchingQuizDto>,
    submitAnswers: suspend (List<MatchingAnswerBody>, String) -> ApiResult<MatchingResultDto>,
    loadPicture: suspend (String) -> Bitmap? = ::loadMatchingPicture
) {
    var attempt by remember { mutableIntStateOf(0) }
    var quiz by remember { mutableStateOf<MatchingQuizDto?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var selectedQuestion by remember { mutableStateOf<Int?>(null) }
    val answers = remember { mutableStateListOf<MatchingAnswerBody>() }
    var submitting by remember { mutableStateOf(false) }
    var submissionError by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var requestKey by remember { mutableStateOf(java.util.UUID.randomUUID().toString()) }
    var result by remember { mutableStateOf<MatchingResultDto?>(null) }
    val pictureReady = remember { mutableStateMapOf<Int, Boolean>() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentLoad by rememberUpdatedState(loadQuestions)
    val currentSubmit by rememberUpdatedState(submitAnswers)

    LaunchedEffect(attempt) {
        loading = true
        loadError = null
        quiz = null
        answers.clear()
        requestKey = java.util.UUID.randomUUID().toString()
        pictureReady.clear()
        selectedQuestion = null
        result = null
        submissionError = null
        feedback = null
        try {
            when (val response = currentLoad()) {
                is ApiResult.Failure -> loadError = response.message
                is ApiResult.Success -> {
                    val data = response.data
                    val questionIds = data.pairs.map { it.questionId }
                    val imageIds = data.images.map { it.imageId }
                    if (questionIds.size !in 4..10 || questionIds.toSet().size != questionIds.size ||
                        imageIds.toSet().size != imageIds.size || imageIds.toSet() != questionIds.toSet()) {
                        loadError = "Data soal gambar tidak lengkap. Coba muat ulang."
                    } else quiz = data
                }
            }
        } finally { loading = false }
    }

    BackHandler(enabled = !submitting) { onBackClick() }
    BackHandler(enabled = submitting) { }

    fun saveAnswers(finalAnswers: List<MatchingAnswerBody>) {
        if (submitting) return
        submitting = true
        submissionError = null
        scope.launch {
            try {
                when (val response = currentSubmit(finalAnswers, requestKey)) {
                    is ApiResult.Success -> result = response.data
                    is ApiResult.Failure -> submissionError = response.message
                }
            } finally { submitting = false }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScanArabTheme.colors.background,
        contentColor = ScanArabTheme.colors.textPrimary
    ) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF2F8FF0))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .clickable(enabled = !submitting, onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali",
                    tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Matching Gambar", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                loading -> {
                    CircularProgressIndicator()
                    Text("Memuat soal...")
                }
                loadError != null -> {
                    ErrorMessage(loadError)
                    Button(onClick = { attempt++ }) { Text("Muat ulang") }
                }
                result != null -> {
                    val score = result!!
                    Text(if (guestMode) "Hasil tidak disimpan" else "Hasil tersimpan", style = MaterialTheme.typography.titleLarge)
                    Text("Pasangan benar: ${score.correct} dari ${quiz!!.pairs.size}")
                    Text("Jumlah percobaan: ${score.total}")
                    Text("Nilai: ${score.score}", style = MaterialTheme.typography.headlineMedium)
                    Text("Rincian jawaban", style = MaterialTheme.typography.titleMedium)
                    val data = quiz!!
                    score.results.forEach { item ->
                        val pair = data.pairs.find { it.questionId == item.questionId }
                        val chosen = data.images.find { it.imageId == item.selectedImageId }
                        val correct = data.images.find { it.imageId == item.correctImageId }
                        Card(colors = CardDefaults.cardColors(
                            containerColor = ScanArabTheme.colors.surfaceVariant,
                            contentColor = ScanArabTheme.colors.textPrimary
                        ), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(pair?.arabic ?: "Soal", style = MaterialTheme.typography.headlineSmall)
                                Text(if (item.isCorrect) "Benar" else "Salah", style = MaterialTheme.typography.titleMedium)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    chosen?.let { image ->
                                        Column(Modifier.weight(1f).height(125.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Pilihanmu")
                                            MatchingPicture(image.imageUrl, image.imageId, loadPicture, onReady = {})
                                        }
                                    }
                                    if (!item.isCorrect) correct?.let { image ->
                                        Column(Modifier.weight(1f).height(125.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Jawaban benar")
                                            MatchingPicture(image.imageUrl, image.imageId, loadPicture, onReady = {})
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Button(onClick = { attempt++ }, modifier = Modifier.fillMaxWidth()) { Text("Main lagi") }
                    OutlinedButton(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) { Text("Kembali ke kuis") }
                }
                submissionError != null || submitting -> {
                    Text(if (submitting) "Menyimpan hasil..." else "Hasil belum terkonfirmasi tersimpan.")
                    if (submitting) CircularProgressIndicator()
                    ErrorMessage(submissionError)
                    if (!submitting) {
                        Text("Periksa koneksi ke laptop, lalu coba simpan lagi.")
                        Button(onClick = { saveAnswers(answers.toList()) }) { Text("Coba simpan lagi") }
                        OutlinedButton(onClick = onBackClick) { Text("Kembali ke kuis") }
                    }
                }
                quiz != null -> {
                    val data = quiz!!
                    val matches = answers.filter { it.questionId == it.selectedImageId }
                    Text("Terpasang ${matches.size} dari ${data.pairs.size}", style = MaterialTheme.typography.titleMedium)
                    Text("Pilih kata Arab, lalu pilih gambar yang sesuai. Jika salah, coba lagi.")
                    feedback?.let { Text(it, color = ScanArabTheme.colors.textPrimary, style = MaterialTheme.typography.titleSmall) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Kata Arab", style = MaterialTheme.typography.titleMedium)
                            data.pairs.forEach { pair ->
                                val match = matches.indexOfFirst { it.questionId == pair.questionId }
                                Card(
                                    modifier = Modifier.fillMaxWidth().height(112.dp)
                                        .clickable(enabled = match < 0) {
                                            selectedQuestion = pair.questionId
                                            feedback = null
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = when {
                                            match >= 0 -> ScanArabTheme.colors.leafSoft
                                            selectedQuestion == pair.questionId -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        contentColor = ScanArabTheme.colors.textPrimary
                                    ),
                                    border = if (match >= 0) BorderStroke(2.dp, ScanArabTheme.colors.leaf) else null
                                ) {
                                    Column(Modifier.fillMaxSize().padding(8.dp),
                                        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(pair.arabic, style = MaterialTheme.typography.headlineSmall)
                                        pair.transliteration?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                        if (match >= 0) Text("Pasangan ${match + 1}", style = MaterialTheme.typography.labelMedium)
                                        else if (selectedQuestion == pair.questionId) Text("Dipilih", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Gambar", style = MaterialTheme.typography.titleMedium)
                            data.images.forEach { image ->
                                val match = matches.indexOfFirst { it.selectedImageId == image.imageId }
                                Card(
                                    modifier = Modifier.fillMaxWidth().height(112.dp)
                                        .clickable(enabled = match < 0 && selectedQuestion != null && pictureReady[image.imageId] == true) {
                                            val questionId = selectedQuestion ?: return@clickable
                                            if (matches.any { it.questionId == questionId || it.selectedImageId == image.imageId }) return@clickable
                                            answers.add(MatchingAnswerBody(questionId, image.imageId))
                                            if (questionId == image.imageId) {
                                                selectedQuestion = null
                                                feedback = "Benar! Pasangan berhasil dicocokkan."
                                                if (matches.size + 1 == data.pairs.size) saveAnswers(answers.toList())
                                            } else {
                                                feedback = "Jawaban salah. Coba pilih gambar lain."
                                                Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (match >= 0) ScanArabTheme.colors.leafSoft else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = ScanArabTheme.colors.textPrimary
                                    ),
                                    border = if (match >= 0) BorderStroke(2.dp, ScanArabTheme.colors.leaf) else null
                                ) {
                                    Column(Modifier.fillMaxSize().padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        MatchingPicture(image.imageUrl, image.imageId, loadPicture,
                                            onReady = { pictureReady[image.imageId] = it })
                                        if (match >= 0) Text("Pasangan ${match + 1}", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (!guestMode) SiARABBottomBar(
            selectedItem = "quiz", darkTheme = darkTheme,
            onHomeClick = { if (!submitting) onHomeClick() },
            onHistoryClick = { if (!submitting) onHistoryClick() },
            onTakePhotoClick = { if (!submitting) onTakePhotoClick() },
            onQuizClick = { if (!submitting) onQuizClick() },
            onProfileClick = { if (!submitting) onProfileClick() }
        )
    }
    }
}

@Composable
private fun ColumnScope.MatchingPicture(
    url: String, imageId: Int, loader: suspend (String) -> Bitmap?, onReady: (Boolean) -> Unit
) {
    var retry by remember(url) { mutableIntStateOf(0) }
    var loading by remember(url, retry) { mutableStateOf(true) }
    val bitmap by produceState<Bitmap?>(null, url, retry) {
        loading = true
        value = try { loader(url) } catch (e: CancellationException) { throw e } catch (_: Exception) { null }
        loading = false
    }
    LaunchedEffect(bitmap, loading) { onReady(!loading && bitmap != null) }
    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        when {
            loading -> CircularProgressIndicator(Modifier.size(24.dp))
            bitmap != null -> Image(bitmap!!.asImageBitmap(), "Gambar pilihan $imageId",
                Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            else -> TextButton(onClick = { retry++ }) { Text("Gagal memuat. Coba lagi") }
        }
    }
}
