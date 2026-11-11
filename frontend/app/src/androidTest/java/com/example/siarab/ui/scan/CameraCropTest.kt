package com.example.siarab.ui.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class CameraCropTest {
    @Test fun cropCorrectsPhysicalRotationAfterSelectingFrame() {
        val cache = ApplicationProvider.getApplicationContext<Context>().cacheDir
        val target = File.createTempFile("camera_rotation", ".jpg", cache)
        val original = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(original)
        val paint = Paint()
        val colors = listOf(Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW)
        listOf(RectF(0f, 0f, 50f, 50f), RectF(50f, 0f, 100f, 50f),
            RectF(0f, 50f, 50f, 100f), RectF(50f, 50f, 100f, 100f)).forEachIndexed { i, rect ->
            paint.color = colors[i]; canvas.drawRect(rect, paint)
        }
        try {
            for (degrees in listOf(0, 90, 180, 270)) {
                val sideways = Bitmap.createBitmap(original, 0, 0, 100, 100, Matrix().apply { setRotate(-degrees.toFloat()) }, true)
                val output = java.io.ByteArrayOutputStream()
                sideways.compress(Bitmap.CompressFormat.JPEG, 100, output)
                cropCameraFrame(output.toByteArray(), Matrix(), Matrix(), RectF(0f, 0f, 100f, 100f), target, degrees)
                val result = BitmapFactory.decodeFile(target.path)
                listOf(25 to 25, 75 to 25, 25 to 75, 75 to 75).forEachIndexed { i, (x, y) ->
                    val actual = result.getPixel(x, y)
                    assertTrue("Incorrect rotation $degrees quadrant $i", kotlin.math.abs(Color.red(actual) - Color.red(colors[i])) < 35 &&
                        kotlin.math.abs(Color.green(actual) - Color.green(colors[i])) < 35 &&
                        kotlin.math.abs(Color.blue(actual) - Color.blue(colors[i])) < 35)
                }
                result.recycle()
                if (sideways !== original) sideways.recycle()
            }
        } finally { original.recycle(); target.delete() }
    }

    @Test fun cropUsesSensorMappingForEveryQuarterTurn() {
        val cache = ApplicationProvider.getApplicationContext<Context>().cacheDir
        val source = File.createTempFile("camera_input", ".jpg", cache)
        val target = File.createTempFile("camera_output", ".jpg", cache)
        try {
            val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val paint = Paint()
            for ((rect, color) in listOf(
                RectF(0f, 0f, 50f, 50f) to Color.RED,
                RectF(50f, 0f, 100f, 50f) to Color.GREEN,
                RectF(0f, 50f, 50f, 100f) to Color.BLUE,
                RectF(50f, 50f, 100f, 100f) to Color.YELLOW,
            )) { paint.color = color; canvas.drawRect(rect, paint) }
            source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }
            bitmap.recycle()
            // Target EXIF may differ from preview when the device is upside down.
            ExifInterface(source.path).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_180.toString())
                saveAttributes()
            }
            val expected = listOf(Color.RED, Color.BLUE, Color.YELLOW, Color.GREEN)
            for ((index, degrees) in listOf(0f, 90f, 180f, 270f).withIndex()) {
                val sensorToView = Matrix().apply { setRotate(degrees, 50f, 50f) }
                cropCameraFrame(source.readBytes(), sensorToView, Matrix(), RectF(5f, 5f, 45f, 45f), target)
                val result = BitmapFactory.decodeFile(target.path)
                assertEquals(40, result.width)
                assertEquals(40, result.height)
                val actual = result.getPixel(20, 20)
                val reference = expected[index]
                assertTrue("wrong red component for $degrees", kotlin.math.abs(Color.red(actual) - Color.red(reference)) < 35)
                assertTrue("wrong green component for $degrees", kotlin.math.abs(Color.green(actual) - Color.green(reference)) < 35)
                assertTrue("wrong blue component for $degrees", kotlin.math.abs(Color.blue(actual) - Color.blue(reference)) < 35)
                result.recycle()
            }
        } finally { source.delete(); target.delete() }
    }
}
