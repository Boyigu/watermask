package com.example.watermark.domain.service

import android.net.Uri
import com.example.watermark.domain.model.SelectedMedia

interface MediaMetadataReader {
    suspend fun read(uri: Uri): SelectedMedia
}

