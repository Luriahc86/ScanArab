package com.example.siarab.ui.quiz

import androidx.compose.runtime.*
import com.example.siarab.data.*

class MatchingQuizState {
    var quiz by mutableStateOf<MatchingQuizDto?>(null)
        private set
    var answers by mutableStateOf<Map<Int, Int>>(emptyMap())
        private set
    var selectedQuestion by mutableStateOf<Int?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var submitting by mutableStateOf(false)
        private set
    var result by mutableStateOf<QuizSubmitDto?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    val complete get() = quiz?.let { it.pairs.size >= 4 && answers.size == it.pairs.size } == true

    suspend fun load(fetch: suspend () -> ApiResult<MatchingQuizDto>) {
        if (submitting) return
        loading = true
        quiz = null
        answers = emptyMap()
        result = null
        error = null
        selectedQuestion = null
        try {
            when (val response = fetch()) {
                is ApiResult.Failure -> error = response.message
                is ApiResult.Success -> {
                    val data = response.data
                    if (data.pairs.size < 4 || data.images.size < 4) {
                        error = "Belum cukup soal matching bergambar. Diperlukan sedikitnya 4 pasangan."
                    } else if (data.pairs.map { it.questionId }.toSet().size != data.pairs.size ||
                        data.images.map { it.imageId }.toSet().size != data.images.size ||
                        data.pairs.map { it.questionId }.toSet() != data.images.map { it.imageId }.toSet() ||
                        data.images.any { it.imageUrl.isBlank() }) {
                        error = "Data pasangan gambar tidak lengkap. Muat ulang soal."
                    } else {
                        quiz = data
                        selectedQuestion = data.pairs.first().questionId
                    }
                }
            }
        } finally { loading = false }
    }

    fun selectQuestion(id: Int) {
        if (!submitting && result == null && quiz?.pairs?.any { it.questionId == id } == true) selectedQuestion = id
    }

    fun selectImage(id: Int) {
        val question = selectedQuestion ?: return
        if (submitting || result != null || quiz?.images?.any { it.imageId == id } != true) return
        answers = answers.filterValues { it != id } + (question to id)
        selectedQuestion = quiz?.pairs?.firstOrNull { it.questionId !in answers }?.questionId ?: question
        error = null
    }

    suspend fun submit(save: suspend (List<MatchingAnswerBody>) -> ApiResult<QuizSubmitDto>) {
        if (submitting || result != null || !complete) return
        submitting = true
        error = null
        try {
            val body = quiz!!.pairs.map { MatchingAnswerBody(it.questionId, answers.getValue(it.questionId)) }
            when (val response = save(body)) {
                is ApiResult.Success -> result = response.data
                is ApiResult.Failure -> error = response.message
            }
        } finally { submitting = false }
    }
}
