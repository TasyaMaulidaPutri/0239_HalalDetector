package com.example.myhalaldetector.data.remote

import com.example.myhalaldetector.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/** Menambahkan header "Authorization: Bearer <access_token>" ke setiap request. */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (isPublicEndpoint(request.url.encodedPath)) return chain.proceed(request)

        val token = runBlocking { sessionManager.getAccessToken() }
        val authorized = if (token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(authorized)
    }

    companion object {
        private val PUBLIC_PATHS = listOf("/auth/login", "/auth/register", "/auth/refresh")
        fun isPublicEndpoint(path: String) = PUBLIC_PATHS.any { path.endsWith(it) }
    }
}