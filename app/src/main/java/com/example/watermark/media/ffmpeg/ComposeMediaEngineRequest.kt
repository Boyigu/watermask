package com.example.watermark.media.ffmpeg

import com.example.watermark.domain.model.SelectedMedia
import java.io.File

data class ComposeMediaEngineRequest(
    val selectedMedia: SelectedMedia,
    val sourceFile: File,
    val overlayPngFile: File,
    val outputFile: File,
)

