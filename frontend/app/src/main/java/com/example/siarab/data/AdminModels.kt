package com.example.siarab.data

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class AdminQuestionDto(
    val id: Int,
    val type: String,
    val arabic: String,
    val meaning: String? = null,
    val transliteration: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null
) : Serializable

data class QuestionBankSummaryDto(
    @SerializedName("total_questions") val totalQuestions: Int,
    @SerializedName("multiple_choice") val multipleChoice: Int,
    @SerializedName("matching_image") val matchingImage: Int,
    @SerializedName("minimum_questions") val minimumQuestions: Int,
    @SerializedName("maximum_questions") val maximumQuestions: Int
)

data class AdminQuestionPageDto(
    val items: List<AdminQuestionDto>,
    val pagination: PaginationDto,
    val summary: QuestionBankSummaryDto
)

data class QuestionCreateBody(
    val type: String,
    val arabic: String,
    val meaning: String?,
    val transliteration: String?
)

data class QuestionUpdateBody(
    val arabic: String,
    val meaning: String?,
    val transliteration: String
)

// Keep the saved ID when image upload fails so retry updates the same question.
data class QuestionSaveResult(
    val question: AdminQuestionDto,
    val imageError: ApiResult.Failure? = null
)

data class AdminUserCreateBody(
    val email: String,
    val username: String,
    val password: String,
    @SerializedName("full_name") val fullName: String?
)

data class AdminUserUpdateBody(
    val email: String,
    val username: String,
    @SerializedName("full_name") val fullName: String,
    val password: String? = null,
    @SerializedName("is_active") val isActive: Boolean? = null
)
