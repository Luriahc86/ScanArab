package com.example.siarab.ui.scan

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.RectF
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot

/** Map the visible scan frame through the shared camera sensor coordinates. */
internal fun cropCameraFrame(jpeg: ByteArray, sensorToView: Matrix, sensorToBuffer: Matrix, frame: RectF, target: File, deviceRotation: Int = 0) {
    require(deviceRotation in listOf(0, 90, 180, 270))
    val viewToSensor = Matrix()
    require(sensorToView.invert(viewToSensor)) { "Invalid preview transform" }
    val viewToBuffer = Matrix().apply { setConcat(sensorToBuffer, viewToSensor) }
    val bufferToView = Matrix()
    require(viewToBuffer.invert(bufferToView)) { "Invalid capture transform" }
    val mapped = RectF(frame)
    viewToBuffer.mapRect(mapped)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0)
    val rect = Rect(
        floor(mapped.left).toInt().coerceIn(0, bounds.outWidth),
        floor(mapped.top).toInt().coerceIn(0, bounds.outHeight),
        ceil(mapped.right).toInt().coerceIn(0, bounds.outWidth),
        ceil(mapped.bottom).toInt().coerceIn(0, bounds.outHeight)
    )
    require(rect.width() > 0 && rect.height() > 0) { "Scan frame lies outside image" }
    // Preserve preview orientation and mirroring, ignoring device-orientation EXIF.
    val vectors = floatArrayOf(1f, 0f, 0f, 1f)
    bufferToView.mapVectors(vectors)
    val xLength = hypot(vectors[0], vectors[1])
    val yLength = hypot(vectors[2], vectors[3])
    require(xLength > 0f && yLength > 0f)
    val orientation = Matrix().apply {
        setValues(floatArrayOf(vectors[0] / xLength, vectors[2] / yLength, 0f,
            vectors[1] / xLength, vectors[3] / yLength, 0f, 0f, 0f, 1f))
        // First align with the locked portrait preview, then compensate for how
        // the physical device was held when the shutter was pressed.
        postRotate(deviceRotation.toFloat())
    }
    val decoder = BitmapRegionDecoder.newInstance(ByteArrayInputStream(jpeg), false)
        ?: error("Cannot read image")
    val cropped = try { decoder.decodeRegion(rect, BitmapFactory.Options()) } finally { decoder.recycle() }
        ?: error("Cannot crop image")
    val upright = try {
        Bitmap.createBitmap(cropped, 0, 0, cropped.width, cropped.height, orientation, true)
    } catch (error: Exception) {
        cropped.recycle()
        throw error
    }
    try {
        target.outputStream().use { check(upright.compress(Bitmap.CompressFormat.JPEG, 95, it)) }
    } finally {
        if (upright !== cropped) upright.recycle()
        cropped.recycle()
    }
}
