package com.example.myhalaldetector.util

import com.example.myhalaldetector.data.remote.dto.ApiErrorBody
import com.example.myhalaldetector.data.remote.dto.ApiResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

private val gson = Gson()

/**
 * Membungkus panggilan Retrofit agar semua error (jaringan, 4xx, 5xx)
 * berubah menjadi Resource.Error dengan pesan bahasa Indonesia (REQ-SCAN-13).
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Resource<ApiResponse<T>> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Resource.Success(body, body.message)
        } else {
            val error = response.errorBody()?.string()?.let {
                runCatching { gson.fromJson(it, ApiErrorBody::class.java) }.getOrNull()
            }
            Resource.Error(
                message = error?.message ?: defaultMessage(response.code()),
                fieldErrors = error?.errors.orEmpty(),
                code = response.code(),
            )
        }
    } catch (e: CancellationException) {
        throw e // jangan menelan pembatalan coroutine
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi internet kamu.")
    } catch (e: Exception) {
        Resource.Error("Terjadi kesalahan: ${e.message ?: "tidak diketahui"}")
    }
}

private fun defaultMessage(code: Int) = when (code) {
    401 -> "Sesi berakhir, silakan login kembali"
    404 -> "Data tidak ditemukan"
    in 500..599 -> "Server sedang bermasalah, coba lagi nanti"
    else -> "Permintaan gagal (kode $code)"
}