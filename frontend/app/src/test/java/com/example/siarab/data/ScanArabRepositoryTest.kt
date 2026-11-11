package com.example.siarab.data

import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Menguji lapisan data terhadap server tiruan: bentuk JSON, pesan error,
// dan perilaku saat token ditolak atau server mati.
class ScanArabRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var storage: InMemorySessionStorage
    private lateinit var repository: ScanArabRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        storage = InMemorySessionStorage()
        repository = ScanArabRepository(
            api = ApiClient.create(server.url("/api/v1/").toString(), storage),
            storage = storage,
            deviceInfo = "test"
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun json(code: Int, body: String) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    @Test
    fun guestScanSendsGuestFlagWithoutAuthentication() = runBlocking {
        storage.save("old-token", "session", StoredUser(1, "test@example.com", "test", "Test User"))
        server.enqueue(json(200, """{"status":"success","data":{"word_raw":"كتاب","harakat":"كِتَاب","translation":"Buku","confidence_score":0.9,"scan_id":null}}"""))
        assertTrue(repository.recognize(byteArrayOf(1, 2, 3), guestMode = true) is ApiResult.Success)
        val request = server.takeRequest()
        assertEquals("/api/v1/recognize", request.path)
        assertNull(request.getHeader("Authorization"))
        assertNull(request.getHeader("X-ScanArab-Anonymous"))
        val body = request.body.readUtf8()
        assertTrue(body.contains("guest_mode"))
        assertTrue(body.contains("true"))
    }

    @Test
    fun guestQuizFetchesWithoutStoredAccountToken() = runBlocking {
        storage.save("old-token", "session", StoredUser(1, "test@example.com", "test", "Test User"))
        server.enqueue(json(200, """{"status":"success","data":{"questions":[]}}"""))
        server.enqueue(json(200, """{"status":"success","data":{"pairs":[],"images":[]}}"""))
        assertTrue(repository.guestQuizQuestions() is ApiResult.Success)
        assertTrue(repository.guestMatchingQuiz() is ApiResult.Success)
        for (path in listOf("/api/v1/guest/quiz/vocab?limit=10", "/api/v1/guest/quiz/matching?limit=4")) {
            val request = server.takeRequest()
            assertEquals(path, request.path)
            assertNull(request.getHeader("Authorization"))
        }
    }

    @Test
    fun guestKeepsOcrResultWhenTranslationUnavailable() = runBlocking {
        server.enqueue(json(207, """{"status":"partial_success","data":{"word_raw":"كتاب","harakat":"كتاب","translation":"","confidence_score":0.9,"scan_id":null}}"""))
        val result = repository.recognize(byteArrayOf(1), guestMode = true)
        assertTrue(result is ApiResult.Success)
        assertEquals("كتاب", (result as ApiResult.Success).data.wordRaw)
    }

    private val authJson = """
        {"status":"success","code":200,"message":"Login berhasil","data":{
          "access_token":"tok-123","token_type":"bearer","expires_in":604800,
          "session_id":"0b6f8a52-1111-2222-3333-444455556666",
          "user":{"id":7,"email":"budi@example.com","username":"budi","full_name":"Budi Santoso",
                  "is_active":true,"role":"user","created_at":"2026-10-14T01:00:00"}},
         "meta":{"timestamp":"2026-10-14T01:00:00Z"}}
    """.trimIndent()

    @Test
    fun readOnlyRequestRetriesOnceWhenConnectionDrops() = runBlocking {
        storage.save("tok", "sid", StoredUser(1, "a@b.com", "abc", null))
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        server.enqueue(json(200, """{"status":"success","data":{"id":1,"email":"a@b.com","username":"abc","role":"user","is_active":true}}"""))
        assertTrue(repository.refreshProfile() is ApiResult.Success)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun imageReadAlsoRetriesAfterConnectionDrops() {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        server.enqueue(MockResponse().setBody("gambar"))
        val client = OkHttpClient.Builder().resilientReads().retryOnConnectionFailure(false).build()
        client.newCall(Request.Builder().url(server.url("/uploads/test.png")).build()).execute().use {
            assertTrue(it.isSuccessful)
            assertEquals("gambar", it.body!!.string())
        }
        assertEquals(2, server.requestCount)
    }

    @Test
    fun quizSubmitDoesNotAutomaticallyReplayAfterDisconnect() = runBlocking {
        storage.save("tok", "sid", StoredUser(1, "a@b.com", "abc", null))
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        server.enqueue(json(200, """{"status":"success","data":{"total":1,"correct":1,"score":100}}"""))
        assertTrue(repository.submitQuiz(listOf(QuizAnswerBody(1, "arabic_to_indonesian", "Buku")), "same-round") is ApiResult.Failure)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun login_success_savesTokenAndSendsItAfterwards() = runBlocking {
        server.enqueue(json(200, authJson))
        server.enqueue(json(200, """{"status":"success","code":200,"message":"ok","data":{
            "id":7,"email":"budi@example.com","username":"budi","full_name":"Budi Baru","is_active":true,"role":"user"}}"""))

        val result = repository.login("budi@example.com", "password123")

        assertTrue(result is ApiResult.Success)
        assertEquals("tok-123", storage.accessToken)
        assertEquals("Budi Santoso", storage.user?.displayName)

        val loginRequest = server.takeRequest()
        assertEquals("/api/v1/auth/login", loginRequest.path)
        assertTrue(loginRequest.body.readUtf8().contains("\"identifier\":\"budi@example.com\""))

        repository.refreshProfile()
        val meRequest = server.takeRequest()
        assertEquals("Bearer tok-123", meRequest.getHeader("Authorization"))
        assertEquals("Budi Baru", storage.user?.fullName)
    }

    @Test
    fun login_wrongPassword_returnsServerMessage() = runBlocking {
        server.enqueue(json(401, """{"status":"error","code":401,"error_code":"INVALID_CREDENTIALS",
            "message":"Email/username atau password salah.","errors":null,"meta":{}}"""))

        val result = repository.login("budi@example.com", "salah")

        result as ApiResult.Failure
        assertEquals("INVALID_CREDENTIALS", result.errorCode)
        assertEquals("Email/username atau password salah.", result.message)
        assertNull(storage.accessToken)
    }

    @Test
    fun validationError_showsFieldMessage() = runBlocking {
        server.enqueue(json(422, """{"status":"error","code":422,"error_code":"VALIDATION_ERROR",
            "message":"Data yang dikirim tidak valid.",
            "errors":[{"field":"password","message":"Minimal 8 karakter."}],"meta":{}}"""))

        val result = repository.register("Budi", "budi@example.com", "123")

        result as ApiResult.Failure
        assertEquals("Kata sandi: Minimal 8 karakter.", result.message)
    }

    @Test
    fun register_retriesWhenGeneratedUsernameTaken() = runBlocking {
        val taken = json(409, """{"status":"error","code":409,"error_code":"USERNAME_TAKEN",
            "message":"Username sudah dipakai.","errors":null,"meta":{}}""")
        server.enqueue(taken)
        server.enqueue(json(201, authJson))

        val result = repository.register("Budi", "budi@example.com", "password123")

        assertTrue(result is ApiResult.Success)
        assertEquals(2, server.requestCount)
        val first = server.takeRequest().body.readUtf8()
        assertTrue(first, first.contains("\"username\":\"budi_"))
    }

    @Test
    fun tokenInvalid_clearsSessionAndNotifies() = runBlocking {
        storage.save("old-token", "sid", StoredUser(1, "a@b.com", "abc", null))
        server.enqueue(json(401, """{"status":"error","code":401,"error_code":"TOKEN_INVALID",
            "message":"Sesi login sudah berakhir. Silakan login kembali.","errors":null,"meta":{}}"""))

        val expired = async { withTimeout(5_000) { repository.sessionExpired.first() } }
        // Beri kesempatan collector terpasang sebelum request dijalankan.
        kotlinx.coroutines.yield()

        val result = repository.history()

        assertTrue(result is ApiResult.Failure)
        assertNull(storage.accessToken)
        expired.await()
    }

    @Test
    fun serverDown_returnsNetworkError() = runBlocking {
        server.shutdown()

        val result = repository.login("budi@example.com", "password123")

        result as ApiResult.Failure
        assertEquals(ErrorCodes.NETWORK_ERROR, result.errorCode)
    }

    @Test
    fun nonJsonError_hasReadableMessage() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(502).setBody("<html>Bad Gateway</html>"))

        val result = repository.login("budi@example.com", "password123")

        result as ApiResult.Failure
        assertEquals("HTTP_502", result.errorCode)
        assertTrue(result.message.contains("502"))
    }

    @Test
    fun logout_clearsSessionEvenWhenServerFails() = runBlocking {
        storage.save("tok", "sid", StoredUser(1, "a@b.com", "abc", null))
        server.enqueue(MockResponse().setResponseCode(500))

        repository.logout()

        assertNull(storage.accessToken)
    }

    @Test
    fun recognize_sendsMultipartImage() = runBlocking {
        storage.save("tok", "sid", StoredUser(1, "a@b.com", "abc", null))
        server.enqueue(json(200, """{"status":"success","code":200,"message":"ok","data":{
            "word_raw":"كتاب","harakat":"كِتَابٌ","translation":"buku","part_of_speech":"noun",
            "phonetic_transliteration":"Kitābun","confidence_score":0.95,"source_cached":true,"scan_id":12},
            "meta":{"ocr_mode":"mock"}}"""))

        val result = repository.recognize(byteArrayOf(1, 2, 3))

        result as ApiResult.Success
        assertEquals(12, result.data.scanId)
        assertEquals("mock", result.data.ocrMode)
        assertEquals("كِتَابٌ", result.data.harakat)

        val request = server.takeRequest()
        assertTrue(request.getHeader("Content-Type")!!.startsWith("multipart/form-data"))
        assertTrue(request.body.readUtf8().contains("name=\"image\"; filename=\"scan.jpg\""))
    }

    @Test
    fun usernameFromEmail_isValidForBackend() {
        val username = ScanArabRepository.usernameFromEmail("a+b@example.com")
        assertTrue(username, username.matches(Regex("[A-Za-z0-9_.]{3,50}")))
        assertTrue(username.startsWith("ab_"))
    }

    @Test
    fun roleComesFromServerAndNotEmail() = runBlocking {
        server.enqueue(json(200, authJson.replace("\"role\":\"user\"", "\"role\":\"admin\"")))
        val admin = repository.login("budi@example.com", "test") as ApiResult.Success
        assertTrue(admin.data.isAdmin)
        assertEquals("admin", storage.user?.role)
        server.enqueue(json(200, authJson.replace("budi@example.com", "admin@example.com")))
        val user = repository.login("admin@example.com", "test") as ApiResult.Success
        assertEquals(false, user.data.isAdmin)
    }

    @Test
    fun missingRoleDoesNotAuthorizeUser() = runBlocking {
        server.enqueue(json(200, authJson.replace(",\"role\":\"user\"", "")))
        val result = repository.login("budi@example.com", "test") as ApiResult.Failure
        assertEquals("ROLE_UNSUPPORTED", result.errorCode)
        assertNull(storage.accessToken)
    }

    @Test
    fun isAdminResponseIsSupportedWhenRoleAbsent() = runBlocking {
        server.enqueue(json(200, authJson.replace("\"role\":\"user\"", "\"is_admin\":true")))
        val result = repository.login("budi@example.com", "test") as ApiResult.Success
        assertTrue(result.data.isAdmin)
    }

    @Test
    fun sessionCheckNetworkFailureKeepsToken() = runBlocking {
        storage.save("valid-token", "sid", StoredUser(1, "a@b.com", "abc", null, "user"))
        server.shutdown()
        assertEquals(ErrorCodes.NETWORK_ERROR, (repository.refreshProfile() as ApiResult.Failure).errorCode)
        assertEquals("valid-token", storage.accessToken)
    }

    @Test
    fun adminForbiddenDoesNotInvalidateSession() = runBlocking {
        storage.save("valid-token", "sid", StoredUser(1, "a@b.com", "abc", null, "user"))
        server.enqueue(json(403, """{"status":"error","error_code":"ADMIN_REQUIRED","message":"Akses admin diperlukan"}"""))
        assertEquals(403, (repository.adminUsers() as ApiResult.Failure).httpStatus)
        assertEquals("valid-token", storage.accessToken)
    }

    @Test
    fun inactiveAccountClearsSession() = runBlocking {
        storage.save("old-token", "sid", StoredUser(1, "a@b.com", "abc", null, "user"))
        server.enqueue(json(403, """{"status":"error","error_code":"ACCOUNT_INACTIVE","message":"Akun nonaktif"}"""))
        repository.refreshProfile()
        assertNull(storage.accessToken)
    }

    @Test
    fun resetUsesTokenAndNewPasswordFields() = runBlocking {
        server.enqueue(json(200, """{"status":"success","data":null}"""))
        assertTrue(repository.resetPassword(" code-from-email ", "new-test-password") is ApiResult.Success)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/auth/reset-password", request.path)
        val body = com.google.gson.JsonParser.parseString(request.body.readUtf8()).asJsonObject
        assertEquals("code-from-email", body["token"].asString)
        assertEquals("new-test-password", body["new_password"].asString)
        assertEquals(2, body.size())
    }

    @Test
    fun emailServiceFailureIsNotReportedAsSuccess() = runBlocking {
        server.enqueue(json(503, """{"status":"error","error_code":"EMAIL_UNAVAILABLE","message":"Layanan email belum tersedia"}"""))
        assertEquals("Layanan email belum tersedia", (repository.forgotPassword("a@b.com") as ApiResult.Failure).message)
    }

    @Test
    fun adminPaginationAndDeactivationMatchContract() = runBlocking {
        server.enqueue(json(200, """{"status":"success","data":{"items":[{"id":9,"email":"a@b.com","username":"abc","role":"user","is_active":true}],"pagination":{"current_page":2,"total_pages":4,"total_items":67,"limit":20}}}"""))
        val page = (repository.adminUsers(page = 2) as ApiResult.Success).data
        assertEquals(67, page.pagination.totalItems)
        assertEquals(1, page.items.size)
        assertEquals("/api/v1/admin/users?page=2&limit=20", server.takeRequest().path)
        server.enqueue(json(200, """{"status":"success","data":{"id":9,"email":"a@b.com","username":"abc","role":"user","is_active":false}}"""))
        assertEquals(false, (repository.deactivateUser(9) as ApiResult.Success).data.isActive)
        val request = server.takeRequest()
        assertEquals("DELETE", request.method)
        assertEquals("/api/v1/admin/users/9", request.path)
    }

    @Test
    fun historyPaginationSearchDetailAndDeleteUseServer() = runBlocking {
        server.enqueue(json(200, """{"status":"success","data":{"items":[],"pagination":{"current_page":3,"total_pages":5,"total_items":89,"limit":20}}}"""))
        val page = (repository.history(page = 3, limit = 20, search = " buku ") as ApiResult.Success).data
        assertEquals(89, page.pagination.totalItems)
        assertEquals("/api/v1/history?page=3&limit=20&search=buku", server.takeRequest().path)
        server.enqueue(json(200, """{"status":"success","data":{"id":6,"scanned_at":"2026-10-28T12:00:00","vocab":null}}"""))
        assertNull((repository.historyDetail(6) as ApiResult.Success).data.vocab)
        assertEquals("/api/v1/history/6", server.takeRequest().path)
        server.enqueue(json(500, """{"status":"error","message":"Gagal menghapus"}"""))
        assertTrue(repository.deleteHistory(6) is ApiResult.Failure)
        assertEquals("DELETE", server.takeRequest().method)
    }

    @Test
    fun quizUsesApiOptionsAndSubmitsIdsWithoutAutomaticRetry() = runBlocking {
        server.enqueue(json(200, """{"status":"success","data":{"questions":[{"question_id":1,"word_id":42,"question_type":"arabic_to_indonesian","prompt":"arabic","phonetic_transliteration":null,"options":["Buku","Pena","Meja","Kursi"],"correct_answer":"Buku"}]}}"""))
        val question = (repository.quizQuestions() as ApiResult.Success).data.single()
        assertEquals(42, question.wordId)
        assertEquals(listOf("Buku", "Pena", "Meja", "Kursi"), question.options)
        assertEquals("/api/v1/quiz/vocab?limit=10&question_type=arabic_to_indonesian&source=all", server.takeRequest().path)
        server.enqueue(json(500, """{"status":"error","message":"Belum tersimpan"}"""))
        assertTrue(repository.submitQuiz(listOf(QuizAnswerBody(42, question.questionType, "Buku")), "test-round") is ApiResult.Failure)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/quiz/submit", request.path)
        assertTrue(request.body.readUtf8().contains("\"word_id\":42"))
        assertEquals(2, server.requestCount)
    }

    @Test
    fun malformedSuccessCannotPretendMutationSucceeded() = runBlocking {
        server.enqueue(json(200, """{"status":"error","message":"Tidak tersimpan"}"""))
        assertTrue(repository.deleteHistory(1) is ApiResult.Failure)
    }

    @Test
    fun coroutineCancellationIsNotConvertedToNetworkFailure() = runBlocking {
        try {
            apiCall<Any> { throw kotlinx.coroutines.CancellationException("cancelled") }
            throw AssertionError("Cancellation should propagate")
        } catch (_: kotlinx.coroutines.CancellationException) { }
    }
}
