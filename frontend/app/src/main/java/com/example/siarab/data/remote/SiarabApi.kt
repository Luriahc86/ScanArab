package com.example.siarab.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// =============================================================
// ENDPOINT BACKEND (/api/v1)
// =============================================================
// Header Authorization ditambahkan otomatis oleh ApiClient.

interface SiarabApi {

    // ---------------------------------------------------------
    // AUTH
    // ---------------------------------------------------------

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest): Response<ApiResponse<Any>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<UserOut>>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<ApiResponse<UserOut>>

    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): Response<ApiResponse<AuthData>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<ApiResponse<Any>>

    // ---------------------------------------------------------
    // SCAN
    // ---------------------------------------------------------

    @Multipart
    @POST("recognize")
    suspend fun recognize(
        @Part image: MultipartBody.Part,
        @Part("enable_translation") enableTranslation: RequestBody
    ): Response<ApiResponse<RecognizeData>>

    // ---------------------------------------------------------
    // HISTORY
    // ---------------------------------------------------------

    @GET("history")
    suspend fun history(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String?
    ): Response<ApiResponse<Page<HistoryItemOut>>>

    @GET("history/{id}")
    suspend fun historyDetail(@Path("id") id: Int): Response<ApiResponse<HistoryItemOut>>

    // ---------------------------------------------------------
    // QUIZ
    // ---------------------------------------------------------

    @GET("quiz/vocab")
    suspend fun quizVocab(
        @Query("limit") limit: Int,
        @Query("question_type") questionType: String
    ): Response<ApiResponse<QuizOut>>

    @POST("quiz/submit")
    suspend fun quizSubmit(@Body body: QuizSubmitRequest): Response<ApiResponse<QuizSubmitOut>>

    @GET("quiz/summary")
    suspend fun quizSummary(): Response<ApiResponse<QuizSummaryOut>>

    // ---------------------------------------------------------
    // STATS
    // ---------------------------------------------------------

    @GET("stats/me")
    suspend fun stats(): Response<ApiResponse<StatsOut>>
}
