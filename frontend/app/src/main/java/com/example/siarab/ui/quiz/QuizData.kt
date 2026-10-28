package com.example.siarab.ui.quiz

data class PilihanGandaQuestion(
    val id: Int,
    val arabic: String,
    val transliteration: String,
    val correctAnswer: String,
    val options: List<String>,
    // Diisi kalau soal berasal dari GET /quiz/vocab; dipakai saat submit.
    val wordId: Int? = null,
    val questionType: String = "arabic_to_indonesian",
    val imageUrl: String? = null
)

data class MatchingItem(
    val id: Int,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val imageUrl: String
)
