package com.example.myhalaldetector.util

/**
 * Validasi form di sisi aplikasi. Aturannya sama dengan validasi di backend
 * (src/utils/patterns.js), jadi error langsung tampil sebelum data dikirim.
 */
object Validator {
    private val NAME = Regex("^[\\p{L}][\\p{L}\\s.'-]*$")
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun name(value: String): String? = when {
        value.isBlank() -> "Nama wajib diisi"
        value.trim().length > 100 -> "Nama maksimal 100 karakter"
        !NAME.matches(value.trim()) -> "Nama hanya boleh berisi huruf, spasi, titik, apostrof, dan tanda hubung"
        else -> null
    }

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi"
        !EMAIL.matches(value.trim()) -> "Format email tidak valid"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isEmpty() -> "Password wajib diisi"
        value.length < 8 -> "Password minimal 8 karakter"
        value.length > 72 -> "Password maksimal 72 karakter"
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Konfirmasi password wajib diisi"
        confirm != password -> "Konfirmasi password tidak sama"
        else -> null
    }
}