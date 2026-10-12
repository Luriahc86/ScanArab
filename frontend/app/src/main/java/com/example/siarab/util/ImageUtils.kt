package com.example.siarab.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.File

// =============================================================
// IMAGE UTILS
// =============================================================

object ImageUtils {

    // Batas backend MAX_UPLOAD_MB bawaan 5 MB; beri sedikit ruang.
    private const val MAX_UPLOAD_BYTES = (4.5 * 1024 * 1024).toInt()

    data class UploadImage(
        val bytes: ByteArray,
        val mimeType: String,
        val fileName: String
    )

    /**
     * Membaca foto untuk dikirim ke /recognize. Foto asli dikirim apa
     * adanya (backend tidak melakukan preprocessing, semua di sisi ML);
     * hanya dikecilkan bila melebihi batas ukuran upload.
     */
    fun readForUpload(context: Context, uri: Uri): UploadImage {
        val original = context.contentResolver.openInputStream(uri)
            ?.use { it.readBytes() }
            ?: error("Foto tidak bisa dibaca")

        val mime = context.contentResolver.getType(uri)
            ?: if (uri.toString().endsWith(".png", ignoreCase = true)) "image/png" else "image/jpeg"

        if (original.size <= MAX_UPLOAD_BYTES && (mime == "image/jpeg" || mime == "image/png")) {
            val extension = if (mime == "image/png") "png" else "jpg"
            return UploadImage(original, mime, "scan.$extension")
        }

        // Terlalu besar / format lain (HEIC, WEBP): ubah ke JPEG.
        var maxDimension = 3000
        var bytes: ByteArray
        do {
            val bitmap = loadBitmap(context, uri, maxDimension)
                ?: error("Foto tidak bisa dibaca")
            bytes = ByteArrayOutputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                out.toByteArray()
            }
            maxDimension = (maxDimension * 0.75).toInt()
        } while (bytes.size > MAX_UPLOAD_BYTES && maxDimension > 800)

        return UploadImage(bytes, "image/jpeg", "scan.jpg")
    }

    /**
     * Membaca bitmap dengan orientasi sesuai EXIF dan sisi terpanjang
     * maksimal [maxDimension] supaya hemat memori.
     */
    fun loadBitmap(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }

            var sampleSize = 1
            while (
                bounds.outWidth / (sampleSize * 2) >= maxDimension ||
                bounds.outHeight / (sampleSize * 2) >= maxDimension
            ) {
                sampleSize *= 2
            }

            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(
                    it,
                    null,
                    BitmapFactory.Options().apply { inSampleSize = sampleSize }
                )
            } ?: return null

            val rotation = context.contentResolver.openInputStream(uri)?.use {
                when (
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val rotated =
                if (rotation == 0f) bitmap
                else Bitmap.createBitmap(
                    bitmap, 0, 0, bitmap.width, bitmap.height,
                    Matrix().apply { postRotate(rotation) }, true
                )

            val longest = maxOf(rotated.width, rotated.height)
            if (longest <= maxDimension) rotated
            else {
                val scale = maxDimension.toFloat() / longest
                Bitmap.createScaledBitmap(
                    rotated,
                    (rotated.width * scale).toInt(),
                    (rotated.height * scale).toInt(),
                    true
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    // ---------------------------------------------------------
    // THUMBNAIL RIWAYAT
    // ---------------------------------------------------------
    // Backend tidak menyimpan foto scan. Thumbnail disimpan di HP dan
    // dicocokkan dengan scan_id dari respons /recognize.

    private fun thumbnailFile(context: Context, scanId: Int): File =
        File(File(context.filesDir, "scan_thumbnails"), "$scanId.jpg")

    fun saveThumbnail(context: Context, uri: Uri, scanId: Int) {
        val bitmap = loadBitmap(context, uri, 512) ?: return
        val file = thumbnailFile(context, scanId)
        file.parentFile?.mkdirs()
        file.outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it)
        }
    }

    fun thumbnailUri(context: Context, scanId: Int): String? {
        val file = thumbnailFile(context, scanId)
        return if (file.exists()) Uri.fromFile(file).toString() else null
    }
}
