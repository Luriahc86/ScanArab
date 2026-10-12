package com.example.siarab.data

import android.content.Context
import android.os.Build
import com.example.siarab.data.local.TokenStore
import com.example.siarab.data.remote.ApiClient
import com.example.siarab.data.remote.ApiErrorBody
import com.example.siarab.data.remote.ApiResponse
import com.example.siarab.data.remote.AuthData
import com.example.siarab.data.remote.ChangePasswordRequest
import com.example.siarab.data.remote.ForgotPasswordRequest
import com.example.siarab.data.remote.HistoryItemOut
import com.example.siarab.data.remote.LoginRequest
import com.example.siarab.data.remote.LogoutRequest
import com.example.siarab.data.remote.Page
import com.example.siarab.data.remote.QuizAnswerIn
import com.example.siarab.data.remote.QuizOut
import com.example.siarab.data.remote.QuizSubmitOut
import com.example.siarab.data.remote.QuizSubmitRequest
import com.example.siarab.data.remote.QuizSummaryOut
import com.example.siarab.data.remote.RecognizeData
import com.example.siarab.data.remote.RegisterRequest
import com.example.siarab.data.remote.SiarabApi
import com.example.siarab.data.remote.StatsOut
import com.example.siarab.data.remote.UpdateProfileRequest
import com.example.siarab.data.remote.UserOut
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

// =============================================================
// HASIL PEMANGGILAN API
// =============================================================

sealed class ApiResult<out T> {

    data class Success<T>(
        val data: T?,
        val meta: Map<String, Any?> = emptyMap()
    ) : ApiResult<T>()

    data class Failure(
        // error_code dari backend, atau NETWORK_ERROR / NETWORK_TIMEOUT / UNKNOWN_ERROR
        val errorCode: String,
        // Pesan dari backend; boleh langsung ditampilkan ke user.
        val message: String,
        val httpCode: Int? = null
    ) : ApiResult<Nothing>()
}

// =============================================================
// REPOSITORY
// =============================================================

class SiarabRepository private constructor(context: Context) {

    companion object {
        @Volatile
        private var instance: SiarabRepository? = null

        fun getInstance(context: Context): SiarabRepository =
            instance ?: synchronized(this) {
                instance ?: SiarabRepository(context).also { instance = it }
            }
    }

    val tokenStore = TokenStore(context.applicationContext)

    private val api: SiarabApi = ApiClient.create(tokenStore)
    private val gson = Gson()

    // Dikirim ketika token tidak berlaku lagi (401 TOKEN_INVALID / AUTH_REQUIRED)
    // supaya navigasi bisa kembali ke layar login.
    private val _sessionExpired = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<String> = _sessionExpired.asSharedFlow()

    private val deviceInfo = "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"

    val isLoggedIn: Boolean
        get() = !tokenStore.accessToken.isNullOrBlank()

    suspend fun loadSession() = tokenStore.load()

    // ---------------------------------------------------------
    // AUTH
    // ---------------------------------------------------------

    suspend fun login(identifier: String, password: String): ApiResult<AuthData> =
        call { api.login(LoginRequest(identifier, password, deviceInfo)) }
            .also { saveAuth(it) }

    suspend fun register(
        fullName: String,
        email: String,
        username: String,
        password: String
    ): ApiResult<AuthData> =
        call {
            api.register(
                RegisterRequest(
                    email = email,
                    username = username,
                    password = password,
                    fullName = fullName.ifBlank { null },
                    deviceInfo = deviceInfo
                )
            )
        }.also { saveAuth(it) }

    suspend fun logout() {
        // Backend: hapus token apa pun hasilnya supaya user tidak tertahan.
        call { api.logout(LogoutRequest()) }
        tokenStore.clear()
    }

    suspend fun me(): ApiResult<UserOut> = call { api.me() }

    suspend fun updateProfile(fullName: String): ApiResult<UserOut> =
        call { api.updateProfile(UpdateProfileRequest(fullName = fullName)) }

    suspend fun changePassword(current: String, new: String): ApiResult<AuthData> =
        call { api.changePassword(ChangePasswordRequest(current, new, deviceInfo)) }
            // Token lama langsung tidak berlaku, wajib diganti token baru.
            .also { saveAuth(it) }

