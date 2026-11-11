package com.example.siarab

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.siarab.data.*
import com.example.siarab.ui.quiz.MatchingKataGambarScreen
import com.example.siarab.ui.theme.SIARABTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

class MatchingFlowTest {
    @get:Rule val compose = createComposeRule()

    @Test fun adminImageUploadPreservesPngTransparency() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("matching-alpha-", ".png", context.cacheDir)
        try {
            val original = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
            original.setPixel(8, 8, android.graphics.Color.RED)
            file.outputStream().use { assertTrue(original.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            val encoded = loadMatchingImageForUpload(context, Uri.fromFile(file))!!
            val decoded = BitmapFactory.decodeByteArray(encoded, 0, encoded.size)!!
            assertEquals(0, android.graphics.Color.alpha(decoded.getPixel(0, 0)))
            assertEquals(255, android.graphics.Color.alpha(decoded.getPixel(8, 8)))
        } finally { file.delete() }
    }

    @Test fun textRemainsVisibleInBothThemes() {
        val dark = mutableStateOf(false)
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        compose.setContent {
            SIARABTheme(darkTheme = dark.value) {
                MatchingKataGambarScreen(
                    darkTheme = dark.value, onBackClick = {}, onHomeClick = {}, onHistoryClick = {},
                    onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {},
                    loadQuestions = { ApiResult.Success(MatchingQuizDto(
                        (1..4).map { MatchingPairDto(it, "كِتَابٌ") },
                        (1..4).map { MatchingImageDto(it, "image-$it") }
                    )) },
                    submitAnswers = { _, _ -> ApiResult.Failure("unused", "unused") },
                    loadPicture = { bitmap }
                )
            }
        }
        for (isDark in listOf(false, true)) {
            compose.runOnIdle { dark.value = isDark }
            compose.onNodeWithText("Matching Gambar").assertIsDisplayed()
            for (label in listOf("Terpasang 0 dari 4", "كِتَابٌ")) {
                val node = if (label == "كِتَابٌ") compose.onAllNodesWithText(label).onFirst() else compose.onNodeWithText(label)
                val pixels = node.performScrollTo().captureToImage().toPixelMap()
                var contrastingPixels = 0
                for (y in 0 until pixels.height) for (x in 0 until pixels.width) {
                    val color = pixels[x, y]
                    val brightness = (color.red + color.green + color.blue) / 3
                    if (if (isDark) brightness > 0.7f else brightness < 0.3f) contrastingPixels++
                }
                assertTrue("Teks $label tidak kontras pada tema $isDark", contrastingPixels > 10)
            }
        }
        compose.onAllNodesWithText("كِتَابٌ").onFirst().performScrollTo().performClick()
        compose.onNodeWithContentDescription("Gambar pilihan 1").performScrollTo().performClick()
        for (isDark in listOf(false, true)) {
            compose.runOnIdle { dark.value = isDark }
            val cards = listOf(
                compose.onAllNodesWithText("كِتَابٌ").onFirst(),
                compose.onNodeWithContentDescription("Gambar pilihan 1")
            )
            cards.forEach { card ->
                val pixels = card.performScrollTo().captureToImage().toPixelMap()
                var greenPixels = 0
                for (y in 0 until pixels.height) for (x in 0 until pixels.width) {
                    val color = pixels[x, y]
                    if (color.green > color.red + 0.15f && color.green > color.blue + 0.05f) greenPixels++
                }
                assertTrue("Pasangan benar tidak memiliki tanda hijau pada tema $isDark", greenPixels > 10)
            }
        }
    }

    @Test fun exitStartsFreshAndCompletedQuizSendsSelectedImageIds() {
        val show = mutableStateOf(true)
        var loads = 0
        var sent: List<MatchingAnswerBody>? = null
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        compose.setContent {
            SIARABTheme {
                if (show.value) MatchingKataGambarScreen(
                    darkTheme = false, onBackClick = { show.value = false },
                    onHomeClick = {}, onHistoryClick = {}, onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {},
                    loadQuestions = {
                        loads++
                        ApiResult.Success(MatchingQuizDto(
                            (1..4).map { MatchingPairDto(it, "كلمة $it") },
                            (1..4).reversed().map { MatchingImageDto(it, "image-$it") }
                        ))
                    },
                    submitAnswers = { answers, _ ->
                        sent = answers
                        ApiResult.Success(MatchingResultDto(5, 4, 80,
                            answers.map { MatchingAnswerResultDto(it.questionId, it.selectedImageId, it.questionId, it.questionId == it.selectedImageId) }))
                    },
                    loadPicture = { bitmap }
                )
            }
        }
        compose.onNodeWithText("كلمة 1").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Gambar pilihan 2").performScrollTo().performClick()
        compose.onNodeWithText("Terpasang 0 dari 4").assertExists()
        compose.onNodeWithText("Jawaban salah. Coba pilih gambar lain.").assertExists()
        compose.onNodeWithText("كلمة 1").assertIsEnabled()
        compose.onNodeWithContentDescription("Gambar pilihan 2").assertIsEnabled()
        compose.onNodeWithContentDescription("Kembali").performClick()
        compose.runOnIdle { assertNull(sent); show.value = true }
        compose.onNodeWithText("Terpasang 0 dari 4").assertExists()
        compose.onNodeWithText("كلمة 1").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Gambar pilihan 2").performScrollTo().performClick()
        compose.onNodeWithText("Jawaban salah. Coba pilih gambar lain.").assertExists()
        compose.onNodeWithContentDescription("Gambar pilihan 1").performScrollTo().performClick()
        compose.onNodeWithText("Terpasang 1 dari 4").assertExists()
        compose.onNodeWithText("كلمة 1").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Gambar pilihan 1").assertIsNotEnabled()
        for (question in 2..4) {
            compose.onNodeWithText("كلمة $question").performScrollTo().performClick()
            compose.onNodeWithContentDescription("Gambar pilihan $question").performScrollTo().performClick()
        }
        compose.onNodeWithText("Hasil tersimpan").assertExists()
        compose.onNodeWithText("Nilai: 80").assertExists()
        compose.onNodeWithText("Jumlah percobaan: 5").assertExists()
        compose.onAllNodesWithText("Salah").assertCountEquals(1)
        compose.onAllNodesWithText("Benar").assertCountEquals(4)
        compose.runOnIdle {
            assertEquals(2, loads)
            assertEquals(listOf(1, 1, 2, 3, 4), sent!!.map { it.questionId })
            assertEquals(listOf(2, 1, 2, 3, 4), sent!!.map { it.selectedImageId })
        }
    }
}
