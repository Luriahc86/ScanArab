package com.example.siarab.data

import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class MatchingRepositoryTest {
    @Test fun matchingLoadsImagesAndSubmitsSelectedIds() = runBlocking {
        MockWebServer().use { server ->
            server.start()
            val storage = InMemorySessionStorage().apply {
                save("token", "session", StoredUser(1, "u@example.com", "user", null))
            }
            val repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
            server.enqueue(MockResponse().setBody("""{"status":"success","data":{"pairs":[{"question_id":81,"arabic":"كتاب","transliteration":"Kitab"}],"images":[{"image_id":81,"image_url":"http://example.com/uploads/a.jpg"}]}}"""))
            val quiz = repository.matchingQuiz() as ApiResult.Success
            assertEquals(81, quiz.data.pairs.single().questionId)
            assertEquals(81, quiz.data.images.single().imageId)
            val get = server.takeRequest()
            assertEquals("/api/v1/quiz/matching?limit=4", get.path)
            assertEquals("Bearer token", get.getHeader("Authorization"))
            server.enqueue(MockResponse().setBody("""{"status":"success","data":{"total":1,"correct":0,"score":0,"results":[{"question_id":81,"selected_image_id":82,"correct_image_id":81,"is_correct":false}]}}"""))
            val result = repository.submitMatching(listOf(MatchingAnswerBody(81, 82)), "test-round") as ApiResult.Success
            assertEquals(0, result.data.score)
            assertFalse(result.data.results.single().isCorrect)
            val post = server.takeRequest()
            assertEquals("/api/v1/quiz/matching/submit", post.path)
            assertEquals("POST", post.method)
            assertEquals("test-round", post.getHeader("Idempotency-Key"))
            val answer = JsonParser.parseString(post.body.readUtf8()).asJsonObject["answers"].asJsonArray[0].asJsonObject
            assertEquals(81, answer["question_id"].asInt)
            assertEquals(82, answer["selected_image_id"].asInt)
        }
    }

    @Test fun matchingReportsBackendFailure() = runBlocking {
        MockWebServer().use { server ->
            server.start()
            val storage = InMemorySessionStorage()
            val repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
            server.enqueue(MockResponse().setResponseCode(409).setBody("""{"status":"error","error_code":"QUIZ_NOT_ENOUGH_QUESTIONS","message":"Soal belum cukup"}"""))
            val result = repository.matchingQuiz() as ApiResult.Failure
            assertEquals("QUIZ_NOT_ENOUGH_QUESTIONS", result.errorCode)
            assertEquals("Soal belum cukup", result.message)
        }
    }
}
