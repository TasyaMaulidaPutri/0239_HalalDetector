package com.example.myhalaldetector.data.remote

import com.example.myhalaldetector.data.remote.dto.AvoidedDto
import com.example.myhalaldetector.data.remote.dto.AvoidedRequest
import com.example.myhalaldetector.data.remote.dto.AvoidedUpdateRequest
import com.example.myhalaldetector.data.remote.dto.ApiResponse
import com.example.myhalaldetector.data.remote.dto.LoginDto
import com.example.myhalaldetector.data.remote.dto.LoginRequest
import com.example.myhalaldetector.data.remote.dto.RefreshRequest
import com.example.myhalaldetector.data.remote.dto.RegisterRequest
import com.example.myhalaldetector.data.remote.dto.TokenDto
import com.example.myhalaldetector.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query
import com.example.myhalaldetector.data.remote.dto.AnalyzeRequest
import com.example.myhalaldetector.data.remote.dto.AnalyzeResultDto
import com.example.myhalaldetector.data.remote.dto.BulkDeleteRequest
import com.example.myhalaldetector.data.remote.dto.BulkDeleteResultDto
import com.example.myhalaldetector.data.remote.dto.CreateScanRequest
import com.example.myhalaldetector.data.remote.dto.ScanDto
import com.example.myhalaldetector.data.remote.dto.UpdateScanRequest


/** Daftar endpoint backend Halal Detector (lihat README repo API). */
interface ApiService {

    // ---------- Autentikasi ----------
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginDto>>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<ApiResponse<TokenDto>>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<ApiResponse<Any>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<UserDto>>

    // ---------- Bahan Dihindari ----------
    @GET("avoided-ingredients")
    suspend fun getAvoided(
        @Query("search") search: String?,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<ApiResponse<List<AvoidedDto>>>

    @POST("avoided-ingredients")
    suspend fun addAvoided(@Body body: AvoidedRequest): Response<ApiResponse<AvoidedDto>>

    @PATCH("avoided-ingredients/{id}")
    suspend fun updateAvoided(
        @Path("id") id: Int,
        @Body body: AvoidedUpdateRequest,
    ): Response<ApiResponse<AvoidedDto>>

    @DELETE("avoided-ingredients/{id}")
    suspend fun deleteAvoided(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ---------- Scan ----------
    @POST("analyze")
    suspend fun analyze(@Body body: AnalyzeRequest): Response<ApiResponse<AnalyzeResultDto>>

    @POST("scans")
    suspend fun createScan(@Body body: CreateScanRequest): Response<ApiResponse<ScanDto>>


    // ---------- Riwayat & Favorit ----------
    @GET("scans")
    suspend fun getScans(
        @Query("search") search: String?,
        @Query("status") status: String?,
        @Query("favorite") favorite: Boolean?,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<ApiResponse<List<ScanDto>>>

    @GET("scans/{id}")
    suspend fun getScan(@Path("id") id: Int): Response<ApiResponse<ScanDto>>

    @PATCH("scans/{id}")
    suspend fun updateScan(
        @Path("id") id: Int,
        @Body body: UpdateScanRequest,
    ): Response<ApiResponse<ScanDto>>

    @DELETE("scans/{id}")
    suspend fun deleteScan(@Path("id") id: Int): Response<ApiResponse<Any>>

    @POST("scans/bulk-delete")
    suspend fun bulkDeleteScans(@Body body: BulkDeleteRequest): Response<ApiResponse<BulkDeleteResultDto>>
}