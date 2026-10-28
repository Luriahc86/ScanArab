package com.example.siarab.data

import com.google.gson.annotations.SerializedName

data class QuestionDto(
    @SerializedName("word_id") val id: Int,
    @SerializedName("harakat_text") val arabic: String,
    val meaning: String,
    val phonetic: String?,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("quiz_type") val quizType: String = "multiple_choice"
)

data class QuestionBody(
    @SerializedName("harakat_text") val arabic: String,
    val meaning: String,
    val phonetic: String?,
    @SerializedName("quiz_type") val quizType: String = "multiple_choice"
)
