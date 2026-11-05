package com.example.siarab.data

import com.example.siarab.ui.admin.QuestionEditorState
import com.example.siarab.ui.model.toScanResult
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class QuestionIntegrationTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: ScanArabRepository
    @Before fun setup() {
        server = MockWebServer().apply { start() }
        val storage = InMemorySessionStorage().apply { save("test-token", "test-session", StoredUser(1, "test@example.com", "tester", null, "admin")) }
        repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
    }
    @After fun close() { server.shutdown() }
    private fun respond(data: String, code: Int = 200) { server.enqueue(MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody("""{"status":"success","data":$data}""")) }
    private fun fail(code: Int = 503, error: String = "UNAVAILABLE") { server.enqueue(MockResponse().setResponseCode(code).setBody("""{"status":"error","error_code":"$error","message":"Permintaan ditolak"}""")) }
    private val matching = """{"id":42,"type":"matching_image","arabic":"كتاب","meaning":null,"transliteration":null,"image_url":null}"""
    private val image = QuestionImageUpload(byteArrayOf(1, 2, 3), "test.jpg", "image/jpeg")

    @Test fun bankUsesGlobalSummaryEvenWhenFilteredPageContainsOneQuestion() = runBlocking {
        respond("""{"items":[$matching],"pagination":{"current_page":2,"total_pages":3,"total_items":41,"limit":20},"summary":{"total_questions":70,"multiple_choice":29,"matching_image":41,"minimum_questions":40,"maximum_questions":70}}""")
        val page = (repository.questions(QuestionTypes.MATCHING, 2) as ApiResult.Success).data
        assertEquals(1, page.items.size)
        assertEquals(70, page.summary.totalQuestions)
        assertEquals(41, page.pagination.totalItems)
        assertEquals(40, page.summary.minimumQuestions)
        val request = server.takeRequest()
        assertEquals("/api/v1/admin/questions?type=matching_image&page=2&limit=20", request.path)
        assertEquals("Bearer test-token", request.getHeader("Authorization"))
    }

    @Test fun failedUploadRetryUsesSameCreatedIdAndMultipartContract() = runBlocking {
        respond(matching, 201)
        fail()
        val state = QuestionEditorState(QuestionTypes.MATCHING).apply { arabic = "كتاب"; imageUri = "content://test/image" }
        assertFalse(state.save(repository) { ApiResult.Success(image) })
        assertEquals(42, state.questionId)
        assertTrue(state.pendingImage)
        assertNotNull(state.error)
        assertFalse(state.busy)
        val create = server.takeRequest()
        assertEquals("POST", create.method)
        val body = JsonParser.parseString(create.body.readUtf8()).asJsonObject
        assertEquals(setOf("type", "arabic"), body.keySet())
        assertEquals("matching_image", body["type"].asString)
        val upload = server.takeRequest()
        assertEquals("PUT", upload.method)
        assertEquals("/api/v1/admin/questions/42/image", upload.path)
        val multipart = upload.body.readUtf8()
        assertTrue(multipart.contains("name=\"image\""))
        assertTrue(multipart.contains("Content-Type: image/jpeg"))
        respond(matching.replace("\"image_url\":null", "\"image_url\":\"/uploads/questions/42.jpg\""))
        assertTrue(state.save(repository) { ApiResult.Success(image) })
        assertEquals("/api/v1/admin/questions/42/image", server.takeRequest().path)
        assertEquals(3, server.requestCount)
        assertNull(state.imageUri)
        assertEquals("/uploads/questions/42.jpg", state.imageUrl)
    }

    @Test fun editingMatchingWithoutReplacementPreservesImageAndOnlySendsArabic() = runBlocking {
        val state = QuestionEditorState(QuestionTypes.MATCHING, BankQuestionDto(42, QuestionTypes.MATCHING, "كتاب", imageUrl = "/uploads/old.jpg"))
        state.arabic = "قلم"
        respond(matching.replace("\"image_url\":null", "\"image_url\":\"/uploads/old.jpg\""))
        assertTrue(state.save(repository) { error("Existing image must not be uploaded again") })
        val request = server.takeRequest()
        assertEquals("PATCH", request.method)
        assertEquals("/api/v1/admin/questions/42", request.path)
        assertEquals(setOf("arabic"), JsonParser.parseString(request.body.readUtf8()).asJsonObject.keySet())
        assertEquals("/uploads/old.jpg", state.imageUrl)
    }

    @Test fun multipleChoiceRequiresNonblankMeaningAndClearsOptionalTransliterationViaPatch() = runBlocking {
        val state = QuestionEditorState(QuestionTypes.MULTIPLE_CHOICE, BankQuestionDto(5, QuestionTypes.MULTIPLE_CHOICE, "كتاب", "Buku", "Kitab"))
        state.meaning = "   "
        assertFalse(state.save(repository) { error("No image") })
        assertEquals(0, server.requestCount)
        state.meaning = "Buku baru"
        state.transliteration = ""
        respond("""{"id":5,"type":"multiple_choice","arabic":"كتاب","meaning":"Buku baru","transliteration":null,"image_url":null}""")
        assertTrue(state.save(repository) { error("No image") })
        val request = server.takeRequest()
        val body = JsonParser.parseString(request.body.readUtf8()).asJsonObject
        assertEquals("PATCH", request.method)
        assertEquals("", body["transliteration"].asString)
        assertFalse(body.has("type"))
        assertFalse(body.has("options"))
    }

    @Test fun bankFullRejectionKeepsUnsavedFormAndDoesNotUpload() = runBlocking {
        fail(409, "QUESTION_BANK_FULL")
        val state = QuestionEditorState(QuestionTypes.MATCHING).apply { arabic = "كتاب"; imageUri = "content://test/image" }
        assertFalse(state.save(repository) { ApiResult.Success(image) })
        assertNull(state.questionId)
        assertEquals("كتاب", state.arabic)
        assertEquals("Permintaan ditolak", state.error)
        assertEquals(1, server.requestCount)
    }

    @Test fun badImageIsRejectedBeforeCreatingQuestion() = runBlocking {
        val state = QuestionEditorState(QuestionTypes.MATCHING).apply { arabic = "كتاب"; imageUri = "content://test/image" }
        assertFalse(state.save(repository) { ApiResult.Failure("INVALID_IMAGE", "Gambar rusak") })
        assertEquals(0, server.requestCount)
        assertTrue(repository.uploadQuestionImage(42, image.copy(bytes = ByteArray(5 * 1024 * 1024 + 1))) is ApiResult.Failure)
        assertTrue(repository.uploadQuestionImage(42, image.copy(mimeType = "text/plain")) is ApiResult.Failure)
        assertEquals(0, server.requestCount)
    }

    @Test fun detailAndFailedDeletionRetainServerFailure() = runBlocking {
        respond(matching)
        assertEquals(42, (repository.question(42) as ApiResult.Success).data.id)
        assertEquals("/api/v1/admin/questions/42", server.takeRequest().path)
        fail(403, "ADMIN_REQUIRED")
        assertTrue(repository.deleteQuestion(42) is ApiResult.Failure)
        val request = server.takeRequest()
        assertEquals("DELETE", request.method)
        assertEquals("/api/v1/admin/questions/42", request.path)
    }

    @Test fun matchingSubmitsImageIdsNotTranslations() = runBlocking {
        respond("""{"pairs":[{"question_id":42,"arabic":"كتاب"}],"images":[{"image_id":42,"image_url":"/uploads/42.jpg"}]}""")
        val quiz = (repository.matchingQuiz() as ApiResult.Success).data
        assertEquals(42, quiz.images.single().imageId)
        assertEquals("/api/v1/quiz/matching?limit=4", server.takeRequest().path)
        respond("""{"total":1,"correct":0,"score":0,"results":[]}""")
        val result = repository.submitMatching(listOf(MatchingAnswerBody(42, 84))) as ApiResult.Success
        assertEquals(0, result.data.score)
        val request = server.takeRequest()
        assertEquals("/api/v1/quiz/matching/submit", request.path)
        val answer = JsonParser.parseString(request.body.readUtf8()).asJsonObject["answers"].asJsonArray[0].asJsonObject
        assertEquals(setOf("question_id", "selected_image_id"), answer.keySet())
        assertEquals(84, answer["selected_image_id"].asInt)
    }

    @Test fun partialScanPreservesOcrMockMetadataAndTranslationFailure() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(207).setBody("""{"status":"partial_success","data":{"word_raw":"كتاب","harakat":"كِتَابٌ","translation":"","scan_id":9,"translation_status":"unavailable","translation_error_code":"TRANSLATION_TIMEOUT","harakat_status":"vocalized"},"meta":{"ocr_mode":"mock"}}"""))
        val scan = (repository.recognize(byteArrayOf(1)) as ApiResult.Success).data
        val ui = scan.toScanResult()
        assertEquals("كِتَابٌ", ui.arabic)
        assertEquals("Terjemahan belum tersedia", ui.translation)
        assertTrue(ui.savedToHistory)
        assertTrue(ui.isMock)
        assertTrue(ui.translationNotice!!.contains("terlalu lama"))
        server.enqueue(MockResponse().setResponseCode(207).setBody("""{"status":"partial_success","data":$matching}"""))
        assertTrue(repository.createQuestion(QuestionBody(QuestionTypes.MATCHING, "كتاب")) is ApiResult.Failure)
    }

    @Test fun imageUrlsResolveAgainstServerRootWithoutChangingAbsoluteUrls() {
        val base = "https://example.com/api/v1/"
        assertEquals("https://example.com/uploads/q.jpg", resolveQuestionImageUrl(base, "/uploads/q.jpg"))
        assertEquals("https://example.com/uploads/q.jpg", resolveQuestionImageUrl(base, "uploads/q.jpg"))
        assertEquals("https://cdn.example.com/q.jpg", resolveQuestionImageUrl(base, "https://cdn.example.com/q.jpg"))
        assertNull(resolveQuestionImageUrl(base, null))
        assertNull(resolveQuestionImageUrl(base, "https://user:secret@example.com/q.jpg"))
    }
}
