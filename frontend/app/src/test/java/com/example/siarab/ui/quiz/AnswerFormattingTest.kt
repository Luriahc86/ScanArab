package com.example.siarab.ui.quiz

import org.junit.Assert.assertEquals
import org.junit.Test

class AnswerFormattingTest {
    @Test fun capitalizesOnlyTheFirstLetterForDisplay() {
        assertEquals("Buku merah", displayQuizAnswer("buku merah"))
        assertEquals("(Rumah)", displayQuizAnswer("(rumah)"))
        assertEquals("كِتَاب", displayQuizAnswer("كِتَاب"))
    }
}
