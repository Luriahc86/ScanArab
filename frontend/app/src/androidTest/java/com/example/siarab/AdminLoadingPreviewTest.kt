package com.example.siarab

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.siarab.data.ApiClient
import com.example.siarab.data.InMemorySessionStorage
import com.example.siarab.data.ScanArabRepository
import com.example.siarab.data.StoredUser
import com.example.siarab.ui.admin.AdminAccountsScreen
import com.example.siarab.ui.admin.AdminQuestionsScreen
import com.example.siarab.ui.scan.PreviewScreen
import com.example.siarab.ui.theme.SIARABTheme
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.concurrent.TimeUnit

class AdminLoadingPreviewTest {
    @get:Rule val compose = createComposeRule()

    private fun repository(server: MockWebServer): ScanArabRepository {
        val storage = InMemorySessionStorage().apply { save("token", "session", StoredUser(1, "a@example.com", "admin", null, "admin")) }
        return ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
    }

    @Test fun accountRefreshKeepsOldDataVisibleWhileLoading() {
        val server = MockWebServer().apply { start() }
        try {
            val body = """{"status":"success","data":{"items":[{"id":42,"email":"guest@example.com","username":"guest","role":"user","is_active":true}],"pagination":{"current_page":1,"total_pages":1,"total_items":1}}}"""
            server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(body))
            server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(body).setBodyDelay(4, TimeUnit.SECONDS))
            val repo = repository(server)
            compose.setContent { SIARABTheme { AdminAccountsScreen(repo, onBack = {}) } }
            compose.waitUntil(10000) { compose.onAllNodesWithText("guest@example.com").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Muat ulang").performClick()
            compose.onNodeWithText("guest@example.com").assertIsDisplayed()
            compose.onNode(hasProgressBarRangeInfo(androidx.compose.ui.semantics.ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        } finally { server.shutdown() }
    }

    @Test fun changingQuestionTypeDoesNotShowOldResults() {
        val server = MockWebServer().apply { start() }
        try {
            val first = """{"status":"success","data":{"items":[{"id":1,"type":"multiple_choice","arabic":"قديم"}],"pagination":{"current_page":1,"total_pages":1,"total_items":1},"summary":{"total_questions":1,"multiple_choice":1,"matching_image":0,"minimum_questions":0,"maximum_questions":100}}}"""
            val second = """{"status":"success","data":{"items":[],"pagination":{"current_page":1,"total_pages":1,"total_items":0},"summary":{"total_questions":1,"multiple_choice":1,"matching_image":0,"minimum_questions":0,"maximum_questions":100}}}"""
            server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(first))
            server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(second).setBodyDelay(4, TimeUnit.SECONDS))
            val repo = repository(server)
            compose.setContent { SIARABTheme { AdminQuestionsScreen(repo, onBack = {}) } }
            compose.waitUntil(10000) { compose.onAllNodesWithText("قديم").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Matching Gambar").performClick()
            compose.onNodeWithText("قديم").assertDoesNotExist()
        } finally { server.shutdown() }
    }

    @Test fun previewEmptySpaceMatchesPageBackgroundInBothThemes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("preview-theme", ".jpg", context.cacheDir)
        try {
            val bitmap = Bitmap.createBitmap(600, 150, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.BLACK)
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            bitmap.recycle()
            val dark = mutableStateOf(false)
            compose.setContent { SIARABTheme(darkTheme = dark.value) { PreviewScreen(Uri.fromFile(file), {}, {}, {}) } }
            compose.waitUntil(10000) { compose.onAllNodesWithContentDescription("Foto yang baru diambil").fetchSemanticsNodes().isNotEmpty() }
            for (mode in listOf(false, true)) {
                compose.runOnIdle { dark.value = mode }
                val pixels = compose.onRoot().captureToImage().toPixelMap()
                val outer = pixels[2, pixels.height / 4]
                val inner = pixels[pixels.width / 2, pixels.height / 4]
                assertEquals("Photo margin must use page background for theme=$mode", outer, inner)
            }
        } finally { file.delete() }
    }
}
