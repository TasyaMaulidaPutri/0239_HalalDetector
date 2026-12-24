package com.example.myhalaldetector.data.repository

import com.example.myhalaldetector.data.remote.ApiService
import com.example.myhalaldetector.data.remote.dto.AvoidedDto
import com.example.myhalaldetector.data.remote.dto.AvoidedRequest
import com.example.myhalaldetector.data.remote.dto.AvoidedUpdateRequest
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.safeApiCall

/** Satu halaman hasil daftar bahan dihindari. */
data class AvoidedPage(
    val items: List<AvoidedDto>,
    val page: Int,
    val totalPages: Int,
)

/** Sumber data fitur Bahan Dihindari (REQ-AVOID). */
class AvoidedRepository(private val api: ApiService) {

    suspend fun getList(search: String, page: Int): Resource<AvoidedPage> =
        when (val result = safeApiCall { api.getAvoided(search.trim().ifBlank { null }, page, PAGE_SIZE) }) {
            is Resource.Success -> {
                val body = result.data
                Resource.Success(
                    AvoidedPage(
                        items = body.data.orEmpty(),
                        page = body.meta?.page ?: page,
                        totalPages = body.meta?.total_pages ?: 1,
                    ),
                )
            }
            is Resource.Error -> result
        }

    suspend fun add(name: String, reason: String, note: String): Resource<String> =
        when (val result = safeApiCall {
            api.addAvoided(AvoidedRequest(name.trim(), reason, note.trim().ifBlank { null }))
        }) {
            is Resource.Success -> Resource.Success(result.data.message)
            is Resource.Error -> result
        }

    suspend fun update(id: Int, name: String, reason: String, note: String): Resource<String> =
        when (val result = safeApiCall {
            api.updateAvoided(id, AvoidedUpdateRequest(name = name.trim(), reason = reason, note = note.trim()))
        }) {
            is Resource.Success -> Resource.Success(result.data.message)
            is Resource.Error -> result
        }

    suspend fun setActive(id: Int, active: Boolean): Resource<AvoidedDto> =
        when (val result = safeApiCall { api.updateAvoided(id, AvoidedUpdateRequest(isActive = active)) }) {
            is Resource.Success -> Resource.Success(result.data.data!!)
            is Resource.Error -> result
        }

    suspend fun delete(id: Int): Resource<String> =
        when (val result = safeApiCall { api.deleteAvoided(id) }) {
            is Resource.Success -> Resource.Success(result.data.message)
            is Resource.Error -> result
        }

    companion object {
        const val PAGE_SIZE = 20
    }
}