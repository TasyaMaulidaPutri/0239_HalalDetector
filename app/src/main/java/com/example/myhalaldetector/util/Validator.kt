package com.example.myhalaldetector.util

/**
 * Validasi form di sisi aplikasi. Aturannya sama dengan validasi di backend
 * (src/utils/patterns.js), jadi error langsung tampil sebelum data dikirim.
 */
object Validator {
    private val NAME = Regex("^[\\p{L}][\\p{L}\\s.'-]*$")
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val INGREDIENT = Regex("^[\\p{L}\\p{M}\\p{N}][\\p{L}\\p{M}\\p{N}\\s.,'()-]*$")
    private val FREE_TEXT = Regex("^[\\p{L}\\p{M}\\p{N}\\s.,:;!?'\"()\\[\\]/%&+=*#@_-]*$")
    private val PRODUCT_TEXT = Regex("^[\\p{L}\\p{M}\\p{N}][\\p{L}\\p{M}\\p{N}\\s.,'&()/%+-]*$")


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

    fun ingredientName(value: String): String? = when {
        value.isBlank() -> "Nama bahan wajib diisi"
        value.trim().length > 150 -> "Nama bahan maksimal 150 karakter"
        !INGREDIENT.matches(value.trim()) -> "Nama bahan hanya boleh berisi huruf, angka, spasi, dan tanda . , ' ( ) -"
        else -> null
    }

    fun note(value: String): String? = when {
        value.trim().length > 2000 -> "Catatan maksimal 2000 karakter"
        !FREE_TEXT.matches(value.trim()) -> "Catatan mengandung karakter yang tidak diizinkan (emoji atau simbol seperti < > { })"
        else -> null
    }

    fun ocrText(value: String): String? = when {
        value.isBlank() -> "Teks komposisi tidak boleh kosong"
        value.trim().length > 5000 -> "Teks komposisi maksimal 5000 karakter"
        else -> null
    }

    /** Untuk field opsional seperti nama produk & merek: boleh kosong, tapi kalau diisi harus valid. */
    fun optionalProductText(value: String, label: String, max: Int): String? = when {
        value.isBlank() -> null
        value.trim().length > max -> "$label maksimal $max karakter"
        !PRODUCT_TEXT.matches(value.trim()) -> "$label hanya boleh berisi huruf, angka, spasi, dan tanda . , ' & ( ) / % + -"
        else -> null
    }
}