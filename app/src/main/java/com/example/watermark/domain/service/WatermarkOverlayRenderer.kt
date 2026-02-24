package com.example.watermark.domain.service

import com.example.watermark.domain.model.RenderWatermarkOverlayRequest
import java.io.File

interface WatermarkOverlayRenderer {
    suspend fun renderToPngFile(
        request: RenderWatermarkOverlayRequest,
        outputFile: File,
    ): File
}

