package com.example.siarab.data

import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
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

    private val authJson = """
        {"status":"success","code":200,"message":"Login berhasil","data":{
          "access_token":"tok-123","token_type":"bearer","expires_in":604800,
          "session_id":"0b6f8a52-1111-2222-3333-444455556666",
          "user":{"id":7,"email":"budi@example.com","username":"budi","full_name":"Budi Santoso",
                  "is_active":true,"created_at":"2026-10-14T01:00:00"}},
         "meta":{"timestamp":"2026-10-14T01:00:00Z"}}
    """.trimIndent()

    @Test
    fun login_success_savesTokenAndSendsItAfterwards() = runBlocking {
        server.enqueue(json(200, authJson))
        server.enqueue(json(200, """{"status":"success","code":200,"message":"ok","data":{
            "id":7,"email":"budi@example.com","username":"budi","full_name":"Budi Baru","is_active":true}}"""))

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
}
