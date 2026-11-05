package com.example.siarab.data

import com.google.gson.annotations.SerializedName

// =============================================================
// MODEL JSON API BACKEND
// =============================================================
// Bentuknya mengikuti kontrak di backend/app/schemas. Semua respons
// dibungkus ApiEnvelope: {"status", "code", "message", "data", "meta"}.
// Field yang bisa null/hilang di backend dibuat nullable di sini.

data class ApiEnvelope<T>(
    val status: String? = null,
    val code: Int? = null,
    val message: String? = null,
    val data: T? = null,
    val meta: Map<String, Any?>? = null
)

data class ApiErrorBody(
    val status: String? = null,
    val code: Int? = null,
    @SerializedName("error_code") val errorCode: String? = null,
    val message: String? = null,
    val errors: List<FieldErrorDto>? = null
)

data class FieldErrorDto(
    val field: String? = null,
    val message: String? = null
)

// ---------------- AUTH ----------------

data class RegisterBody(
    val email: String,
    val username: String,
    val password: String,
    @SerializedName("full_name") val fullName: String?,
    @SerializedName("device_info") val deviceInfo: String?
)

data class LoginBody(
    val identifier: String,
    val password: String,
    @SerializedName("device_info") val deviceInfo: String?
)

data class LogoutBody(
    @SerializedName("all_devices") val allDevices: Boolean = false
)

data class UpdateProfileBody(
    @SerializedName("full_name") val fullName: String?,
    val username: String? = null
)

data class ChangePasswordBody(
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("device_info") val deviceInfo: String?
)

data class ForgotPasswordBody(
    val email: String
)

data class ResetPasswordBody(
    val token: String,
    @SerializedName("new_password") val newPassword: String
)

data class UserDto(
    val id: Int,
    val email: String,
    val username: String,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("is_active") val isActive: Boolean = true,
    val role: String? = null,
    @SerializedName("is_admin") val isAdmin: Boolean? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String? = null,
    @SerializedName("expires_in") val expiresIn: Long? = null,
    @SerializedName("session_id") val sessionId: String,
    val user: UserDto
)

// ---------------- RECOGNIZE ----------------

data class RecognizeData(
    @SerializedName("word_raw") val wordRaw: String,
    val harakat: String,
    val translation: String,
    @SerializedName("part_of_speech") val partOfSpeech: String? = null,
    @SerializedName("phonetic_transliteration") val phonetic: String? = null,
    @SerializedName("confidence_score") val confidence: Double = 0.0,
    @SerializedName("source_cached") val sourceCached: Boolean = false,
    @SerializedName("scan_id") val scanId: Int? = null,
    val ocrMode: String? = null,
    @SerializedName("harakat_status") val harakatStatus: String? = null,
    @SerializedName("translation_status") val translationStatus: String? = null,
    @SerializedName("translation_error_code") val translationErrorCode: String? = null
)

// ---------------- BANK SOAL & MATCHING ----------------

object QuestionTypes {
    const val MULTIPLE_CHOICE = "multiple_choice"
    const val MATCHING = "matching_image"
}

data class BankQuestionDto(
    val id: Int,
    val type: String,
    val arabic: String,
    val meaning: String? = null,
    val transliteration: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null
)

data class QuestionBody(
    val type: String? = null,
    val arabic: String,
    val meaning: String? = null,
    val transliteration: String? = null
)

data class QuestionBankSummaryDto(
    @SerializedName("total_questions") val totalQuestions: Int,
    @SerializedName("multiple_choice") val multipleChoice: Int,
    @SerializedName("matching_image") val matchingImage: Int,
    @SerializedName("minimum_questions") val minimumQuestions: Int,
    @SerializedName("maximum_questions") val maximumQuestions: Int
)

data class QuestionPageDto(
    val items: List<BankQuestionDto>,
    val pagination: PaginationDto,
    val summary: QuestionBankSummaryDto
)

data class MatchingPairDto(@SerializedName("question_id") val questionId: Int, val arabic: String)
data class MatchingImageDto(@SerializedName("image_id") val imageId: Int, @SerializedName("image_url") val imageUrl: String)
data class MatchingQuizDto(val pairs: List<MatchingPairDto>, val images: List<MatchingImageDto>)
data class MatchingAnswerBody(@SerializedName("question_id") val questionId: Int, @SerializedName("selected_image_id") val selectedImageId: Int)
data class MatchingSubmitBody(val answers: List<MatchingAnswerBody>)

data class QuestionImageUpload(val bytes: ByteArray, val fileName: String, val mimeType: String)

// ---------------- VOCAB & HISTORY ----------------

data class VocabDto(
    @SerializedName("word_id") val wordId: Int,
    @SerializedName("word_raw") val wordRaw: String,
    val harakat: String,
    val translation: String,
    @SerializedName("phonetic_transliteration") val phonetic: String? = null,
    @SerializedName("part_of_speech") val partOfSpeech: String? = null
)

data class HistoryItemDto(
    val id: Int,
    // UTC tanpa zona waktu, contoh "2026-10-14T01:22:34.123456"
    @SerializedName("scanned_at") val scannedAt: String,
    @SerializedName("confidence_score") val confidence: Double = 0.0,
    val vocab: VocabDto? = null
)

data class PaginationDto(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_items") val totalItems: Int,
    val limit: Int
)

data class PageDto<T>(
    val items: List<T>,
    val pagination: PaginationDto
)

// ---------------- QUIZ ----------------

data class QuizQuestionDto(
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("word_id") val wordId: Int,
    @SerializedName("question_type") val questionType: String,
    val prompt: String,
    @SerializedName("phonetic_transliteration") val phonetic: String? = null,
    val options: List<String>,
    @SerializedName("correct_answer") val correctAnswer: String
)

data class QuizDto(
    val questions: List<QuizQuestionDto>
)

data class QuizAnswerBody(
    @SerializedName("word_id") val wordId: Int,
    @SerializedName("question_type") val questionType: String,
    @SerializedName("selected_answer") val selectedAnswer: String
)

data class QuizSubmitBody(
    val answers: List<QuizAnswerBody>
)

data class QuizSubmitDto(
    val total: Int,
    val correct: Int,
    val score: Int
)

data class QuizStatsDto(
    val answered: Int,
    val correct: Int,
    val accuracy: Int
)

data class QuizSummaryDto(
    val overall: QuizStatsDto,
    val recent: QuizStatsDto,
    val today: QuizStatsDto
)

// ---------------- STATS ----------------

data class DayActivityDto(
    val date: String,
    val label: String,
    val scans: Int
)

data class WeekActivityDto(
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("total_scans") val totalScans: Int,
    @SerializedName("unique_words") val uniqueWords: Int,
    val days: List<DayActivityDto>
)

data class StatsDto(
    @SerializedName("total_scans") val totalScans: Int,
    @SerializedName("unique_words") val uniqueWords: Int,
    val week: WeekActivityDto,
    val quiz: QuizStatsDto
)
