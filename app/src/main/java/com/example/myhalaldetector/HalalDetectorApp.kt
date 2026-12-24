package com.example.myhalaldetector

import android.app.Application
import com.example.myhalaldetector.di.AppContainer

/**
 * Application class: membuat AppContainer satu kali saat aplikasi dibuka,
 * sehingga Retrofit, DataStore, dan repository dipakai bersama oleh semua layar.
 */
class HalalDetectorApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}