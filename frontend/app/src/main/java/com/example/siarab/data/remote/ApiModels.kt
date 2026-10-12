package com.example.siarab.data.remote

import com.google.gson.annotations.SerializedName

// =============================================================
// MODEL JSON BACKEND
// =============================================================
// Mengikuti skema di backend/app/schemas (branch main, commit 3a7d39f).
// Field yang bisa null / tidak dikirim backend dibuat nullable karena
// Gson tidak memakai nilai default Kotlin.

// -------------------------------------------------------------
// BUNGKUS RESPONS
// -------------------------------------------------------------

data class ApiResponse<T>(
    val status: String?,
    val code: Int?,
    val message: String?,
    val data: T?,
    val meta: Map<String, Any?>?
)

data class ApiErrorBody(
    val status: String?,
    val code: Int?,
    @SerializedName("error_code") val errorCode: String?,
    val message: String?,
    val errors: List<FieldError>?
)

data class FieldError(
    val field: String?,
    val message: String?
)

data class Pagination(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_items") val totalItems: Int,
    val limit: Int
)

data class Page<T>(
    val items: List<T>?,
    val pagination: Pagination?
)

// -------------------------------------------------------------
// AUTH
// -------------------------------------------------------------

data class LoginRequest(
    val identifier: String,
    val password: String,
    @SerializedName("device_info") val deviceInfo: String?
)

data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String,
    @SerializedName("full_name") val fullName: String?,
    @SerializedName("device_info") val deviceInfo: String?
)

data class LogoutRequest(
    @SerializedName("all_devices") val allDevices: Boolean = false
)

data class ChangePasswordRequest(
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("device_info") val deviceInfo: String?
)

data class ForgotPasswordRequest(
    val email: String
)

data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String?,
    val username: String? = null
)

data class UserOut(
    val id: Int,
    val email: String,
    val username: String,
    @SerializedName("full_name") val fullName: String?,
    @SerializedName("is_active") val isActive: Boolean?,
    @SerializedName("created_at") val createdAt: String?
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String?,
    @SerializedName("expires_in") val expiresIn: Int?,
    @SerializedName("session_id") val sessionId: String,
    val user: UserOut
)

// -------------------------------------------------------------
// RECOGNIZE
// -------------------------------------------------------------

data class RecognizeData(
    @SerializedName("word_raw") val wordRaw: String?,
    val harakat: String?,
    val translation: String?,
    @SerializedName("part_of_speech") val partOfSpeech: String?,
    @SerializedName("phonetic_transliteration") val phoneticTransliteration: String?,
    @SerializedName("confidence_score") val confidenceScore: Float?,
    @SerializedName("source_cached") val sourceCached: Boolean?,
    @SerializedName("scan_id") val scanId: Int?
)

// -------------------------------------------------------------
// HISTORY & VOCABULARY
// -------------------------------------------------------------

data class VocabOut(
    @SerializedName("word_id") val wordId: Int,
    @SerializedName("word_raw") val wordRaw: String?,
    val harakat: String?,
    val translation: String?,
    @SerializedName("phonetic_transliteration") val phoneticTransliteration: String?,
    @SerializedName("part_of_speech") val partOfSpeech: String?
)

data class HistoryItemOut(
    val id: Int,
    @SerializedName("scanned_at") val scannedAt: String?,
    @SerializedName("confidence_score") val confidenceScore: Float?,
    val vocab: VocabOut?
)

// -------------------------------------------------------------
// QUIZ
// -------------------------------------------------------------

data class QuizQuestionOut(
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("word_id") val wordId: Int,
    @SerializedName("question_type") val questionType: String,
    val prompt: String,
    @SerializedName("phonetic_transliteration") val phoneticTransliteration: String?,
    val options: List<String>,
    @SerializedName("correct_answer") val correctAnswer: String
)

data class QuizOut(
    val questions: List<QuizQuestionOut>?
)

data class QuizAnswerIn(
    @SerializedName("word_id") val wordId: Int,
    @SerializedName("question_type") val questionType: String,
    @SerializedName("selected_answer") val selectedAnswer: String
)

data class QuizSubmitRequest(
    val answers: List<QuizAnswerIn>
)

data class QuizSubmitOut(
    val total: Int,
    val correct: Int,
    val score: Int
)

data class QuizStats(
    val answered: Int,
    val correct: Int,
    val accuracy: Int
)

data class QuizSummaryOut(
    val overall: QuizStats?,
    val recent: QuizStats?,
    val today: QuizStats?
)

// -------------------------------------------------------------
// STATS
// -------------------------------------------------------------

data class DayActivity(
    val date: String,
    val label: String,
    val scans: Int
)

data class WeekActivity(
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("total_scans") val totalScans: Int,
    @SerializedName("unique_words") val uniqueWords: Int,
    val days: List<DayActivity>?
)

data class StatsOut(
    @SerializedName("total_scans") val totalScans: Int,
    @SerializedName("unique_words") val uniqueWords: Int,
    val week: WeekActivity?,
    val quiz: QuizStats?
)
