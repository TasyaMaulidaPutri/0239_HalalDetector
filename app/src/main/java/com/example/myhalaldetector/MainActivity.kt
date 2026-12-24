package com.example.myhalaldetector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myhalaldetector.ui.navigation.AppNavHost
import com.example.myhalaldetector.ui.theme.MyHalalDetectorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as HalalDetectorApp).container
        setContent {
            MyHalalDetectorTheme {
                AppNavHost(sessionManager = container.sessionManager)
            }
        }
    }
}