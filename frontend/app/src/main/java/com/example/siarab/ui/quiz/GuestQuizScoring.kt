package com.example.siarab.ui.quiz

import com.example.siarab.data.MatchingAnswerBody
import com.example.siarab.data.MatchingAnswerResultDto
import com.example.siarab.data.MatchingResultDto
import com.example.siarab.data.QuizSubmitDto
import kotlin.math.roundToInt

internal fun scoreGuestMultipleChoice(answers: List<Pair<PilihanGandaQuestion, String>>): QuizSubmitDto {
    require(answers.isNotEmpty())
    val correct = answers.count { (question, selected) -> selected.trim().equals(question.correctAnswer.trim(), ignoreCase = true) }
    return QuizSubmitDto(answers.size, correct, (correct * 100.0 / answers.size).roundToInt())
}

internal fun scoreGuestMatching(answers: List<MatchingAnswerBody>): MatchingResultDto {
    require(answers.isNotEmpty())
    val results = answers.map { MatchingAnswerResultDto(it.questionId, it.selectedImageId, it.questionId, it.questionId == it.selectedImageId) }
    val correct = results.filter { it.isCorrect }.map { it.questionId }.distinct().size
    return MatchingResultDto(results.size, correct, (correct * 100.0 / results.size).roundToInt(), results)
}
