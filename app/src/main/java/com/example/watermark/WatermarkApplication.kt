package com.example.watermark

import android.app.Application
import com.example.watermark.app.AppContainer

class WatermarkApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}

