package com.example.siarab.ui.admin

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import com.example.siarab.data.*

/** ID hasil create disimpan sebelum upload; retry tidak membuat soal baru. */
class QuestionEditorState(val type: String, initial: BankQuestionDto? = null) {
    var questionId by mutableStateOf(initial?.id)
        private set
    var arabic by mutableStateOf(initial?.arabic.orEmpty())
    var meaning by mutableStateOf(initial?.meaning.orEmpty())
    var transliteration by mutableStateOf(initial?.transliteration.orEmpty())
    var imageUrl by mutableStateOf(initial?.imageUrl)
        private set
    var imageUri by mutableStateOf<String?>(null)
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var savedArabic = initial?.arabic.orEmpty()
    private var savedMeaning = initial?.meaning.orEmpty()
    private var savedTransliteration = initial?.transliteration.orEmpty()
    val isMatching get() = type == QuestionTypes.MATCHING
    val pendingImage get() = questionId != null && isMatching && imageUrl == null

    suspend fun save(repository: ScanArabRepository, readImage: suspend (String) -> ApiResult<QuestionImageUpload>): Boolean {
        if (busy) return false
        error = when {
            arabic.trim().isEmpty() || arabic.length > 150 || !Regex("[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF]").containsMatchIn(arabic) -> "Isi tulisan Arab, maksimal 150 karakter."
            !isMatching && (meaning.trim().isEmpty() || meaning.length > 255) -> "Isi arti Indonesia, maksimal 255 karakter."
            !isMatching && transliteration.length > 150 -> "Transliterasi maksimal 150 karakter."
            isMatching && imageUrl == null && imageUri == null -> "Pilih gambar untuk soal matching."
            else -> null
        }
        if (error != null) return false
        busy = true
        try {
            val upload = imageUri?.let {
                when (val result = readImage(it)) {
                    is ApiResult.Success -> result.data
                    is ApiResult.Failure -> { error = result.message; return false }
                }
            }
            val changed = arabic.trim() != savedArabic || (!isMatching && (meaning.trim() != savedMeaning || transliteration.trim() != savedTransliteration))
            if (questionId == null || changed) {
                val body = QuestionBody(if (questionId == null) type else null, arabic.trim(),
                    if (isMatching) null else meaning.trim(), if (isMatching) null else transliteration.trim())
                val result = questionId?.let { repository.updateQuestion(it, body) } ?: repository.createQuestion(body)
                when (result) {
                    is ApiResult.Failure -> { error = result.message; return false }
                    is ApiResult.Success -> {
                        questionId = result.data.id
                        imageUrl = result.data.imageUrl
                        savedArabic = arabic.trim()
                        savedMeaning = meaning.trim()
                        savedTransliteration = transliteration.trim()
                    }
                }
            }
            if (upload != null) {
                when (val result = repository.uploadQuestionImage(questionId!!, upload)) {
                    is ApiResult.Failure -> {
                        error = "Soal sudah tersimpan, tetapi unggah gambar gagal. ${result.message} Coba unggah lagi; soal tidak dibuat ulang."
                        return false
                    }
                    is ApiResult.Success -> { imageUrl = result.data.imageUrl; imageUri = null }
                }
            }
            return true
        } finally { busy = false }
    }

    companion object {
        val Saver = listSaver<QuestionEditorState, Any>(
            save = { listOf(it.type, it.questionId ?: -1, it.arabic, it.meaning, it.transliteration,
                it.imageUrl.orEmpty(), it.imageUri.orEmpty(), it.savedArabic, it.savedMeaning, it.savedTransliteration) },
            restore = { values ->
                QuestionEditorState(values[0] as String).apply {
                    questionId = (values[1] as Int).takeIf { it >= 0 }
                    arabic = values[2] as String
                    meaning = values[3] as String
                    transliteration = values[4] as String
                    imageUrl = (values[5] as String).ifBlank { null }
                    imageUri = (values[6] as String).ifBlank { null }
                    savedArabic = values[7] as String
                    savedMeaning = values[8] as String
                    savedTransliteration = values[9] as String
                }
            }
        )
    }
}
