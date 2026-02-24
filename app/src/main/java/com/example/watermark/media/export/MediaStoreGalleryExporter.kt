package com.example.watermark.media.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.watermark.domain.service.GalleryExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

class MediaStoreGalleryExporter(
    private val context: Context,
) : GalleryExporter {
    override suspend fun exportImage(tempFile: File, preferredName: String): Uri =
        export(
            tempFile = tempFile,
            preferredName = ensureExtension(preferredName, "jpg"),
            mimeType = "image/jpeg",
            collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            relativeDir = Environment.DIRECTORY_PICTURES + "/Watermark",
        )

    override suspend fun exportVideo(tempFile: File, preferredName: String): Uri =
        export(
            tempFile = tempFile,
            preferredName = ensureExtension(preferredName, "mp4"),
            mimeType = "video/mp4",
            collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            relativeDir = Environment.DIRECTORY_MOVIES + "/Watermark",
        )

    private suspend fun export(
        tempFile: File,
        preferredName: String,
        mimeType: String,
        collection: Uri,
        relativeDir: String,
    ): Uri = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, preferredName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(collection, values)
            ?: throw IllegalStateException("無法建立輸出檔案")

        try {
            resolver.openOutputStream(uri)?.use { output ->
                FileInputStream(tempFile).use { input -> input.copyTo(output) }
            } ?: throw IllegalStateException("無法開啟輸出串流")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val complete = ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                }
                resolver.update(uri, complete, null, null)
            }
            uri
        } catch (t: Throwable) {
            resolver.delete(uri, null, null)
            throw t
        }
    }

    private fun ensureExtension(name: String, extension: String): String {
        return if (name.lowercase().endsWith(".$extension")) name else "$name.$extension"
    }
}

