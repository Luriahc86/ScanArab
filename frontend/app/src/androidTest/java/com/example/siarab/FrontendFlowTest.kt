package com.example.siarab

import androidx.compose.runtime.mutableStateOf
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.OnBackPressedDispatcher
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.siarab.data.*
import com.example.siarab.ui.admin.AdminAccountsScreen
import com.example.siarab.ui.auth.SessionCheckScreen
import com.example.siarab.ui.home.HomeScreen
import com.example.siarab.ui.model.toPilihanGanda
import com.example.siarab.ui.quiz.PilihanGandaScreen
import com.example.siarab.ui.theme.SIARABTheme
import kotlinx.coroutines.CompletableDeferred
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.TimeUnit

/** Test fixtures hanya berada di androidTest; tidak menggantikan integrasi aplikasi. */
class FrontendFlowTest {
    @get:Rule val compose = createComposeRule()

    @Test fun leavingQuizWithArrowOrSystemBackStartsFreshWithoutSubmitting() {
        val showQuiz = mutableStateOf(true)
        var loads = 0
        var submits = 0
        lateinit var backDispatcher: OnBackPressedDispatcher
        compose.setContent {
            backDispatcher = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            SIARABTheme {
                if (showQuiz.value) {
                    PilihanGandaScreen(false, { showQuiz.value = false }, {}, {}, {}, {}, {},
                        loadQuestions = {
                            loads++
                            ApiResult.Success(listOf(
                                QuizQuestionDto(1, 42, "arabic_to_indonesian", "كتاب", null,
                                    listOf("Buku", "Pena", "Meja", "Kursi"), "Buku").toPilihanGanda(),
                                QuizQuestionDto(2, 43, "arabic_to_indonesian", "بيت", null,
                                    listOf("Rumah", "Tas", "Pintu", "Air"), "Rumah").toPilihanGanda()
                            ))
                        },
                        onQuizFinished = { _, _ -> submits++; ApiResult.Success(QuizSubmitDto(2, 2, 100)) }
                    )
                }
            }
        }
        compose.onNodeWithText("Buku").performScrollTo().performClick()
        compose.onNodeWithText("Soal Berikutnya →").performScrollTo().performClick()
        compose.onNodeWithText("Soal 2 dari 2").assertExists()
        compose.onNodeWithContentDescription("Kembali").performScrollTo().performClick()
        compose.runOnIdle { assertFalse(showQuiz.value); assertEquals(0, submits); showQuiz.value = true }
        compose.onNodeWithText("Soal 1 dari 2").assertExists()
        compose.runOnIdle { assertEquals(2, loads); backDispatcher.onBackPressed() }
        compose.runOnIdle { assertFalse(showQuiz.value); assertEquals(0, submits); showQuiz.value = true }
        compose.onNodeWithText("Soal 1 dari 2").assertExists()
        compose.runOnIdle { assertEquals(3, loads); assertEquals(0, submits) }
    }

    @Test fun homeOnlyScanButtonNavigatesInBothThemes() {
        val dark = mutableStateOf(false)
        var scans = 0
        compose.setContent {
            SIARABTheme(darkTheme = dark.value) {
                HomeScreen(darkTheme = dark.value, userName = "Pengujian UI", onScanClick = { scans++ })
            }
        }
        for (theme in listOf(false, true)) {
            compose.runOnIdle { dark.value = theme }
            compose.onNodeWithText("Scan Kosa Kata").performTouchInput { click() }
            compose.runOnIdle { assertEquals(if (theme) 1 else 0, scans) }
            compose.onNodeWithText("Mulai Scan").performClick()
            compose.runOnIdle { assertEquals(if (theme) 2 else 1, scans) }
            compose.onNodeWithText("Scan hari ini").assertExists()
            compose.onNodeWithText("Target quiz hari ini").assertDoesNotExist()
            compose.onNodeWithText("Soal quiz dijawab").assertDoesNotExist()
        }
    }

