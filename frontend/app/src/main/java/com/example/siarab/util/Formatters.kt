package com.example.siarab.util

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// =============================================================
// FORMAT TANGGAL
// =============================================================

private val IndonesianLocale = Locale("id", "ID")

/**
 * scanned_at dari backend berupa waktu UTC, misal "2026-10-04T08:00:00.123456".
 * Diubah ke zona waktu HP dengan format "4 Okt 2026".
 */
fun formatScanDate(scannedAt: String?): String {
    if (scannedAt.isNullOrBlank()) return "-"

    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(scannedAt.take(19)) ?: return scannedAt
        SimpleDateFormat("d MMM yyyy", IndonesianLocale).format(date)
    } catch (e: Exception) {
        scannedAt
    }
}

/**
 * start_date minggu dari /stats/me ("2026-10-05") menjadi "Okt 2026".
 */
fun formatMonthYear(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return ""

    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(isoDate) ?: return ""
        SimpleDateFormat("MMM yyyy", IndonesianLocale).format(date)
    } catch (e: Exception) {
        ""
    }
}
