package com.example.watermark.media.metadata

import android.content.ContentResolver
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import com.example.watermark.domain.model.SelectedMedia
import com.example.watermark.domain.service.MediaMetadataReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidMediaMetadataReader(
    private val context: Context,
) : MediaMetadataReader {

    override suspend fun read(uri: Uri): SelectedMedia = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val displayName = queryDisplayName(resolver, uri)
        val mimeType = (resolver.getType(uri) ?: guessMimeTypeFromName(displayName))
            ?: throw IllegalArgumentException("無法判斷檔案類型")

        when {
            mimeType.startsWith("image/") -> readImage(resolver, uri, mimeType, displayName)
            mimeType.startsWith("video/") -> readVideo(uri, mimeType, displayName)
            else -> throw IllegalArgumentException("僅支援圖片與影片")
        }
    }

    private fun readImage(
        resolver: ContentResolver,
        uri: Uri,
        mimeType: String,
        displayName: String?,
    ): SelectedMedia.Image {
        if (mimeType.equals("image/gif", ignoreCase = true)) {
            throw IllegalArgumentException("不支援 GIF 動畫圖片")
        }

        val (width, height) = readImageDimensions(resolver, uri)
            ?: throw IllegalArgumentException("無法讀取圖片（無法解析尺寸）")

        return SelectedMedia.Image(
            sourceUri = uri,
            mimeType = mimeType,
            displayName = displayName,
            width = width,
            height = height,
        )
    }

    private fun readImageDimensions(
        resolver: ContentResolver,
        uri: Uri,
    ): Pair<Int, Int>? {
        // 1) API 28+ first try ImageDecoder (more reliable on HEIC/HEIF and some OEM implementations)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            tryReadImageDimensionsWithImageDecoder(resolver, uri)?.let { return it }
        }

        // 2) Fallback to BitmapFactory via InputStream
        tryReadImageDimensionsWithInputStream(resolver, uri)?.let { return it }

        // 3) Final fallback via FileDescriptor (some providers behave better here)
        tryReadImageDimensionsWithFileDescriptor(resolver, uri)?.let { return it }

        return null
    }

    private fun tryReadImageDimensionsWithInputStream(
        resolver: ContentResolver,
        uri: Uri,
    ): Pair<Int, Int>? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, opts)
            } ?: return null
            val width = opts.outWidth
            val height = opts.outHeight
            if (width > 0 && height > 0) width to height else null
        }.onFailure {
            Log.w(TAG, "InputStream image bounds decode failed for $uri", it)
        }.getOrNull()
    }

    private fun tryReadImageDimensionsWithFileDescriptor(
        resolver: ContentResolver,
        uri: Uri,
    ): Pair<Int, Int>? {
        return runCatching {
            resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor, null, opts)
                val width = opts.outWidth
                val height = opts.outHeight
                if (width > 0 && height > 0) width to height else null
            }
        }.onFailure {
            Log.w(TAG, "FileDescriptor image bounds decode failed for $uri", it)
        }.getOrNull()
    }

    private fun tryReadImageDimensionsWithImageDecoder(
        resolver: ContentResolver,
        uri: Uri,
    ): Pair<Int, Int>? {
        return runCatching {
            var result: Pair<Int, Int>? = null
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeDrawable(source) { decoder, info, _ ->
                result = info.size.width to info.size.height
                // We only need header info, keep decode tiny.
                decoder.setTargetSize(1, 1)
            }
            result
        }.onFailure {
            Log.w(TAG, "ImageDecoder image bounds decode failed for $uri", it)
        }.getOrNull()
    }

    private fun readVideo(
        uri: Uri,
        mimeType: String,
        displayName: String?,
    ): SelectedMedia.Video {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
                ?: throw IllegalArgumentException("無法讀取影片寬度")
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
                ?: throw IllegalArgumentException("無法讀取影片高度")
            val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull()
                ?: 0
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                ?: throw IllegalArgumentException("無法讀取影片長度")

            val (displayWidth, displayHeight) = if (rotation == 90 || rotation == 270) {
                height to width
            } else {
                width to height
            }

            return SelectedMedia.Video(
                sourceUri = uri,
                mimeType = mimeType,
                displayName = displayName,
                width = displayWidth,
                height = displayHeight,
                durationMs = durationMs,
            )
        } finally {
            retriever.release()
        }
    }

    private fun queryDisplayName(
        resolver: ContentResolver,
        uri: Uri,
    ): String? {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx)
            }
        }
        return null
    }

    private fun guessMimeTypeFromName(displayName: String?): String? {
        val ext = displayName?.substringAfterLast('.', missingDelimiterValue = "")?.lowercase()
            ?: return null
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "heic" -> "image/heic"
            "heif" -> "image/heif"
            "mp4", "m4v" -> "video/mp4"
            "mov" -> "video/quicktime"
            "3gp" -> "video/3gpp"
            else -> null
        }
    }

    private companion object {
        const val TAG = "MediaMetadataReader"
    }
}

