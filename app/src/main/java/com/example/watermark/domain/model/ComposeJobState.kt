package com.example.watermark.domain.model

import android.net.Uri

sealed class ComposeJobState {
    data object Idle : ComposeJobState()
    data object Preparing : ComposeJobState()
    data object RenderingOverlay : ComposeJobState()
    data object Exporting : ComposeJobState()
    data object SavingToGallery : ComposeJobState()
    data class Success(val outputUri: Uri) : ComposeJobState()
    data class Error(val message: String) : ComposeJobState()
}

