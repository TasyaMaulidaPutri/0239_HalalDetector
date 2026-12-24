package com.example.myhalaldetector.data.remote.dto

/** Bentuk respons standar dari backend: { success, message, data, meta } */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?,
    val meta: PageMeta? = null,
)

data class PageMeta(
    val page: Int,
    val limit: Int,
    val total: Int,
    val total_pages: Int,
)

/** Bentuk respons gagal: { success: false, message, errors: { field: pesan } } */
data class ApiErrorBody(
    val message: String?,
    val errors: Map<String, String>?,
)