package com.example.siarab.ui.scan

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.unit.IntSize
import androidx.test.platform.app.InstrumentationRegistry
import com.example.siarab.ui.theme.SIARABTheme
import com.example.siarab.data.loadScaledBitmap
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.concurrent.atomic.AtomicReference

class GalleryCropTest {
    @get:Rule val compose = createComposeRule()

    @Test fun transparentAreasBecomeWhiteForOcr() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val source = File.createTempFile("gallery-transparent", ".png", context.cacheDir)
        val output = File.createTempFile("gallery-opaque", ".jpg", context.cacheDir)
        try {
            val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.TRANSPARENT)
            Canvas(bitmap).drawRect(RectF(30f, 30f, 70f, 70f), Paint().apply { color = Color.BLACK })
            source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            cropGalleryPhoto(context, Uri.fromFile(source), androidx.compose.ui.geometry.Rect(0f, 0f, 1f, 1f), output)
            val result = requireNotNull(BitmapFactory.decodeFile(output.path))
            val corner = result.getPixel(5, 5)
            assertTrue(Color.red(corner) > 240 && Color.green(corner) > 240 && Color.blue(corner) > 240)
            result.recycle()
        } finally { source.delete(); output.delete() }
    }

    @Test fun smallSelectionKeepsResolutionFromOriginalPhoto() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val source = File.createTempFile("gallery-large", ".jpg", context.cacheDir)
        val output = File.createTempFile("gallery-small-crop", ".jpg", context.cacheDir)
        try {
            val original = Bitmap.createBitmap(4096, 512, Bitmap.Config.ARGB_8888)
            original.eraseColor(Color.WHITE)
            source.outputStream().use { original.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            original.recycle()
            cropGalleryPhoto(context, Uri.fromFile(source), androidx.compose.ui.geometry.Rect(0f, 0f, 0.125f, 1f), output)
            val result = requireNotNull(BitmapFactory.decodeFile(output.path))
            assertEquals(512, result.width)
            assertEquals(512, result.height)
            result.recycle()
        } finally { source.delete(); output.delete() }
    }

    @Test fun rotatedPhotoUsesSameCoordinatesAsDisplayedPreview() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val source = File.createTempFile("gallery-rotated", ".jpg", context.cacheDir)
        val output = File.createTempFile("gallery-result", ".jpg", context.cacheDir)
        try {
            val raw = Bitmap.createBitmap(100, 60, Bitmap.Config.ARGB_8888)
            raw.eraseColor(Color.RED)
            val paint = Paint().apply { color = Color.BLUE }
            Canvas(raw).drawRect(RectF(0f, 0f, 50f, 30f), paint)
            source.outputStream().use { raw.compress(Bitmap.CompressFormat.JPEG, 100, it) }
            raw.recycle()
            ExifInterface(source.path).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                saveAttributes()
            }
            val upright = requireNotNull(loadScaledBitmap(context, Uri.fromFile(source), 3072))
            cropGalleryPhoto(context, Uri.fromFile(source), androidx.compose.ui.geometry.Rect(0.5f, 0f, 1f, 0.5f), output)
            val result = requireNotNull(BitmapFactory.decodeFile(output.path))
            assertEquals(30, result.width)
            assertEquals(50, result.height)
            val center = result.getPixel(15, 25)
            assertTrue(Color.blue(center) > 200 && Color.red(center) < 40)
            result.recycle()
            upright.recycle()
        } finally { source.delete(); output.delete() }
    }

    @Test fun selectingRightHalfSavesOnlySelectedContent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val source = File.createTempFile("gallery-source", ".png", context.cacheDir)
        val original = Bitmap.createBitmap(400, 200, Bitmap.Config.ARGB_8888)
        val paint = Paint()
        Canvas(original).apply {
            paint.color = Color.RED; drawRect(RectF(0f, 0f, 200f, 200f), paint)
            paint.color = Color.BLUE; drawRect(RectF(200f, 0f, 400f, 200f), paint)
        }
        source.outputStream().use { original.compress(Bitmap.CompressFormat.PNG, 100, it) }
        original.recycle()
        val captured = AtomicReference<Uri>()
        try {
            compose.setContent {
                SIARABTheme { GalleryCropScreen(Uri.fromFile(source), onBackClick = {}, onCropped = { captured.set(it) }) }
            }
            compose.waitUntil(timeoutMillis = 10000) {
                compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("Foto yang akan dipotong"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNode(hasText("Potong Foto") and hasClickAction()).assertIsDisplayed()
            val area = compose.onNodeWithTag("gallery_crop_area").getUnclippedBoundsInRoot()
            val density = context.resources.displayMetrics.density
            val areaSize = IntSize(((area.right - area.left).value * density).toInt(), ((area.bottom - area.top).value * density).toInt())
            compose.onNodeWithTag("gallery_crop_area").performTouchInput {
                val bounds = fittedImageBounds(areaSize, 400, 200)
                down(Offset(bounds.left + 1f, bounds.top + 1f))
                for (step in 1..20) {
                    moveTo(Offset(bounds.left + bounds.width * 0.5f * step / 20f, bounds.top + 1f))
                }
                up()
            }
            compose.onNodeWithTag("gallery_crop_area").performTouchInput {
                val bounds = fittedImageBounds(areaSize, 400, 200)
                down(Offset(bounds.right - 1f, bounds.top + 1f))
                for (step in 1..20) {
                    moveTo(Offset(bounds.right - bounds.width * 0.25f * step / 20f, bounds.top + 1f))
                }
                up()
            }
            compose.onNode(hasText("Potong Foto") and hasClickAction()).performClick()
            compose.waitUntil(timeoutMillis = 10000) { captured.get() != null }
            val output = File(captured.get().path!!)
            try {
                val image = requireNotNull(BitmapFactory.decodeFile(output.path))
                assertTrue("crop should reflect both corner drags: ${image.width}", image.width in 95..120)
                val center = image.getPixel(image.width / 2, image.height / 2)
                assertTrue(Color.blue(center) > 200 && Color.red(center) < 40)
                assertTrue(source.exists())
                image.recycle()
            } finally { output.delete() }
        } finally { source.delete() }
    }
}
