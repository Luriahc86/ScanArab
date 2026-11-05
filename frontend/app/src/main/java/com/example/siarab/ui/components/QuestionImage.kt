package com.example.siarab.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.siarab.BuildConfig
import com.example.siarab.data.decodeQuestionBitmap
import com.example.siarab.data.readImageBytes
import com.example.siarab.data.resolveQuestionImageUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

// Gambar /uploads bersifat publik. Klien ini tidak meneruskan token sesi ke URL gambar.
private val imageClient = OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS)
    .connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).build()

@Composable
fun QuestionImage(source: String?, description: String, modifier: Modifier = Modifier, onLoaded: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    var bitmap by remember(source) { mutableStateOf<Bitmap?>(null) }
    var loading by remember(source) { mutableStateOf(false) }
    var failed by remember(source) { mutableStateOf(false) }
    var attempt by remember(source) { mutableIntStateOf(0) }
    val loadedCallback by rememberUpdatedState(onLoaded)
    LaunchedEffect(source, attempt) {
        bitmap = null
        failed = false
        loadedCallback(false)
        if (source.isNullOrBlank()) return@LaunchedEffect
        loading = true
        try {
            bitmap = withContext(Dispatchers.IO) {
                val bytes = if (source.startsWith("content://")) {
                    context.contentResolver.openInputStream(Uri.parse(source))?.use { it.readImageBytes(5 * 1024 * 1024) }
                } else {
                    val url = resolveQuestionImageUrl(BuildConfig.API_BASE_URL, source)
                        ?: return@withContext null
                    imageClient.newCall(Request.Builder().url(url).header("ngrok-skip-browser-warning", "true").build())
                        .execute().use { response ->
                            if (!response.isSuccessful) null else response.body?.byteStream()?.use { it.readImageBytes(8 * 1024 * 1024) }
                        }
                }
                bytes?.let { decodeQuestionBitmap(it) }
            }
            failed = bitmap == null
            loadedCallback(bitmap != null)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        } finally { loading = false }
    }
    Box(modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
        bitmap?.let { Image(it.asImageBitmap(), description, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
        if (loading) CircularProgressIndicator(Modifier.size(28.dp))
        if (source.isNullOrBlank()) Text("Belum ada gambar")
        if (failed) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Gambar gagal dimuat", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { attempt++ }) { Text("Muat ulang gambar") }
        }
    }
}
