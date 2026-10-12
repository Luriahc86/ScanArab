package com.example.siarab.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// =============================================================
// TOMBOL "DENGARKAN"
// =============================================================
// Backend: cukup pakai TextToSpeech bawaan Android dengan teks
// harakat dan Locale("ar"), tidak perlu endpoint.

class ArabicSpeaker(private val context: Context) {

    private var ready = false
    private var arabicSupported = false

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            val result = textToSpeech().setLanguage(Locale("ar"))
            arabicSupported =
                result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    private fun textToSpeech() = tts

    fun speak(text: String) {
        when {
            text.isBlank() -> Unit

            !ready || !arabicSupported -> Toast.makeText(
                context,
                "Suara bahasa Arab belum tersedia di perangkat ini.",
                Toast.LENGTH_SHORT
            ).show()

            else -> tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "siarab")
        }
    }

    fun shutdown() = tts.shutdown()
}

@Composable
fun rememberArabicSpeaker(): ArabicSpeaker {
    val context = LocalContext.current
    val speaker = remember { ArabicSpeaker(context) }

    DisposableEffect(Unit) {
        onDispose { speaker.shutdown() }
    }

    return speaker
}
