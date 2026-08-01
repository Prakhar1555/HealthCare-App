package com.example.healthcareapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HealthCareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Hilt will handle dependency injection automatically
    }
}

