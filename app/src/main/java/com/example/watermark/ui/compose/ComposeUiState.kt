package com.example.watermark.ui.compose

import com.example.watermark.domain.model.ComposeJobState
import com.example.watermark.domain.model.SelectedMedia
import com.example.watermark.domain.model.WatermarkTemplate

data class ComposeUiState(
    val templates: List<WatermarkTemplate> = emptyList(),
    val selectedTemplateId: Long? = null,
    val selectedMedia: SelectedMedia? = null,
    val isReadingMedia: Boolean = false,
    val mediaErrorMessage: String? = null,
    val composeJobState: ComposeJobState = ComposeJobState.Idle,
) {
    val selectedTemplate: WatermarkTemplate?
        get() = templates.firstOrNull { it.id == selectedTemplateId }

    val isComposing: Boolean
        get() = composeJobState is ComposeJobState.Preparing ||
            composeJobState is ComposeJobState.RenderingOverlay ||
            composeJobState is ComposeJobState.Exporting ||
            composeJobState is ComposeJobState.SavingToGallery
}

