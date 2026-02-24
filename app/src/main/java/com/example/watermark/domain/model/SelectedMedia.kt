package com.example.watermark.domain.model

import android.net.Uri

sealed class SelectedMedia {
    abstract val sourceUri: Uri
    abstract val mimeType: String
    abstract val displayName: String?
    abstract val width: Int
    abstract val height: Int
    abstract val durationMs: Long?

    data class Image(
        override val sourceUri: Uri,
        override val mimeType: String,
        override val displayName: String?,
        override val width: Int,
        override val height: Int,
        override val durationMs: Long? = null,
    ) : SelectedMedia()

    data class Video(
        override val sourceUri: Uri,
        override val mimeType: String,
        override val displayName: String?,
        override val width: Int,
        override val height: Int,
        override val durationMs: Long?,
    ) : SelectedMedia()
}

