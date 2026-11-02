package com.safepath.kolkata

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.maplibre.android.MapLibre

@HiltAndroidApp
class SafePathApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize MapLibre Native SDK
        try {
            MapLibre.getInstance(this)
        } catch (e: Exception) {
            // Log or handle gracefully in test environments
        }
    }
}
