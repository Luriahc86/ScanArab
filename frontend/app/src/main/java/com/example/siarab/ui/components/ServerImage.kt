package com.example.siarab.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.siarab.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

private val imageClient = OkHttpClient()

@Composable
fun ServerImage(path: String, description: String, modifier: Modifier = Modifier.height(140.dp).fillMaxWidth()) {
    var bitmap by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    var failed by remember(path) { mutableStateOf(false) }
    var retry by remember(path) { mutableIntStateOf(0) }
    LaunchedEffect(path, retry) {
        failed = false
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val url = BuildConfig.API_BASE_URL.trimEnd('/') + "/" + path.trimStart('/')
                imageClient.newCall(Request.Builder().url(url).header("ngrok-skip-browser-warning", "true").build()).execute().use {
                    if (!it.isSuccessful) return@use null
                    it.body?.byteStream()?.use { stream -> BitmapFactory.decodeStream(stream)?.asImageBitmap() }
                }
            }.getOrNull()
        }
        failed = bitmap == null
    }
    if (bitmap != null) Image(bitmap!!, description, modifier, contentScale = ContentScale.Fit)
    else if (failed) TextButton(onClick = { retry++ }) { Text("Gambar gagal dimuat. Coba lagi") }
    else Box(modifier) { CircularProgressIndicator() }
}
