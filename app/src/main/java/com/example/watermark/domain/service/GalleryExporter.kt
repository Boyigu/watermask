package com.example.watermark.domain.service

import android.net.Uri
import java.io.File

interface GalleryExporter {
    suspend fun exportImage(tempFile: File, preferredName: String): Uri
    suspend fun exportVideo(tempFile: File, preferredName: String): Uri
}

