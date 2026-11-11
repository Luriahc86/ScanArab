package com.example.siarab.ui.scan

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import androidx.camera.view.PreviewView
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.captureToImage
import androidx.test.platform.app.InstrumentationRegistry
import com.example.siarab.ui.theme.SIARABTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.concurrent.atomic.AtomicReference

class CameraPreviewIntegrationTest {
    @get:Rule val compose = createComposeRule()

    private fun findPreview(view: View): PreviewView? {
        if (view is PreviewView) return view
        if (view is ViewGroup) for (index in 0 until view.childCount) {
            findPreview(view.getChildAt(index))?.let { return it }
        }
        return null
    }

    @Test fun scanPanelsFollowSelectedTheme() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.executeShellCommand("pm grant ${instrumentation.targetContext.packageName} android.permission.CAMERA").close()
        val dark = mutableStateOf(false)
        compose.setContent { SIARABTheme(darkTheme = dark.value) { ScanScreen(darkTheme = dark.value) } }
        for (darkTheme in listOf(false, true)) {
            compose.runOnIdle { dark.value = darkTheme }
            for (tag in listOf("scan_header", "scan_controls")) {
                val pixels = compose.onNodeWithTag(tag).captureToImage().toPixelMap()
                val color = pixels[3, pixels.height / 2]
                val brightness = (color.red + color.green + color.blue) / 3f
                assertTrue("Panel $tag tidak sesuai tema $darkTheme: $brightness", if (darkTheme) brightness < 0.35f else brightness > 0.8f)
            }
        }
    }

    @Test fun capturedImageMatchesVisibleFrame() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.executeShellCommand("pm grant ${instrumentation.targetContext.packageName} android.permission.CAMERA").close()
        val root = AtomicReference<View>()
        val captured = AtomicReference<Uri>()
        compose.setContent {
            val localView = LocalView.current
            SideEffect { root.set(localView.rootView) }
            SIARABTheme { ScanScreen(onCaptureClick = { captured.set(it) }) }
        }
        compose.waitUntil(timeoutMillis = 25000) {
            findPreview(root.get())?.previewStreamState?.value == PreviewView.StreamState.STREAMING
        }
        val frame = compose.onNodeWithTag("scan_frame").getUnclippedBoundsInRoot()
        var expected: Bitmap? = null
        compose.runOnIdle {
            val preview = requireNotNull(findPreview(root.get()))
            val full = requireNotNull(preview.bitmap)
            val density = preview.resources.displayMetrics.density
            val left = (frame.left.value * density).toInt().coerceIn(0, full.width - 1)
            val top = (frame.top.value * density).toInt().coerceIn(0, full.height - 1)
            val right = (frame.right.value * density).toInt().coerceIn(left + 1, full.width)
            val bottom = (frame.bottom.value * density).toInt().coerceIn(top + 1, full.height)
            expected = Bitmap.createScaledBitmap(Bitmap.createBitmap(full, left, top, right - left, bottom - top), 32, 32, true)
            full.recycle()
        }
        compose.onNodeWithTag("scan_shutter").performClick()
        compose.waitUntil(timeoutMillis = 30000) { captured.get() != null }
        val output = File(requireNotNull(captured.get()).path!!)
        try {
            val decoded = requireNotNull(BitmapFactory.decodeFile(output.path))
            val actual = Bitmap.createScaledBitmap(decoded, 32, 32, true)
            val reference = requireNotNull(expected)
            var difference = 0L
            for (y in 0 until 32) for (x in 0 until 32) {
                val a = actual.getPixel(x, y); val b = reference.getPixel(x, y)
                difference += kotlin.math.abs(android.graphics.Color.red(a) - android.graphics.Color.red(b))
                difference += kotlin.math.abs(android.graphics.Color.green(a) - android.graphics.Color.green(b))
                difference += kotlin.math.abs(android.graphics.Color.blue(a) - android.graphics.Color.blue(b))
            }
            assertTrue("Captured image differs from visible scan frame: ${difference / 3072}", difference / 3072 < 45)
            if (actual !== decoded) actual.recycle()
            decoded.recycle()
            reference.recycle()
        } finally { output.delete() }
    }
}
