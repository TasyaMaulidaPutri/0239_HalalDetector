package com.example.myhalaldetector.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Mengubah waktu dari backend (UTC, format ISO 8601) menjadi waktu lokal HP. */
object DateFormatter {

    private val OUTPUT = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

    /** Contoh: "2026-12-28T14:05:00.000Z" -> "28 Des 2026, 21:05" (WIB). */
    fun scanTime(raw: String?): String {
        if (raw.isNullOrBlank()) return "-"
        return try {
            Instant.parse(raw).atZone(ZoneId.systemDefault()).format(OUTPUT)
        } catch (e: Exception) {
            raw
        }
    }
}