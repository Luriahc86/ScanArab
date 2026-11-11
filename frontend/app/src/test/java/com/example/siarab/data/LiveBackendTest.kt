package com.example.siarab.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.zip.CRC32
import java.util.zip.Deflater

// Test integrasi ke backend SUNGGUHAN, untuk memastikan model JSON di app
// cocok dengan kontrak backend. Dilewati kecuali alamatnya diberikan:
//   gradlew testDebugUnitTest -PSCANARAB_TEST_API_URL=http://localhost:8000/api/v1/
// Backend perlu RATE_LIMIT_ENABLED=false karena test ini mendaftar beberapa akun.
class LiveBackendTest {

    private val baseUrl = System.getProperty("scanarab.testApiUrl").orEmpty()

    private fun newRepository(storage: SessionStorage = InMemorySessionStorage()) =
        ScanArabRepository(ApiClient.create(baseUrl, storage), storage, "live-test")

    private fun <T> ApiResult<T>.ok(): T {
        if (this is ApiResult.Failure) throw AssertionError("$errorCode: $message")
        return (this as ApiResult.Success).data
    }

    @Test
    fun fullUserJourney(): Unit = runBlocking {
        assumeTrue("SCANARAB_TEST_API_URL tidak diisi", baseUrl.isNotBlank())

        assumeTrue("Pengujian mutasi memerlukan akun/data uji yang diizinkan", System.getProperty("scanarab.allowMutationTests") == "true")

        val storage = InMemorySessionStorage()
        val repo = newRepository(storage)
        val email = "live${UUID.randomUUID().toString().take(8)}@example.com"

        // Register (username dibuat otomatis) lalu langsung login.
        val user = repo.register("Tester Live", email, "password123").ok()
        assertEquals(email, user.email)
        assertEquals("Tester Live", user.displayName)
        assertNotNull(storage.accessToken)

        // Email sudah dipakai.
        val dup = repo.register("X", email, "password123") as ApiResult.Failure
        assertEquals("EMAIL_TAKEN", dup.errorCode)

        // Profil & edit profil.
        assertEquals(email, repo.refreshProfile().ok().email)
        assertEquals("Nama Baru", repo.updateProfile("Nama Baru").ok().fullName)

        // Akun baru: statistik nol semua, grafik tetap 7 hari.
        val emptyStats = repo.stats().ok()
        assertEquals(0, emptyStats.totalScans)
        assertEquals(7, emptyStats.week.days.size)

        // Scan dua kali (backend mode mock), tersimpan ke riwayat.
        val scan = repo.recognize(tinyPng(), "scan.png", "image/png").ok()
        assertTrue(scan.harakat.isNotBlank())
        assertTrue(scan.translation.isNotBlank())
        assertNotNull(scan.scanId)
        repo.recognize(tinyPng(), "scan.png", "image/png").ok()

        // File bukan gambar ditolak dengan error yang jelas.
        val bad = repo.recognize("bukan gambar".toByteArray(), "a.txt", "text/plain") as ApiResult.Failure
        assertEquals("INVALID_IMAGE", bad.errorCode)

        // Riwayat.
        val history = repo.history().ok()
        assertEquals(2, history.pagination.totalItems)
        val first = history.items.first()
        assertNotNull(first.vocab)
        assertTrue(first.scannedAt.startsWith("20"))
        assertEquals(first.id, repo.historyDetail(first.id).ok().id)
        repo.deleteHistory(first.id).ok()
        assertEquals(1, repo.history().ok().pagination.totalItems)
        assertEquals("HISTORY_NOT_FOUND", (repo.historyDetail(first.id) as ApiResult.Failure).errorCode)

        // Kuis: ambil soal, jawab separuh benar, kirim.
        val questions = repo.quizQuestions(10).ok()
        assertEquals(10, questions.size)
        questions.forEach {
            assertEquals("arabic_to_indonesian", it.questionType)
            assertEquals(4, it.options.size)
            assertTrue(it.correctAnswer in it.options)
        }
        val answers = questions.mapIndexed { i, q ->
            QuizAnswerBody(q.wordId, q.questionType, if (i % 2 == 0) q.correctAnswer else "salah")
        }
        val submit = repo.submitQuiz(answers, java.util.UUID.randomUUID().toString()).ok()
        assertEquals(10, submit.total)
        assertEquals(50, submit.score)

        val quizSummary = repo.quizSummary().ok()
        assertEquals(10, quizSummary.today.answered)

        val stats = repo.stats().ok()
        assertEquals(1, stats.totalScans)
        assertEquals(10, stats.quiz.answered)
        assertEquals(50, stats.quiz.accuracy)

        // Login di "HP kedua", lalu ganti password di HP pertama:
        // token HP kedua harus ditolak dan sesinya dihapus.
        val otherStorage = InMemorySessionStorage()
        val otherRepo = newRepository(otherStorage)
        otherRepo.login(email, "password123").ok()

        val wrongOld = repo.changePassword("salahsalah", "passwordBaru1") as ApiResult.Failure
        assertEquals("WRONG_CURRENT_PASSWORD", wrongOld.errorCode)
        repo.changePassword("password123", "passwordBaru1").ok()

        val rejected = otherRepo.history() as ApiResult.Failure
        assertEquals("TOKEN_INVALID", rejected.errorCode)
        assertNull(otherStorage.accessToken)

        // HP pertama masih login dengan token baru.
        repo.history().ok()

        // Lupa password selalu sukses (tidak membocorkan email terdaftar).
        repo.forgotPassword(email).ok()
        repo.forgotPassword("tidakada${UUID.randomUUID()}@example.com").ok()

        // Logout: token lama tidak bisa dipakai lagi.
        val tokenBeforeLogout = storage.accessToken!!
        repo.logout().ok()
        assertNull(storage.accessToken)
        val reuse = InMemorySessionStorage().apply {
            save(tokenBeforeLogout, "x", StoredUser(0, email, "x", null))
        }
        assertEquals("TOKEN_INVALID", (newRepository(reuse).history() as ApiResult.Failure).errorCode)

        // Login dengan password lama gagal, password baru berhasil.
        assertEquals("INVALID_CREDENTIALS", (repo.login(email, "password123") as ApiResult.Failure).errorCode)
        repo.login(email, "passwordBaru1").ok()
    }

    // PNG putih 8x8 yang valid, dibuat tanpa library Android.
    private fun tinyPng(): ByteArray {
        val width = 8
        val height = 8
        val raw = ByteArrayOutputStream()
        repeat(height) {
            raw.write(0)
            repeat(width) { raw.write(byteArrayOf(-1, -1, -1)) }
        }
        val deflater = Deflater().apply { setInput(raw.toByteArray()); finish() }
        val compressed = ByteArrayOutputStream()
        val buffer = ByteArray(1024)
        while (!deflater.finished()) {
            compressed.write(buffer, 0, deflater.deflate(buffer))
        }

        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10))
        fun chunk(type: String, data: ByteArray) {
            out.write(intBytes(data.size))
            val typeBytes = type.toByteArray()
            out.write(typeBytes)
            out.write(data)
            val crc = CRC32().apply { update(typeBytes); update(data) }
            out.write(intBytes(crc.value.toInt()))
        }
        chunk("IHDR", intBytes(width) + intBytes(height) + byteArrayOf(8, 2, 0, 0, 0))
        chunk("IDAT", compressed.toByteArray())
        chunk("IEND", ByteArray(0))
        return out.toByteArray()
    }

    private fun intBytes(value: Int) = byteArrayOf(
        (value ushr 24).toByte(), (value ushr 16).toByte(), (value ushr 8).toByte(), value.toByte()
    )
}
