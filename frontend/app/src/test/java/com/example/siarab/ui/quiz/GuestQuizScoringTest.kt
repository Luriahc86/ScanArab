package com.example.siarab.ui.quiz

import com.example.siarab.data.MatchingAnswerBody
import com.example.siarab.data.QuizQuestionDto
import com.example.siarab.ui.model.toPilihanGanda
import org.junit.Assert.assertEquals
import org.junit.Test

class GuestQuizScoringTest {
    @Test fun multipleChoiceScoresWithoutNetwork() {
        val question = QuizQuestionDto(1, 1, "arabic_to_indonesian", "كتاب", null, listOf("Buku", "Pena"), "Buku").toPilihanGanda()
        val result = scoreGuestMultipleChoice(listOf(question to "Buku", question to "Pena"))
        assertEquals(1, result.correct)
        assertEquals(50, result.score)
    }

    @Test fun matchingCountsRetriesAndDistinctCorrectPairs() {
        val answers = listOf(MatchingAnswerBody(1, 2)) + (1..4).map { MatchingAnswerBody(it, it) }
        val result = scoreGuestMatching(answers)
        assertEquals(4, result.correct)
        assertEquals(5, result.total)
        assertEquals(80, result.score)
    }
}
