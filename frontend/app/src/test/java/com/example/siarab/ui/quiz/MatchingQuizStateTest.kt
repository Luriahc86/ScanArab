package com.example.siarab.ui.quiz

import com.example.siarab.data.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class MatchingQuizStateTest {
    private fun quiz() = MatchingQuizDto((1..4).map { MatchingPairDto(it * 10, "Arab $it") },
        (4 downTo 1).map { MatchingImageDto(it * 10, "https://example.com/$it.jpg") })

    @Test fun requiresAtLeastFourPairsAndValidImageIds() = runBlocking {
        val state = MatchingQuizState()
        state.load { ApiResult.Success(quiz().copy(pairs = quiz().pairs.take(3))) }
        assertNull(state.quiz)
        assertTrue(state.error!!.contains("4 pasangan"))
        state.load { ApiResult.Success(quiz().copy(images = quiz().images.map { it.copy(imageId = 10) })) }
        assertNull(state.quiz)
        assertNotNull(state.error)
        assertFalse(state.loading)
    }

    @Test fun choicesStayOnFailureRetryIsSingleAndNextSessionLoadsAgain() = runBlocking {
        val state = MatchingQuizState()
        var loads = 0
        val load: suspend () -> ApiResult<MatchingQuizDto> = { loads++; ApiResult.Success(quiz()) }
        state.load(load)
        for (id in listOf(10, 20, 30, 40)) { state.selectQuestion(id); state.selectImage(id) }
        assertTrue(state.complete)
        state.submit { answers ->
            assertEquals(listOf(10, 20, 30, 40), answers.map { it.selectedImageId })
            ApiResult.Failure("HTTP_503", "Belum tersimpan")
        }
        assertNull(state.result)
        assertEquals(4, state.answers.size)
        val response = CompletableDeferred<ApiResult<QuizSubmitDto>>()
        var requests = 0
        val first = launch(start = CoroutineStart.UNDISPATCHED) { state.submit { requests++; response.await() } }
        state.submit { requests++; ApiResult.Success(QuizSubmitDto(4, 4, 100)) }
        assertEquals(1, requests)
        assertTrue(state.submitting)
        state.selectImage(20)
        assertEquals(4, state.answers.size)
        response.complete(ApiResult.Success(QuizSubmitDto(4, 3, 75)))
        first.join()
        assertEquals(75, state.result?.score)
        state.submit { error("Already saved") }
        state.load(load)
        assertEquals(2, loads)
        assertTrue(state.answers.isEmpty())
        assertNull(state.result)
    }

    @Test fun reusingImageMovesAssignmentInsteadOfDuplicatingIt() = runBlocking {
        val state = MatchingQuizState()
        state.load { ApiResult.Success(quiz()) }
        state.selectQuestion(10); state.selectImage(40)
        state.selectQuestion(20); state.selectImage(40)
        assertFalse(state.answers.containsKey(10))
        assertEquals(mapOf(20 to 40), state.answers)
        assertFalse(state.complete)
    }
}
