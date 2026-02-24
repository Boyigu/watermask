package com.example.watermark.util

import android.content.Context
import com.example.watermark.WatermarkApplication
import com.example.watermark.app.AppContainer

val Context.appContainer: AppContainer
    get() = (applicationContext as WatermarkApplication).appContainer

