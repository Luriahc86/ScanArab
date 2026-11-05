package com.example.siarab.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.IOException

// URL /uploads berada di root server, bukan di dalam prefix /api/v1.
fun resolveQuestionImageUrl(baseUrl: String, value: String?): String? {
    if (value.isNullOrBlank()) return null
    val url = value.toHttpUrlOrNull() ?: baseUrl.toHttpUrlOrNull()?.resolve("/")?.resolve(value)
    return url?.takeIf { it.username.isEmpty() && it.password.isEmpty() }?.toString()
}

internal fun InputStream.readImageBytes(limit: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = read(buffer)
        if (count < 0) break
        if (output.size() + count > limit) throw IOException("Gambar terlalu besar.")
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}

internal fun decodeQuestionBitmap(bytes: ByteArray): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1024) sample *= 2
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
}

suspend fun readQuestionImage(context: Context, uri: String): ApiResult<QuestionImageUpload> = withContext(Dispatchers.IO) {
    try {
        val bytes = context.contentResolver.openInputStream(Uri.parse(uri))?.use { it.readImageBytes(5 * 1024 * 1024) }
            ?: return@withContext ApiResult.Failure("INVALID_IMAGE", "Gambar tidak dapat dibaca. Pilih kembali dari perangkat.")
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val extension = when (bounds.outMimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> null
        }
        if (extension == null || bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            ApiResult.Failure("INVALID_IMAGE", "Pilih gambar JPG, PNG, atau WEBP yang valid.")
        } else ApiResult.Success(QuestionImageUpload(bytes, "question.$extension", bounds.outMimeType))
    } catch (_: IOException) {
        ApiResult.Failure("INVALID_IMAGE", "Gambar tidak dapat dibaca atau melebihi 5 MB. Pilih gambar lain.")
    } catch (_: SecurityException) {
        ApiResult.Failure("IMAGE_PERMISSION", "Akses gambar berakhir. Pilih kembali gambar dari perangkat.")
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        ApiResult.Failure("INVALID_IMAGE", "Gambar tidak dapat dibuka. Pilih kembali gambar dari perangkat.")
    }
}
