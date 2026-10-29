package com.example.siarab.data

import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

/** Opt-in public GET requests only. No registration, scan, submission, or deletion. */
class LiveReadOnlyBackendTest {
    @Test fun publicHealthAndVocabularyContract() {
        val base = System.getProperty("scanarab.testApiUrl").orEmpty().trimEnd('/')
        assumeTrue("SCANARAB_TEST_API_URL tidak diisi", base.isNotBlank())
        val client = OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS).build()
        fun get(path: String) = client.newCall(Request.Builder().url("$base/$path").get().build()).execute().use {
            assertTrue("GET $path HTTP ${it.code}", it.isSuccessful)
            JsonParser.parseString(it.body!!.string()).asJsonObject
        }
        // /health adalah pengecualian: tidak memakai ApiEnvelope.
        val health = get("health")
        assertTrue(health["status"].asString in listOf("healthy", "degraded"))
        assertTrue(health["services"].asJsonObject.has("database"))
        val vocabulary = get("vocabulary?page=1&limit=1")
        assertEquals("success", vocabulary["status"].asString)
        assertTrue(vocabulary["data"].asJsonObject["pagination"].asJsonObject["total_items"].asInt >= 0)
    }
}
