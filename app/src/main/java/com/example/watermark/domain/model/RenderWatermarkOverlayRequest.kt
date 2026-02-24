package com.example.watermark.domain.model

data class RenderWatermarkOverlayRequest(
    val width: Int,
    val height: Int,
    val template: WatermarkTemplate,
)

