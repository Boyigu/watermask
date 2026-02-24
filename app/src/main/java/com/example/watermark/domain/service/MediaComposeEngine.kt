package com.example.watermark.domain.service

import com.example.watermark.media.ffmpeg.ComposeMediaEngineRequest
import java.io.File

interface MediaComposeEngine {
    suspend fun compose(request: ComposeMediaEngineRequest): File
}

