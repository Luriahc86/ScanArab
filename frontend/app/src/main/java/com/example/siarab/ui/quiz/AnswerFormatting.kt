package com.example.siarab.ui.quiz

import java.util.Locale

/** Format display only; the original answer is retained for scoring and submission. */
internal fun displayQuizAnswer(answer: String): String {
    var index = 0
    while (index < answer.length) {
        val codePoint = answer.codePointAt(index)
        val length = Character.charCount(codePoint)
        if (Character.isLetter(codePoint)) {
            val letter = String(Character.toChars(codePoint)).uppercase(Locale.ROOT)
            return answer.substring(0, index) + letter + answer.substring(index + length)
        }
        index += length
    }
    return answer
}
