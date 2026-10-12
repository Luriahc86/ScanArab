package com.example.siarab.viewmodel

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.siarab.data.ApiResult
import com.example.siarab.data.remote.QuizAnswerIn
import com.example.siarab.ui.quiz.PilihanGandaQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// =============================================================
// KUIS PILIHAN GANDA
// =============================================================
// Alur backend: GET /quiz/vocab -> jawab semua soal -> POST /quiz/submit.
// Kalau user keluar di tengah kuis, submit tidak dipanggil.

class QuizViewModel(application: Application) : BaseViewModel(application) {

    // null = sedang memuat
    private val _questions = MutableStateFlow<List<PilihanGandaQuestion>?>(null)
    val questions: StateFlow<List<PilihanGandaQuestion>?> = _questions.asStateFlow()

    private val answers = mutableListOf<QuizAnswerIn>()

    /**
     * Mengambil soal baru. [onUnavailable] dipanggil bila soal tidak bisa
     * dibuat (misal 409 QUIZ_NOT_ENOUGH_VOCAB) supaya layar kuis kosong
     * tidak ditampilkan.
     */
    fun loadQuestions(onUnavailable: () -> Unit) {
        _questions.value = null
        answers.clear()

        viewModelScope.launch {
            when (val result = repository.quizQuestions(QUESTION_COUNT, QUESTION_TYPE)) {
                is ApiResult.Success -> {
                    val questions = result.data?.questions.orEmpty().map { question ->
                        PilihanGandaQuestion(
                            id = question.wordId,
                            arabic = question.prompt,
                            transliteration = question.phoneticTransliteration.orEmpty(),
                            correctAnswer = question.correctAnswer,
                            options = question.options
                        )
                    }

                    if (questions.isEmpty()) {
                        showMessage("Soal kuis belum tersedia.")
                        onUnavailable()
                    } else {
                        _questions.value = questions
                    }
                }
                is ApiResult.Failure -> {
                    showFailure(result)
                    onUnavailable()
                }
            }
        }
    }

    fun recordAnswer(question: PilihanGandaQuestion, answer: String) {
        answers.removeAll { it.wordId == question.id }
        answers += QuizAnswerIn(
            wordId = question.id,
            questionType = QUESTION_TYPE,
            selectedAnswer = answer
        )
    }

    fun submit() {
        if (answers.isEmpty()) return
        val toSubmit = answers.toList()
        answers.clear()

        viewModelScope.launch {
            val result = repository.submitQuiz(toSubmit)
            if (result is ApiResult.Failure) showFailure(result)
        }
    }

    private companion object {
        const val QUESTION_COUNT = 10
        // Layar menampilkan teks Arab dan pilihan arti Indonesia.
        const val QUESTION_TYPE = "arabic_to_indonesian"
    }
}