    @Test fun failedQuizSubmissionCanRetryOnceAndNextSessionReloads() {
        var loads = 0
        var submits = 0
        val requestKeys = mutableListOf<String>()
        val response = CompletableDeferred<ApiResult<QuizSubmitDto>>()
        compose.setContent {
            SIARABTheme {
                PilihanGandaScreen(false, {}, {}, {}, {}, {}, {},
                    loadQuestions = {
                        loads++
                        ApiResult.Success(listOf(QuizQuestionDto(1, 42, "arabic_to_indonesian", "كتاب", null,
                            listOf("Buku", "Pena", "Meja", "Kursi"), "Buku").toPilihanGanda()))
                    },
                    onQuizFinished = { answers, requestKey ->
                        assertEquals(42, answers.single().first.wordId)
                        requestKeys.add(requestKey)
                        submits++
                        if (submits == 1) ApiResult.Failure("HTTP_503", "Penyimpanan gagal") else response.await()
                    }
                )
            }
        }
        compose.onNodeWithText("Buku").performScrollTo().performClick()
        compose.onNodeWithText("Lihat Hasil").performScrollTo().performClick()
        compose.onNodeWithText("Hasil tersimpan").assertDoesNotExist()
        compose.onNodeWithText("Penyimpanan gagal").assertExists()
        compose.onNodeWithText("Coba simpan lagi").performClick()
        compose.onNodeWithText("Coba simpan lagi").assertDoesNotExist()
        compose.runOnIdle { assertEquals(2, submits); assertEquals(requestKeys[0], requestKeys[1]); response.complete(ApiResult.Success(QuizSubmitDto(1, 1, 100))) }
        compose.onNodeWithText("Hasil tersimpan").assertExists()
        compose.onNodeWithText("Ulangi Quiz").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(2, loads); assertEquals(2, submits) }
    }

    @Test fun sessionIsNotOpenedUntilServerConfirmsAndNetworkErrorKeepsToken() {
        MockWebServer().use { server ->
            server.start()
            val storage = InMemorySessionStorage().apply { save("test-session", "test-id", StoredUser(1, "test@example.com", "tester", null, "user")) }
            val repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
            server.enqueue(MockResponse().setResponseCode(503).setBody("""{"status":"error","message":"Server sementara tidak tersedia"}"""))
            var ready: StoredUser? = null
            var opened = false
            compose.setContent { SIARABTheme { SessionCheckScreen(repository) { ready = it; opened = true } } }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Coba lagi").fetchSemanticsNodes().isNotEmpty() }
            compose.runOnIdle { assertFalse(opened); assertEquals("test-session", storage.accessToken) }
            server.enqueue(MockResponse().setBodyDelay(400, TimeUnit.MILLISECONDS).setBody("""{"status":"success","data":{"id":1,"email":"test@example.com","username":"tester","is_active":true,"role":"admin"}}"""))
            compose.onNodeWithText("Coba lagi").performClick()
            compose.runOnIdle { assertFalse(opened) }
            compose.waitUntil(10_000) { opened }
            compose.runOnIdle { assertTrue(ready?.isAdmin == true) }
        }
    }

    @Test fun failedAccountDeletionKeepsUserAndAdminHasNoDeleteAction() {
        MockWebServer().use { server ->
            server.start()
            val storage = InMemorySessionStorage()
            val repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
            server.enqueue(MockResponse().setBody("""{"status":"success","data":{"items":[{"id":1,"email":"admin@example.com","username":"admin","role":"admin","is_active":true},{"id":2,"email":"user@example.com","username":"tester","role":"user","is_active":true}],"pagination":{"current_page":1,"total_pages":1,"total_items":2,"limit":20}}}"""))
            compose.setContent { SIARABTheme { AdminAccountsScreen(repository) {} } }
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Nonaktifkan").fetchSemanticsNodes().isNotEmpty() }
            compose.onAllNodesWithText("Nonaktifkan").assertCountEquals(1)
            compose.onNodeWithText("Nonaktifkan").performScrollTo().performClick()
            server.enqueue(MockResponse().setResponseCode(403).setBody("""{"status":"error","message":"Penghapusan ditolak"}"""))
            compose.onAllNodesWithText("Nonaktifkan").onLast().performClick()
            compose.waitUntil(10_000) { compose.onAllNodesWithText("Penghapusan ditolak").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("user@example.com").assertExists()
            compose.onNodeWithText("admin@example.com").assertExists()
            compose.runOnIdle { assertEquals(2, server.requestCount) }
        }
    }
}
