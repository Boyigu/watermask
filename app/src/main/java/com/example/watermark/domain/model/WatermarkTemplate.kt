package com.example.watermark.domain.model

data class WatermarkTemplate(
    val id: Long = 0L,
    val name: String,
    val text: String,
    val mode: WatermarkMode,
    val corner: WatermarkCorner?,
    val textColorArgb: Long,
    val opacity: Float,
    val fontScaleRatio: Float,
    val marginRatioX: Float,
    val marginRatioY: Float,
    val tileRotationDeg: Float,
    val tileSpacingRatioX: Float,
    val tileSpacingRatioY: Float,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

