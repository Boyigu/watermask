package com.example.watermark.ui.template

import com.example.watermark.domain.model.WatermarkCorner
import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.model.WatermarkTemplate

data class TemplateEditorUiState(
    val templateId: Long? = null,
    val name: String = "",
    val text: String = "",
    val mode: WatermarkMode = WatermarkMode.CORNER,
    val corner: WatermarkCorner = WatermarkCorner.BOTTOM_END,
    val textColorArgb: Long = 0x00FFFFFF,
    val opacity: Float = 0.25f,
    val fontScaleRatio: Float = 0.045f,
    val marginRatioX: Float = 0.03f,
    val marginRatioY: Float = 0.03f,
    val tileRotationDeg: Float = -25f,
    val tileSpacingRatioX: Float = 0.12f,
    val tileSpacingRatioY: Float = 0.12f,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val nameError: String? = null,
    val textError: String? = null,
    val errorMessage: String? = null,
) {
    fun toTemplate(nowMs: Long): WatermarkTemplate = WatermarkTemplate(
        id = templateId ?: 0L,
        name = name.trim(),
        text = text.trim(),
        mode = mode,
        corner = if (mode == WatermarkMode.CORNER) corner else null,
        textColorArgb = textColorArgb,
        opacity = opacity,
        fontScaleRatio = fontScaleRatio,
        marginRatioX = marginRatioX,
        marginRatioY = marginRatioY,
        tileRotationDeg = tileRotationDeg,
        tileSpacingRatioX = tileSpacingRatioX,
        tileSpacingRatioY = tileSpacingRatioY,
        createdAtEpochMs = nowMs,
        updatedAtEpochMs = nowMs,
    )
}

