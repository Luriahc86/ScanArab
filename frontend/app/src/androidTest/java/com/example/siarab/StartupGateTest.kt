package com.example.siarab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.performClick
import com.example.siarab.data.ApiClient
import com.example.siarab.data.InMemorySessionStorage
import com.example.siarab.data.ScanArabRepository
import com.example.siarab.data.StoredUser
import com.example.siarab.navigation.StartupGate
import com.example.siarab.ui.theme.SIARABTheme
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.TimeUnit

class StartupGateTest {
    @get:Rule val compose = createComposeRule()

    @Test fun sessionRequestStartsBeforeSplashFinishes() {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(
                """{"status":"success","data":{"id":1,"email":"a@example.com","username":"test","role":"user","is_active":true}}"""
            ))
            val storage = InMemorySessionStorage().apply { save("token", "session", StoredUser(1, "a@example.com", "test", null, "user")) }
            val repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
            compose.mainClock.autoAdvance = false
            var splashFinished = false
            compose.setContent {
                var sessionReady by remember { mutableStateOf(false) }
                SIARABTheme {
                    StartupGate(repository, false, splashFinished = false, sessionReady = sessionReady,
                        onSplashFinished = { splashFinished = true }, onSessionReady = { sessionReady = true })
                }
            }
            compose.mainClock.advanceTimeBy(100)
            val request = server.takeRequest(5, TimeUnit.SECONDS)
            assertNotNull("Session check should start while splash animation is in progress", request)
            assertEquals("/api/v1/auth/me", request!!.path)
            assertFalse(splashFinished)
        } finally { server.shutdown() }
    }

    @Test fun slowSessionShowsCenteredLoadingAfterSplash() {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(MockResponse().setResponseCode(200).setBodyDelay(5, TimeUnit.SECONDS).setBody("{}"))
            val storage = InMemorySessionStorage().apply { save("token", "session", StoredUser(1, "a@example.com", "test", null, "user")) }
            val repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
            compose.setContent {
                SIARABTheme { StartupGate(repository, false, splashFinished = true, sessionReady = false, onSplashFinished = {}, onSessionReady = {}) }
            }
            compose.onNodeWithText("Memeriksa sesi akun…").assertIsDisplayed()
            val label = compose.onNodeWithText("Memeriksa sesi akun…").getUnclippedBoundsInRoot()
            val root = compose.onRoot().getUnclippedBoundsInRoot()
            assertTrue(kotlin.math.abs((label.left.value + label.right.value) / 2 - root.right.value / 2) < 2f)
            assertTrue(kotlin.math.abs((label.top.value + label.bottom.value) / 2 - root.bottom.value / 2) < 60f)
        } finally { server.shutdown() }
    }

    @Test fun connectionFailureKeepsSessionAndAllowsRetry() {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(MockResponse().setResponseCode(503).setHeader("Content-Type", "application/json")
                .setBody("""{"status":"error","message":"Server belum siap"}"""))
            server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(
                """{"status":"success","data":{"id":1,"email":"a@example.com","username":"test","role":"user","is_active":true}}"""
            ))
            val storage = InMemorySessionStorage().apply { save("token", "session", StoredUser(1, "a@example.com", "test", null, "user")) }
            val repository = ScanArabRepository(ApiClient.create(server.url("/api/v1/").toString(), storage), storage)
            var resolved: StoredUser? = null
            compose.setContent {
                SIARABTheme { StartupGate(repository, false, splashFinished = true, sessionReady = false, onSplashFinished = {}, onSessionReady = { resolved = it }) }
            }
            compose.waitUntil(timeoutMillis = 10000) {
                compose.onAllNodes(androidx.compose.ui.test.hasText("Coba lagi")).fetchSemanticsNodes().isNotEmpty()
            }
            assertEquals("token", storage.accessToken)
            compose.onNodeWithText("Coba lagi").performClick()
            compose.waitUntil(timeoutMillis = 10000) { resolved != null }
            assertEquals("user", resolved?.role)
        } finally { server.shutdown() }
    }
}
