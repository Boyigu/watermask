package com.example.watermark.domain.model

data class ComposeMediaRequest(
    val selectedMedia: SelectedMedia,
    val template: WatermarkTemplate,
    val outputDisplayName: String,
)

