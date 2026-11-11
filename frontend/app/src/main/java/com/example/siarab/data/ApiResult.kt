package com.example.siarab.data

import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.io.InterruptedIOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException

// =============================================================
// HASIL PANGGILAN API
// =============================================================
// Setiap panggilan API selalu berakhir di salah satu dari dua bentuk ini,
// supaya layar tidak pernah tertahan di loading saat server mati/error.

sealed interface ApiResult<out T> {

    data class Success<T>(val data: T, val meta: Map<String, Any?>? = null) : ApiResult<T>

    data class Failure(
        // error_code dari backend (misal TOKEN_INVALID), atau
        // NETWORK_ERROR / TIMEOUT / UNKNOWN untuk masalah di sisi HP.
        val errorCode: String,
        // Pesan yang boleh langsung ditampilkan ke user.
        val message: String,
        val httpStatus: Int? = null
    ) : ApiResult<Nothing>
}

object ErrorCodes {
    const val NETWORK_ERROR = "NETWORK_ERROR"
    const val TIMEOUT = "TIMEOUT"
    const val UNKNOWN = "UNKNOWN"
    const val VALIDATION_ERROR = "VALIDATION_ERROR"
    const val TOKEN_INVALID = "TOKEN_INVALID"
    const val AUTH_REQUIRED = "AUTH_REQUIRED"
    const val USERNAME_TAKEN = "USERNAME_TAKEN"
}

private val FieldLabels = mapOf(
    "email" to "Email",
    "identifier" to "Email",
    "password" to "Kata sandi",
    "new_password" to "Password baru",
    "current_password" to "Password lama",
    "username" to "Username",
    "full_name" to "Nama",
    "image" to "Foto"
)

private val gson = Gson()

internal suspend fun <T> apiCall(call: suspend () -> Response<ApiEnvelope<T>>): ApiResult<T?> {
    val response = try {
        call()
    } catch (e: CancellationException) {
        throw e
    } catch (e: SocketTimeoutException) {
        return ApiResult.Failure(
            ErrorCodes.TIMEOUT,
            "Server terlalu lama merespons. Coba lagi."
        )
    } catch (e: IOException) {
        if (e is InterruptedIOException && e.message?.contains("timeout", ignoreCase = true) == true) {
            return ApiResult.Failure(ErrorCodes.TIMEOUT, "Server terlalu lama merespons. Coba lagi.")
        }
        return ApiResult.Failure(
            ErrorCodes.NETWORK_ERROR,
            "Tidak bisa terhubung ke server. Periksa koneksi HP dan laptop, lalu coba lagi."
        )
    } catch (e: Exception) {
        return ApiResult.Failure(
            ErrorCodes.UNKNOWN,
            "Terjadi kesalahan tak terduga. Coba lagi."
        )
    }

    if (response.isSuccessful) {
        val body = response.body()
        if (body == null || (body.status != "success" && !(response.code() == 207 && body.status == "partial_success"))) {
            return ApiResult.Failure(ErrorCodes.UNKNOWN, body?.message ?: "Respons server tidak lengkap. Coba lagi.")
        }
        return ApiResult.Success(body.data, body.meta)
    }

    return parseError(response.code(), response.errorBody()?.string())
}

internal fun parseError(httpStatus: Int, rawBody: String?): ApiResult.Failure {
    val body = runCatching { gson.fromJson(rawBody, ApiErrorBody::class.java) }.getOrNull()

    val code = body?.errorCode ?: "HTTP_$httpStatus"

    // Untuk VALIDATION_ERROR, pesan per field lebih berguna daripada pesan umum.
    val fieldError = body?.errors?.firstOrNull()
    val message = if (code == ErrorCodes.VALIDATION_ERROR && fieldError?.message != null) {
        val label = FieldLabels[fieldError.field] ?: fieldError.field
        if (label.isNullOrBlank()) fieldError.message else "$label: ${fieldError.message}"
    } else {
        body?.message ?: "Server sedang bermasalah (kode $httpStatus). Coba lagi nanti."
    }

    return ApiResult.Failure(code, message, httpStatus)
}

// Untuk endpoint yang data-nya wajib ada (misal login), data null dianggap error.
internal fun <T> ApiResult<T?>.requireData(): ApiResult<T> = when (this) {
    is ApiResult.Failure -> this
    is ApiResult.Success -> data?.let { ApiResult.Success(it, meta) }
        ?: ApiResult.Failure(ErrorCodes.UNKNOWN, "Respons server tidak lengkap. Coba lagi.")
}

internal fun <T> ApiResult<T?>.ignoreData(): ApiResult<Unit> = when (this) {
    is ApiResult.Failure -> this
    is ApiResult.Success -> ApiResult.Success(Unit)
}
