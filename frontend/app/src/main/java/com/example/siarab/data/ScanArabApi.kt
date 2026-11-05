package com.example.siarab.data

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// =============================================================
// ENDPOINT BACKEND /api/v1
// =============================================================
// Header Authorization dipasang otomatis oleh interceptor di ApiClient,
// jadi tidak perlu ditulis di setiap fungsi.

interface ScanArabApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterBody): Response<ApiEnvelope<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginBody): Response<ApiEnvelope<AuthData>>

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutBody): Response<ApiEnvelope<Any>>

    @GET("auth/me")
    suspend fun me(): Response<ApiEnvelope<UserDto>>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body body: UpdateProfileBody): Response<ApiEnvelope<UserDto>>

    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordBody): Response<ApiEnvelope<AuthData>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordBody): Response<ApiEnvelope<Any>>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordBody): Response<ApiEnvelope<Any>>

    @GET("admin/users")
    suspend fun adminUsers(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String? = null
    ): Response<ApiEnvelope<PageDto<UserDto>>>

    // Kontrak DELETE saat ini menonaktifkan akun, bukan menghapus permanen.
    @DELETE("admin/users/{user_id}")
    suspend fun deactivateUser(@Path("user_id") id: Int): Response<ApiEnvelope<UserDto>>

    @GET("admin/questions")
    suspend fun questions(@Query("type") type: String, @Query("page") page: Int, @Query("limit") limit: Int,
        @Query("search") search: String?): Response<ApiEnvelope<QuestionPageDto>>

    @GET("admin/questions/{question_id}")
    suspend fun question(@Path("question_id") id: Int): Response<ApiEnvelope<BankQuestionDto>>

    @POST("admin/questions")
    suspend fun createQuestion(@Body body: QuestionBody): Response<ApiEnvelope<BankQuestionDto>>

    @PATCH("admin/questions/{question_id}")
    suspend fun updateQuestion(@Path("question_id") id: Int, @Body body: QuestionBody): Response<ApiEnvelope<BankQuestionDto>>

    @DELETE("admin/questions/{question_id}")
    suspend fun deleteQuestion(@Path("question_id") id: Int): Response<ApiEnvelope<BankQuestionDto>>

    @Multipart
    @PUT("admin/questions/{question_id}/image")
    suspend fun uploadQuestionImage(@Path("question_id") id: Int, @Part image: MultipartBody.Part): Response<ApiEnvelope<BankQuestionDto>>

    @GET("quiz/matching")
    suspend fun matchingQuiz(@Query("limit") limit: Int): Response<ApiEnvelope<MatchingQuizDto>>

    @POST("quiz/matching/submit")
    suspend fun submitMatching(@Body body: MatchingSubmitBody): Response<ApiEnvelope<QuizSubmitDto>>

    @Multipart
    @POST("recognize")
    suspend fun recognize(@Part image: MultipartBody.Part): Response<ApiEnvelope<RecognizeData>>

    @GET("history")
    suspend fun history(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String?
    ): Response<ApiEnvelope<PageDto<HistoryItemDto>>>

    @GET("history/{id}")
    suspend fun historyDetail(@Path("id") id: Int): Response<ApiEnvelope<HistoryItemDto>>

    @DELETE("history/{id}")
    suspend fun deleteHistory(@Path("id") id: Int): Response<ApiEnvelope<Any>>

    @GET("quiz/vocab")
    suspend fun quizVocab(
        @Query("limit") limit: Int,
        @Query("question_type") questionType: String,
        @Query("source") source: String
    ): Response<ApiEnvelope<QuizDto>>

    @POST("quiz/submit")
    suspend fun submitQuiz(@Body body: QuizSubmitBody): Response<ApiEnvelope<QuizSubmitDto>>

    @GET("quiz/summary")
    suspend fun quizSummary(): Response<ApiEnvelope<QuizSummaryDto>>

    @GET("stats/me")
    suspend fun stats(@Query("week_offset") weekOffset: Int = 0): Response<ApiEnvelope<StatsDto>>
}
