package com.example.siarab.data

import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AdminRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var storage: InMemorySessionStorage
    private lateinit var repository: ScanArabRepository

    @Before fun setup() {
        server = MockWebServer()
        server.start()
        storage = InMemorySessionStorage()
        storage.save("admin-token", "admin-session", StoredUser(1, "admin@example.com", "admin", null))
        repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
    }
    @After fun cleanup() { server.shutdown() }
    private fun respond(data: String) = server.enqueue(MockResponse().setHeader("Content-Type", "application/json")
        .setBody("""{"status":"success","data":$data}"""))
    private val question = """{"id":42,"type":"matching_image","arabic":"كتاب","image_url":null}"""

    @Test fun questionListSendsFilterAndReadsSummary() = runBlocking {
        respond("""{"items":[$question],"pagination":{"current_page":2,"total_pages":3,"total_items":45,"limit":20},"summary":{"total_questions":45,"multiple_choice":25,"matching_image":20,"minimum_questions":40,"maximum_questions":70}}""")
        val result = repository.adminQuestions("matching_image", 2, "  buku  ") as ApiResult.Success
        assertEquals(45, result.data.summary.totalQuestions)
        assertEquals(42, result.data.items.single().id)
        val request = server.takeRequest()
        assertEquals("Bearer admin-token", request.getHeader("Authorization"))
        assertEquals("matching_image", request.requestUrl!!.queryParameter("type"))
        assertEquals("2", request.requestUrl!!.queryParameter("page"))
        assertEquals("buku", request.requestUrl!!.queryParameter("search"))
    }

    @Test fun failedImageUploadKeepsIdAndRetryUpdatesSameQuestion() = runBlocking {
        respond(question)
        server.enqueue(MockResponse().setResponseCode(500).setBody("""{"message":"Upload gagal"}"""))
        val first = repository.saveAdminQuestion(null, "matching_image", "كتاب", "", "", byteArrayOf(1, 2)) as ApiResult.Success
        assertEquals(42, first.data.question.id)
        assertNotNull(first.data.imageError)
        assertEquals("POST", server.takeRequest().method)
        val upload = server.takeRequest()
        assertEquals("PUT", upload.method)
        assertEquals("/api/v1/admin/questions/42/image", upload.path)
        assertTrue(upload.body.clone().readUtf8().contains("Content-Type: image/png"))
        assertTrue(upload.body.readUtf8().contains("name=\"image\""))

        respond(question)
        respond(question.replace("null", "\"http://test/image.jpg\""))
        val retry = repository.saveAdminQuestion(first.data.question.id, "matching_image", "كتاب", "", "", byteArrayOf(1, 2)) as ApiResult.Success
        assertNull(retry.data.imageError)
        val update = server.takeRequest()
        assertEquals("PATCH", update.method)
        assertEquals("/api/v1/admin/questions/42", update.path)
        val body = JsonParser.parseString(update.body.readUtf8()).asJsonObject
        assertFalse(body.has("type"))
        assertFalse(body.has("meaning"))
        assertEquals("", body["transliteration"].asString)
        assertEquals("/api/v1/admin/questions/42/image", server.takeRequest().path)
        assertEquals(4, server.requestCount)
    }

    @Test fun oversizedImageDoesNotCreateQuestion() = runBlocking {
        val result = repository.saveAdminQuestion(null, "matching_image", "كتاب", "", "", ByteArray(5 * 1024 * 1024 + 1))
        assertTrue(result is ApiResult.Failure)
        assertEquals(0, server.requestCount)
    }

    @Test fun createMultipleChoiceSendsAnswerAndTrimsInput() = runBlocking {
        respond("""{"id":43,"type":"multiple_choice","arabic":"كتاب","meaning":"buku"}""")
        assertTrue(repository.saveAdminQuestion(null, "multiple_choice", " كتاب ", " buku ", "") is ApiResult.Success)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        val body = JsonParser.parseString(request.body.readUtf8()).asJsonObject
        assertEquals("كتاب", body["arabic"].asString)
        assertEquals("buku", body["meaning"].asString)
        assertEquals("multiple_choice", body["type"].asString)
        assertEquals(1, server.requestCount)
    }

    @Test fun managingUserPreservesAdminSessionAndOmitsUnchangedPassword() = runBlocking {
        val user = """{"id":2,"email":"user@example.com","username":"user","role":"user","is_active":true}"""
        respond(user)
        assertTrue(repository.createAdminUser(AdminUserCreateBody("user@example.com", "user", "test-password", null)) is ApiResult.Success)
        assertEquals("/api/v1/admin/users", server.takeRequest().path)
        respond(user)
        assertTrue(repository.updateAdminUser(2, AdminUserUpdateBody("user@example.com", "user", "Name")) is ApiResult.Success)
        val request = server.takeRequest()
        assertEquals("PATCH", request.method)
        val body = JsonParser.parseString(request.body.readUtf8()).asJsonObject
        assertFalse(body.has("password"))
        assertFalse(body.has("role"))
        assertEquals("admin-token", storage.accessToken)
        assertEquals(1, storage.user!!.id)
    }

    @Test fun rejectedDeletionIsReportedAsFailure() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(403).setBody("""{"message":"Akses ditolak"}"""))
        val result = repository.deleteAdminQuestion(42) as ApiResult.Failure
        assertEquals("Akses ditolak", result.message)
        assertEquals("DELETE", server.takeRequest().method)
    }
}