    suspend fun forgotPassword(email: String): ApiResult<Any> =
        call { api.forgotPassword(ForgotPasswordRequest(email)) }

    // ---------------------------------------------------------
    // SCAN
    // ---------------------------------------------------------

    suspend fun recognize(image: ByteArray, mimeType: String, fileName: String): ApiResult<RecognizeData> {
        val part = MultipartBody.Part.createFormData(
            "image",
            fileName,
            image.toRequestBody(mimeType.toMediaType())
        )
        val enableTranslation = "true".toRequestBody("text/plain".toMediaType())
        return call { api.recognize(part, enableTranslation) }
    }

    // ---------------------------------------------------------
    // HISTORY
    // ---------------------------------------------------------

    suspend fun history(page: Int, limit: Int, search: String?): ApiResult<Page<HistoryItemOut>> =
        call { api.history(page, limit, search?.takeIf { it.isNotBlank() }) }

    suspend fun historyDetail(id: Int): ApiResult<HistoryItemOut> =
        call { api.historyDetail(id) }

    // ---------------------------------------------------------
    // QUIZ & STATS
    // ---------------------------------------------------------

    suspend fun quizQuestions(limit: Int, questionType: String): ApiResult<QuizOut> =
        call { api.quizVocab(limit, questionType) }

    suspend fun submitQuiz(answers: List<QuizAnswerIn>): ApiResult<QuizSubmitOut> =
        call { api.quizSubmit(QuizSubmitRequest(answers)) }

    suspend fun quizSummary(): ApiResult<QuizSummaryOut> = call { api.quizSummary() }

    suspend fun stats(): ApiResult<StatsOut> = call { api.stats() }

    // ---------------------------------------------------------
    // HELPER
    // ---------------------------------------------------------

    private suspend fun saveAuth(result: ApiResult<AuthData>) {
        val auth = (result as? ApiResult.Success)?.data ?: return
        tokenStore.save(auth.accessToken, auth.sessionId)
    }

    private suspend fun <T> call(block: suspend () -> Response<ApiResponse<T>>): ApiResult<T> {
        return try {
            val response = block()

            if (response.isSuccessful) {
                val body = response.body()
                ApiResult.Success(body?.data, body?.meta.orEmpty())
            } else {
                val error = parseError(response)

                if (error.errorCode == "TOKEN_INVALID" || error.errorCode == "AUTH_REQUIRED") {
                    tokenStore.clear()
                    _sessionExpired.tryEmit(error.message)
                }

                error
            }
        } catch (e: SocketTimeoutException) {
            ApiResult.Failure("NETWORK_TIMEOUT", "Server terlalu lama merespons. Coba lagi.")
        } catch (e: IOException) {
            ApiResult.Failure("NETWORK_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet.")
        } catch (e: Exception) {
            ApiResult.Failure("UNKNOWN_ERROR", "Terjadi kesalahan. Coba lagi.")
        }
    }

    private fun parseError(response: Response<*>): ApiResult.Failure {
        val body = try {
            response.errorBody()?.string()?.let { gson.fromJson(it, ApiErrorBody::class.java) }
        } catch (e: Exception) {
            null
        }

        // VALIDATION_ERROR: tampilkan pesan per field (errors[].message).
        val fieldMessage = body?.errors?.firstOrNull()?.let { fieldError ->
            val field = fieldError.field?.substringAfterLast('.')?.let(::fieldLabel)
            listOfNotNull(field, fieldError.message).joinToString(": ")
        }

        return ApiResult.Failure(
            errorCode = body?.errorCode ?: "HTTP_${response.code()}",
            message = fieldMessage ?: body?.message ?: "Terjadi kesalahan (${response.code()}).",
            httpCode = response.code()
        )
    }

    private fun fieldLabel(field: String): String = when (field) {
        "email" -> "Email"
        "username" -> "Username"
        "password", "new_password" -> "Kata sandi"
        "current_password" -> "Password lama"
        "full_name" -> "Nama lengkap"
        "identifier" -> "Email"
        else -> field
    }
}
