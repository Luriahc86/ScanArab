package com.example.siarab.ui.model

import java.text.Normalizer
import java.util.Locale

/** Preserve the rest of each name while capitalizing its first letter. */
fun formatPersonName(value: String): String = value.split(' ').joinToString(" ") { word ->
    word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
}

fun personNameError(value: String): String? {
    val normalized = Normalizer.normalize(value, Normalizer.Form.NFC)
    val allowed = normalized.all { char ->
        char == ' ' || char.isLetter() || Character.getType(char) in listOf(
            Character.NON_SPACING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt(), Character.ENCLOSING_MARK.toInt()
        )
    }
    if (!allowed || normalized.split(' ').any { it.isNotEmpty() && !it.first().isLetter() })
        return "Nama hanya boleh berisi huruf dan spasi."
    if (normalized.count { it.isLetter() } < 3) return "Nama harus memiliki minimal 3 huruf."
    if (normalized.trim().length > 100) return "Nama maksimal 100 karakter."
    return null
}
