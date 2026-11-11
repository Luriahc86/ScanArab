package com.example.siarab.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max

// =============================================================
// UTILITAS FOTO
// =============================================================

// Sisi terpanjang foto yang dikirim ke server. Backend membatasi 5 MB,
// dan foto kamera asli (4000px lebih) bisa melewati batas itu.
private const val UploadMaxSize = 2048
private const val UploadJpegQuality = 90

// Decode foto dengan ukuran diperkecil, lalu putar sesuai EXIF karena
// CameraX menyimpan orientasi di EXIF, bukan memutar pikselnya.
fun loadScaledBitmap(context: Context, uri: Uri, maxSize: Int): Bitmap? = runCatching {
    val resolver = context.contentResolver

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (max(bounds.outWidth, bounds.outHeight) / (sampleSize * 2) >= maxSize) {
        sampleSize *= 2
    }

    val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
    } ?: return null

    val degrees = runCatching {
        resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    }.getOrDefault(0f)

    val longest = max(decoded.width, decoded.height)
    val scale = if (longest > maxSize) maxSize.toFloat() / longest else 1f

    if (degrees == 0f && scale == 1f) {
        decoded
    } else {
        val matrix = Matrix().apply {
            postScale(scale, scale)
            postRotate(degrees)
        }
        Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    }
}.getOrNull()

// ---------------------------------------------------------
// THUMBNAIL RIWAYAT
// ---------------------------------------------------------
// Server tidak menyimpan foto, jadi thumbnail kecil disimpan di HP
// dengan nama sesuai scan_id dari POST /recognize.

private const val ThumbnailMaxSize = 320

private fun thumbnailFile(context: Context, scanId: Int): File =
    File(File(context.filesDir, "scan_thumbs"), "$scanId.jpg")

fun saveScanThumbnail(context: Context, scanId: Int, photoUri: Uri) {
    runCatching {
        val bitmap = loadScaledBitmap(context, photoUri, ThumbnailMaxSize) ?: return
        val file = thumbnailFile(context, scanId)
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
    }
}

fun scanThumbnailUri(context: Context, scanId: Int): String? =
    thumbnailFile(context, scanId).takeIf { it.exists() }?.let { Uri.fromFile(it).toString() }

fun deleteScanThumbnail(context: Context, scanId: Int) {
    thumbnailFile(context, scanId).delete()
}

// Foto siap kirim ke POST /recognize: JPEG, sudah diputar tegak dan diperkecil.
fun loadImageForUpload(context: Context, uri: Uri): ByteArray? {
    val bitmap = loadScaledBitmap(context, uri, UploadMaxSize) ?: return null
    return ByteArrayOutputStream().use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, UploadJpegQuality, out)
        out.toByteArray()
    }
}

// PNG mempertahankan transparansi gambar soal matching.
fun loadMatchingImageForUpload(context: Context, uri: Uri): ByteArray? {
    val bitmap = loadScaledBitmap(context, uri, UploadMaxSize) ?: return null
    return ByteArrayOutputStream().use { out ->
        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) return null
        out.toByteArray()
    }
}
