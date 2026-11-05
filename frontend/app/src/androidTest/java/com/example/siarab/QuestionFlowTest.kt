package com.example.siarab

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import com.example.siarab.data.*
import com.example.siarab.ui.admin.AdminQuestionsScreen
import com.example.siarab.ui.admin.QuestionEditorState
import com.example.siarab.ui.quiz.MatchingKataGambarScreen
import com.example.siarab.ui.scan.ResultScreen
import com.example.siarab.ui.theme.SIARABTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.*
import okio.Buffer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream

/** Server dan gambar fixture khusus pengujian; aplikasi produksi tetap memakai backend. */
class QuestionFlowTest {
    @get:Rule val compose = createComposeRule()
    private fun screenshot(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        InstrumentationRegistry.getInstrumentation().targetContext.openFileOutput(name, 0).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun repository(server: MockWebServer): ScanArabRepository {
        val storage = InMemorySessionStorage()
        return ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
    }
    private fun question() = """{"id":42,"type":"multiple_choice","arabic":"كتاب","meaning":"Buku","transliteration":null,"image_url":null}"""
    private fun page(total: Int) = """{"status":"success","data":{"items":[${question()}],"pagination":{"current_page":1,"total_pages":1,"total_items":1,"limit":20},"summary":{"total_questions":$total,"multiple_choice":1,"matching_image":${total - 1},"minimum_questions":40,"maximum_questions":70}}}"""

    @Test fun globalBankLimitDisablesAddInBothThemes() {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse().setBody(page(70)))
            val dark = mutableStateOf(false)
            val repo = repository(server)
            compose.setContent { SIARABTheme(darkTheme = dark.value) { AdminQuestionsScreen(repo) {} } }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Total bank: 70 / 70 soal").fetchSemanticsNodes().isNotEmpty() }
            for (theme in listOf(false, true)) {
                compose.runOnIdle { dark.value = theme }
                compose.onNodeWithText("Tambah soal").assertIsNotEnabled()
                compose.onNodeWithText("Total bank: 70 / 70 soal").assertExists()
                screenshot(if (theme) "bank-dark-nov6.png" else "bank-light-nov6.png")
            }
        }
    }

    @Test fun failedQuestionDeletionKeepsQuestionAndRequiresConfirmation() {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse().setBody(page(12)))
            val repo = repository(server)
            compose.setContent { SIARABTheme { AdminQuestionsScreen(repo) {} } }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Hapus soal").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Hapus soal").performScrollTo().performClick()
            compose.onNodeWithText("Hapus soal?").assertExists()
            assertEquals(1, server.requestCount)
            server.enqueue(MockResponse().setResponseCode(503).setBody("""{"status":"error","message":"Gagal hapus soal"}"""))
            compose.onNodeWithText("Hapus", useUnmergedTree = true).performClick()
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Gagal hapus soal").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Batal").performClick()
            compose.onNodeWithText("Buku").assertExists()
            assertEquals(2, server.requestCount)
        }
    }

    @Test fun matchingFormHasOnlyArabicAndImageControls() {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse().setBody(page(12)))
            server.enqueue(MockResponse().setBody(page(12)))
            val repo = repository(server)
            compose.setContent { SIARABTheme { AdminQuestionsScreen(repo) {} } }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Total bank: 12 / 70 soal").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Matching Gambar").performScrollTo().performClick()
            compose.waitUntil(10_000) { server.requestCount == 2 && compose.onAllNodesWithText("Total bank: 12 / 70 soal").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Tambah soal").performScrollTo().performClick()
            compose.onNodeWithText("Tulisan Arab").assertExists()
            compose.onNodeWithText("Pilih gambar dari perangkat").assertExists()
            compose.onAllNodes(hasSetTextAction()).assertCountEquals(1)
            compose.onNodeWithText("Arti Indonesia (jawaban benar)").assertDoesNotExist()
            compose.onNodeWithText("Transliterasi (opsional)").assertDoesNotExist()
        }
    }

    @Test fun createdQuestionIdSurvivesStateRestorationAfterFailedImageUpload() {
        MockWebServer().use { server ->
            server.start()
            val repo = repository(server)
            val restore = StateRestorationTester(compose)
            lateinit var editor: QuestionEditorState
            restore.setContent {
                editor = rememberSaveable(saver = QuestionEditorState.Saver) { QuestionEditorState(QuestionTypes.MATCHING) }
                Text("ID ${editor.questionId}")
            }
            compose.runOnIdle { editor.arabic = "كتاب"; editor.imageUri = "content://fixture/image" }
            server.enqueue(MockResponse().setResponseCode(201).setBody("""{"status":"success","data":{"id":42,"type":"matching_image","arabic":"كتاب","image_url":null}}"""))
            server.enqueue(MockResponse().setResponseCode(503).setBody("""{"status":"error","message":"Upload gagal"}"""))
            val image = QuestionImageUpload(byteArrayOf(1), "a.jpg", "image/jpeg")
            runBlocking { assertFalse(editor.save(repo) { ApiResult.Success(image) }) }
            restore.emulateSavedInstanceStateRestore()
            compose.runOnIdle { assertEquals(42, editor.questionId); assertEquals("content://fixture/image", editor.imageUri) }
            server.enqueue(MockResponse().setBody("""{"status":"success","data":{"id":42,"type":"matching_image","arabic":"كتاب","image_url":"/uploads/42.jpg"}}"""))
            runBlocking { assertTrue(editor.save(repo) { ApiResult.Success(image) }) }
            assertEquals("POST", server.takeRequest().method)
            assertEquals("PUT", server.takeRequest().method)
            val retry = server.takeRequest()
            assertEquals("PUT", retry.method)
            assertEquals("/api/v1/admin/questions/42/image", retry.path)
        }
    }

    @Test fun matchingImagesLoadAndFailedSubmissionCanRetryWithoutDuplicateRequests() {
        MockWebServer().use { server ->
            server.start()
            val bytes = ByteArrayOutputStream().also { output ->
                Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.BLUE); compress(Bitmap.CompressFormat.PNG, 100, output); recycle() }
            }.toByteArray()
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest) = MockResponse().setHeader("Content-Type", "image/png").setBody(Buffer().write(bytes))
            }
            val response = CompletableDeferred<ApiResult<QuizSubmitDto>>()
            var submits = 0
            var loads = 0
            // MockWebServer.url dapat melakukan lookup host; siapkan di thread tes.
            val quiz = MatchingQuizDto((1..4).map { MatchingPairDto(it * 10, "كِتَاب $it") },
                (4 downTo 1).map { MatchingImageDto(it * 10, server.url("/uploads/$it.png").toString()) })
            compose.setContent {
                SIARABTheme(darkTheme = true) {
                    MatchingKataGambarScreen(true, {}, {}, {}, {}, {}, {},
                        loadQuestions = {
                            loads++
                            ApiResult.Success(quiz)
                        },
                        submitAnswers = { answers ->
                            assertEquals(listOf(40, 30, 20, 10), answers.map { it.selectedImageId })
                            submits++
                            if (submits == 1) ApiResult.Failure("HTTP_503", "Belum tersimpan") else response.await()
                        })
                }
            }
            compose.waitUntil(15_000) { compose.onAllNodesWithContentDescription("Pilih gambar 1").fetchSemanticsNodes().isNotEmpty() && server.requestCount >= 4 }
            // Klik setiap gambar memilih pasangan berikutnya; urutan gambar dari server dipertahankan.
            for (number in 1..4) {
                compose.waitUntil(10_000) { compose.onAllNodes(hasContentDescription("Pilih gambar $number") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithContentDescription("Pilih gambar $number").performScrollTo().performClick()
            }
            compose.onNodeWithText("Simpan hasil").performScrollTo().performClick()
            screenshot("matching-dark-nov6.png")
            compose.onNodeWithText("Hasil tersimpan").assertDoesNotExist()
            compose.onNodeWithText("Coba simpan lagi").performScrollTo().performClick()
            compose.onNodeWithText("Coba simpan lagi").assertDoesNotExist()
            compose.runOnIdle { assertEquals(2, submits); response.complete(ApiResult.Success(QuizSubmitDto(4, 0, 0))) }
            compose.onNodeWithText("Hasil tersimpan").assertExists()
            compose.onNodeWithText("Mulai sesi berikutnya").performScrollTo().performClick()
            compose.runOnIdle { assertEquals(2, loads) }
        }
    }

    @Test fun partialScanNoticeAndMockLabelAreVisibleInBothThemes() {
        val dark = mutableStateOf(false)
        compose.setContent { SIARABTheme(darkTheme = dark.value) { ResultScreen(darkTheme = dark.value, isMock = true,
            arabic = "كتاب", translation = "Terjemahan belum tersedia", translationNotice = "OCR berhasil, terjemahan belum tersedia") } }
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            compose.onNodeWithText("OCR berhasil, terjemahan belum tersedia").assertExists()
            compose.onNodeWithText("Hasil contoh (OCR mock). Ini bukan hasil pengenalan OCR asli.").assertExists()
            screenshot(if (theme) "scan-partial-dark-nov6.png" else "scan-partial-light-nov6.png")
        }
    }
}
