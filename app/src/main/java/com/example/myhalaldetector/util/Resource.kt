package com.example.myhalaldetector.util

/** Hasil pemanggilan repository: berhasil membawa data, gagal membawa pesan error. */
sealed class Resource<out T> {
    data class Success<T>(val data: T, val message: String? = null) : Resource<T>()
    data class Error(
        val message: String,
        // Error per field dari backend, mis. {"email": "Format email tidak valid"}
        val fieldErrors: Map<String, String> = emptyMap(),
        val code: Int? = null,
    ) : Resource<Nothing>()
}