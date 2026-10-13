package com.example.siarab.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// =============================================================
// SUARA BAHASA ARAB (TOMBOL "DENGARKAN")
// =============================================================
// Memakai TextToSpeech bawaan Android, jadi tidak butuh endpoint
// backend. Mesin suara dilepas otomatis saat layar ditutup.

class ArabicSpeaker(private val context: Context) {

    @Volatile
    private var initialized = false

    private val tts = TextToSpeech(context.applicationContext) { status ->
        initialized = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String) {
        if (text.isBlank()) return

        val languageResult = if (initialized) tts.setLanguage(Locale.forLanguageTag("ar")) else TextToSpeech.LANG_NOT_SUPPORTED
        if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(context, "Suara bahasa Arab belum tersedia di HP ini.", Toast.LENGTH_SHORT).show()
            return
        }

        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "scanarab-word")
    }

    fun release() {
        tts.stop()
        tts.shutdown()
    }
}

@Composable
fun rememberArabicSpeaker(): ArabicSpeaker {
    val context = LocalContext.current
    val speaker = remember { ArabicSpeaker(context) }

    DisposableEffect(speaker) {
        onDispose { speaker.release() }
    }

    return speaker
}
