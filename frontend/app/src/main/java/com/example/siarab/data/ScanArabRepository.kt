package com.example.siarab.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.random.Random

// =============================================================
// REPOSITORY
// =============================================================
// Satu-satunya pintu layar ke backend. Menyimpan token setelah
// login, dan menghapusnya otomatis kalau server bilang token
// sudah tidak berlaku (lalu memberi tahu navigasi lewat sessionExpired).

class ScanArabRepository(
    private val api: ScanArabApi,
    private val storage: SessionStorage,
    private val deviceInfo: String? = null
) {

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    // Dipancarkan saat token ditolak server; navigasi mengarahkan ke Login.
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    val isLoggedIn: Boolean
        get() = storage.accessToken != null

    val currentUser: StoredUser?
        get() = storage.user

    // ---------------------------------------------------------
    // AUTH
    // ---------------------------------------------------------

    suspend fun login(identifier: String, password: String): ApiResult<StoredUser> =
        apiCall { api.login(LoginBody(identifier.trim(), password, deviceInfo)) }
            .requireData()
            .saveAuth()

    suspend fun register(fullName: String, email: String, password: String): ApiResult<StoredUser> {
        // Layar daftar tidak meminta username, jadi dibuat dari email.
        // Kalau ternyata sudah dipakai, coba lagi dengan akhiran acak lain.
        var lastResult: ApiResult<StoredUser>? = null
        repeat(3) {
            val body = RegisterBody(
                email = email.trim(),
                username = usernameFromEmail(email),
                password = password,
                fullName = fullName.trim().ifBlank { null },
                deviceInfo = deviceInfo
            )
            val result = apiCall { api.register(body) }.requireData().saveAuth()
            if (result !is ApiResult.Failure || result.errorCode != ErrorCodes.USERNAME_TAKEN) {
                return result
            }
            lastResult = result
        }
        return lastResult!!
    }

    suspend fun forgotPassword(email: String): ApiResult<Unit> =
        apiCall { api.forgotPassword(ForgotPasswordBody(email.trim())) }.ignoreData()

    suspend fun resetPassword(token: String, password: String): ApiResult<Unit> =
        apiCall { api.resetPassword(ResetPasswordBody(token.trim(), password)) }.ignoreData()

    suspend fun adminUsers(page: Int = 1, search: String? = null): ApiResult<PageDto<UserDto>> =
        authed { apiCall { api.adminUsers(page, 20, search?.trim()?.ifBlank { null }) }.requireData() }

    suspend fun deactivateUser(id: Int): ApiResult<UserDto> =
        authed { apiCall { api.deactivateUser(id) }.requireData() }

    suspend fun createAdminUser(body: AdminUserCreateBody): ApiResult<UserDto> =
        authed { apiCall { api.createAdminUser(body) }.requireData() }

    suspend fun updateAdminUser(id: Int, body: AdminUserUpdateBody): ApiResult<UserDto> =
        authed { apiCall { api.updateAdminUser(id, body) }.requireData() }

    suspend fun adminQuestions(type: String, page: Int = 1, search: String? = null): ApiResult<AdminQuestionPageDto> =
        authed { apiCall { api.adminQuestions(type, page, 20, search?.trim()?.ifBlank { null }) }.requireData() }

    suspend fun deleteAdminQuestion(id: Int): ApiResult<Unit> =
        authed { apiCall { api.deleteQuestion(id) }.ignoreData() }

    suspend fun saveAdminQuestion(
        id: Int?, type: String, arabic: String, meaning: String,
        transliteration: String, imageBytes: ByteArray? = null
    ): ApiResult<QuestionSaveResult> {
        if (imageBytes != null && imageBytes.size > 5 * 1024 * 1024) {
            return ApiResult.Failure("IMAGE_TOO_LARGE", "Ukuran gambar maksimal 5 MB.")
        }
        val saved = authed {
            apiCall {
                if (id == null) api.createQuestion(QuestionCreateBody(
                    type, arabic.trim(), meaning.trim().ifBlank { null }, transliteration.trim().ifBlank { null }
                )) else api.updateQuestion(id, QuestionUpdateBody(
                    arabic.trim(), meaning.trim().ifBlank { null }, transliteration.trim()
                ))
            }.requireData()
        }
        if (saved is ApiResult.Failure) return saved
        val question = (saved as ApiResult.Success).data
        if (imageBytes == null) return ApiResult.Success(QuestionSaveResult(question))
        val part = MultipartBody.Part.createFormData(
            "image", "question.png", imageBytes.toRequestBody("image/png".toMediaTypeOrNull())
        )
        return when (val uploaded = authed { apiCall { api.uploadQuestionImage(question.id, part) }.requireData() }) {
            is ApiResult.Success -> ApiResult.Success(QuestionSaveResult(uploaded.data))
            is ApiResult.Failure -> ApiResult.Success(QuestionSaveResult(question, uploaded))
        }
    }

    suspend fun refreshProfile(): ApiResult<StoredUser> =
        authed { apiCall { api.me() }.requireData() }.mapUser()

    suspend fun updateProfile(fullName: String): ApiResult<StoredUser> =
        authed { apiCall { api.updateProfile(UpdateProfileBody(fullName.trim())) }.requireData() }
            .mapUser()

    suspend fun changePassword(current: String, new: String): ApiResult<StoredUser> =
        authed {
            apiCall { api.changePassword(ChangePasswordBody(current, new, deviceInfo)) }.requireData()
        }.saveAuth()

    // Sesi lokal selalu dihapus walau server gagal dihubungi,
    // supaya user tidak tertahan di aplikasi.
    suspend fun logout(): ApiResult<Unit> {
        try {
            return if (isLoggedIn) apiCall { api.logout(LogoutBody()) }.ignoreData() else ApiResult.Success(Unit)
        } finally {
            storage.clear()
        }
    }

    // ---------------------------------------------------------
    // SCAN
    // ---------------------------------------------------------

    suspend fun recognize(
        imageBytes: ByteArray,
        fileName: String = "scan.jpg",
        mimeType: String = "image/jpeg",
        guestMode: Boolean = false
    ): ApiResult<RecognizeData> {
        if (imageBytes.size > 5 * 1024 * 1024) {
            return ApiResult.Failure("IMAGE_TOO_LARGE", "Ukuran gambar maksimal 5 MB.")
        }
        val part = MultipartBody.Part.createFormData(
            "image",
            fileName,
            imageBytes.toRequestBody(mimeType.toMediaTypeOrNull())
        )
        val mode = guestMode.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val request: suspend () -> ApiResult<RecognizeData> = { apiCall { api.recognize(part, mode, if (guestMode) "true" else null) }.requireData() }
        return when (val result = if (guestMode) request() else authed { request() }) {
            is ApiResult.Failure -> result
            is ApiResult.Success -> ApiResult.Success(result.data.copy(ocrMode = result.meta?.get("ocr_mode") as? String))
        }
    }

    // ---------------------------------------------------------
    // HISTORY
    // ---------------------------------------------------------

    suspend fun history(page: Int = 1, limit: Int = 50, search: String? = null): ApiResult<PageDto<HistoryItemDto>> =
        authed { apiCall { api.history(page, limit, search?.trim()?.ifBlank { null }) }.requireData() }

    suspend fun historyDetail(id: Int): ApiResult<HistoryItemDto> =
        authed { apiCall { api.historyDetail(id) }.requireData() }

    suspend fun deleteHistory(id: Int): ApiResult<Unit> =
        authed { apiCall { api.deleteHistory(id) }.ignoreData() }

    // ---------------------------------------------------------
    // QUIZ & STATS
    // ---------------------------------------------------------

    suspend fun quizQuestions(limit: Int = 10): ApiResult<List<QuizQuestionDto>> =
        authed {
            // Layar pilihan ganda menampilkan tulisan Arab sebagai soal,
            // jadi hanya jenis soal Arab -> Indonesia yang diminta.
            apiCall { api.quizVocab(limit, "arabic_to_indonesian", "all") }.requireData()
        }.map { it.questions }

    suspend fun guestQuizQuestions(limit: Int = 10): ApiResult<List<QuizQuestionDto>> =
        apiCall { api.guestQuizVocab(limit) }.requireData().map { it.questions }

    suspend fun guestMatchingQuiz(limit: Int = 4): ApiResult<MatchingQuizDto> =
        apiCall { api.guestMatchingQuiz(limit) }.requireData()

    suspend fun submitQuiz(answers: List<QuizAnswerBody>, requestKey: String): ApiResult<QuizSubmitDto> =
        authed { apiCall { api.submitQuiz(QuizSubmitBody(answers), requestKey) }.requireData() }

    suspend fun matchingQuiz(limit: Int = 4): ApiResult<MatchingQuizDto> =
        authed { apiCall { api.matchingQuiz(limit) }.requireData() }

    suspend fun submitMatching(answers: List<MatchingAnswerBody>, requestKey: String): ApiResult<MatchingResultDto> =
        authed { apiCall { api.submitMatching(MatchingSubmitBody(answers), requestKey) }.requireData() }

    suspend fun stats(weekOffset: Int = 0): ApiResult<StatsDto> =
        authed { apiCall { api.stats(weekOffset) }.requireData() }

    suspend fun quizSummary(): ApiResult<QuizSummaryDto> =
        authed { apiCall { api.quizSummary() }.requireData() }

    // ---------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------

    private suspend fun <T> authed(block: suspend () -> ApiResult<T>): ApiResult<T> {
        val result = block()
        if (result is ApiResult.Failure &&
            (result.errorCode == ErrorCodes.TOKEN_INVALID || result.errorCode == ErrorCodes.AUTH_REQUIRED ||
                result.errorCode == "ACCOUNT_INACTIVE" || result.httpStatus == 401)
        ) {
            storage.clear()
            _sessionExpired.tryEmit(Unit)
        }
        return result
    }

    private fun ApiResult<AuthData>.saveAuth(): ApiResult<StoredUser> = when (this) {
        is ApiResult.Failure -> this
        is ApiResult.Success -> {
            val user = data.user.toStored()
            if (user.role !in listOf("admin", "user")) {
                ApiResult.Failure("ROLE_UNSUPPORTED", "Peran akun tidak dikenali. Hubungi pengelola aplikasi.")
            } else {
                storage.save(data.accessToken, data.sessionId, user)
                ApiResult.Success(user)
            }
        }
    }

    private fun ApiResult<UserDto>.mapUser(): ApiResult<StoredUser> = when (this) {
        is ApiResult.Failure -> this
        is ApiResult.Success -> {
            val user = data.toStored()
            if (user.role !in listOf("admin", "user")) {
                ApiResult.Failure("ROLE_UNSUPPORTED", "Peran akun tidak dikenali. Hubungi pengelola aplikasi.")
            } else {
                storage.updateUser(user)
                ApiResult.Success(user)
            }
        }
    }

    private fun UserDto.toStored() = StoredUser(id, email, username, fullName,
        role ?: if (isAdmin == true) "admin" else if (isAdmin == false) "user" else null)

    companion object {
        internal fun usernameFromEmail(email: String): String {
            val base = email.substringBefore("@")
                .filter { it.isLetterOrDigit() || it == '_' || it == '.' }
                .take(40)
                .ifBlank { "user" }
            return "${base}_${Random.nextInt(1000, 9999)}"
        }
    }
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Failure -> this
    is ApiResult.Success -> ApiResult.Success(transform(data))
}
