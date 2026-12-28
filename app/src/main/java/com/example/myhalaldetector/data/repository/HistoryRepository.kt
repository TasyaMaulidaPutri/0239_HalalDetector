package com.example.myhalaldetector.data.repository

import com.example.myhalaldetector.data.remote.ApiService
import com.example.myhalaldetector.data.remote.dto.ApiResponse
import com.example.myhalaldetector.data.remote.dto.BulkDeleteRequest
import com.example.myhalaldetector.data.remote.dto.ScanDto
import com.example.myhalaldetector.data.remote.dto.UpdateScanRequest
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.safeApiCall
import retrofit2.Response

/** Satu halaman hasil daftar riwayat. */
data class ScanPage(
    val items: List<ScanDto>,
    val page: Int,
    val totalPages: Int,
)

/**
 * Sumber data Riwayat Scan (F3) dan Favorit (F4).
 * Favorit bukan tabel terpisah, melainkan riwayat dengan is_favorite = true (SRS 3.4.1).
 */
class HistoryRepository(private val api: ApiService) {

    /** Daftar riwayat terbaru dulu, dengan pencarian & filter status (REQ-HIST-3, 6; REQ-FAV-2, 5). */
    suspend fun getList(
        search: String,
        status: String?,
        favoritesOnly: Boolean,
        page: Int,
    ): Resource<ScanPage> =
        when (
            val result = safeApiCall {
                api.getScans(
                    search = search.trim().ifBlank { null },
                    status = status,
                    favorite = if (favoritesOnly) true else null,
                    page = page,
                    limit = PAGE_SIZE,
                )
            }
        ) {
            is Resource.Success -> {
                val body = result.data
                Resource.Success(
                    ScanPage(
                        items = body.data.orEmpty(),
                        page = body.meta?.page ?: page,
                        totalPages = body.meta?.total_pages ?: 1,
                    ),
                )
            }
            is Resource.Error -> result
        }

    suspend fun getDetail(id: Int): Resource<ScanDto> = scanResult { api.getScan(id) }

    /** Ubah data produk & catatan (REQ-HIST-4). String kosong berarti dikosongkan. */
    suspend fun updateInfo(
        id: Int,
        productName: String,
        brand: String,
        category: String,
        note: String,
    ): Resource<ScanDto> = scanResult {
        api.updateScan(
            id,
            UpdateScanRequest(
                productName = productName.trim(),
                brand = brand.trim(),
                category = category.trim(),
                note = note.trim(),
            ),
        )
    }

    /**
     * Tandai / hapus dari favorit (REQ-FAV-1, 4). Data riwayat tidak dihapus.
     * note = null berarti catatan tidak diubah.
     */
    suspend fun setFavorite(id: Int, favorite: Boolean, note: String? = null): Resource<ScanDto> =
        scanResult { api.updateScan(id, UpdateScanRequest(isFavorite = favorite, note = note?.trim())) }

    /** Ubah catatan favorit (REQ-FAV-3). */
    suspend fun updateNote(id: Int, note: String): Resource<ScanDto> =
        scanResult { api.updateScan(id, UpdateScanRequest(note = note.trim())) }

    /** Hapus satu riwayat (REQ-HIST-5). */
    suspend fun delete(id: Int): Resource<String> =
        when (val result = safeApiCall { api.deleteScan(id) }) {
            is Resource.Success -> Resource.Success(result.data.message)
            is Resource.Error -> result
        }

    /** Hapus banyak riwayat sekaligus (REQ-HIST-5). */
    suspend fun bulkDelete(ids: List<Int>): Resource<String> =
        when (val result = safeApiCall { api.bulkDeleteScans(BulkDeleteRequest(ids)) }) {
            is Resource.Success -> Resource.Success(result.data.message)
            is Resource.Error -> result
        }

    private suspend fun scanResult(call: suspend () -> Response<ApiResponse<ScanDto>>): Resource<ScanDto> =
        when (val result = safeApiCall(call)) {
            is Resource.Success -> Resource.Success(result.data.data!!, result.data.message)
            is Resource.Error -> result
        }

    companion object {
        const val PAGE_SIZE = 20
    }
}