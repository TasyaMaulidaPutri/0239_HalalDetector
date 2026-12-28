package com.example.myhalaldetector.di

import android.content.Context
import com.example.myhalaldetector.BuildConfig
import com.example.myhalaldetector.data.local.SessionManager
import com.example.myhalaldetector.data.remote.ApiService
import com.example.myhalaldetector.data.remote.AuthInterceptor
import com.example.myhalaldetector.data.remote.TokenAuthenticator
import com.example.myhalaldetector.data.repository.AuthRepository
import com.example.myhalaldetector.data.repository.AvoidedRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.example.myhalaldetector.data.local.ImageStorage
import com.example.myhalaldetector.data.ocr.TextRecognizerHelper
import com.example.myhalaldetector.data.repository.HistoryRepository
import com.example.myhalaldetector.data.repository.ScanRepository

/**
 * Tempat membuat semua dependency (dependency injection manual).
 * ViewModel mengambil repository dari sini lewat ViewModel Factory.
 */
class AppContainer(context: Context) {

    val sessionManager = SessionManager(context)
    val imageStorage = ImageStorage(context)
    val textRecognizer = TextRecognizerHelper(context)

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Client khusus untuk memanggil /auth/refresh (tanpa authenticator agar tidak berulang).
    private val refreshApi: ApiService = retrofit(
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .build(),
    ).create(ApiService::class.java)

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionManager))
        .authenticator(TokenAuthenticator(sessionManager, refreshApi))
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        // Analisis AI bisa memakan waktu lebih lama
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService = retrofit(okHttpClient).create(ApiService::class.java)

    val authRepository = AuthRepository(apiService, sessionManager)
    val avoidedRepository = AvoidedRepository(apiService)
    val scanRepository = ScanRepository(apiService)
    val historyRepository = HistoryRepository(apiService)
}