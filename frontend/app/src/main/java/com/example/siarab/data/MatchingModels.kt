package com.example.siarab.data

import com.google.gson.annotations.SerializedName

data class MatchingPairDto(
    @SerializedName("question_id") val questionId: Int,
    val arabic: String,
    val transliteration: String? = null
)
data class MatchingImageDto(
    @SerializedName("image_id") val imageId: Int,
    @SerializedName("image_url") val imageUrl: String
)
data class MatchingQuizDto(val pairs: List<MatchingPairDto>, val images: List<MatchingImageDto>)
data class MatchingAnswerBody(
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("selected_image_id") val selectedImageId: Int
)
data class MatchingSubmitBody(val answers: List<MatchingAnswerBody>)
data class MatchingAnswerResultDto(
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("selected_image_id") val selectedImageId: Int,
    @SerializedName("correct_image_id") val correctImageId: Int,
    @SerializedName("is_correct") val isCorrect: Boolean
)
data class MatchingResultDto(val total: Int, val correct: Int, val score: Int, val results: List<MatchingAnswerResultDto>)
