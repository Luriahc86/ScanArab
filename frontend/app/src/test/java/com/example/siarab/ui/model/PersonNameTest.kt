package com.example.siarab.ui.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PersonNameTest {
    @Test fun formatsAndValidatesNames() {
        assertEquals("Budi Santoso", formatPersonName("budi santoso"))
        assertNull(personNameError("Éka Putri"))
        listOf("ab", "A B", "Budi2", "Budi!", "Budi-Santoso").forEach {
            assertNotNull(personNameError(it))
        }
    }
}
