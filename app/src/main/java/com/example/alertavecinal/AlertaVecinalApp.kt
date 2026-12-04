package com.example.alertavecinal

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration

@HiltAndroidApp
class AlertaVecinalApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // OpenStreetMap pide identificar la app en cada petición de mapas
        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        config.userAgentValue = "AlertaVecinal/1.0 (Android; contacto: emmanueldiazcruz52@gmail.com)"
    }
}
