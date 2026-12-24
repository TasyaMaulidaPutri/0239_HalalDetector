package com.example.myhalaldetector.data.remote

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
}