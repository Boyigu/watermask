package com.example.watermark.ui.template

import com.example.watermark.domain.model.WatermarkTemplate

data class TemplateListUiState(
    val templates: List<WatermarkTemplate> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val pendingDeleteTemplate: WatermarkTemplate? = null,
)

