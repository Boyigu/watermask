package com.example.watermark.media

import android.content.Context
import android.net.Uri
import com.example.watermark.domain.model.ComposeJobState
import com.example.watermark.domain.model.ComposeMediaRequest
import com.example.watermark.domain.model.RenderWatermarkOverlayRequest
import com.example.watermark.domain.model.SelectedMedia
import com.example.watermark.domain.service.GalleryExporter
import com.example.watermark.domain.service.MediaComposeEngine
import com.example.watermark.domain.service.MediaMetadataReader
import com.example.watermark.domain.service.WatermarkOverlayRenderer
import com.example.watermark.domain.validation.VideoConstraintValidator
import com.example.watermark.media.ffmpeg.ComposeMediaEngineRequest
import com.example.watermark.media.temp.TempMediaJobManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MediaComposeOrchestrator(
    private val appContext: Context,
    val metadataReader: MediaMetadataReader,
    private val overlayRenderer: WatermarkOverlayRenderer,
    private val composeEngine: MediaComposeEngine,
    private val galleryExporter: GalleryExporter,
    private val tempMediaJobManager: TempMediaJobManager,
) {
    suspend fun composeToGallery(
        request: ComposeMediaRequest,
        onStage: (ComposeJobState) -> Unit,
    ): Uri {
        val sourceExtension = when (request.selectedMedia) {
            is SelectedMedia.Image -> "src"
            is SelectedMedia.Video -> "mp4"
        }
        val outputExtension = when (request.selectedMedia) {
            is SelectedMedia.Image -> "jpg"
            is SelectedMedia.Video -> "mp4"
        }
        val job = tempMediaJobManager.createJobFiles(sourceExtension, outputExtension)

        try {
            onStage(ComposeJobState.Preparing)
            validateMedia(request.selectedMedia)
            copyUriToFile(request.selectedMedia.sourceUri, job.sourceFile)

            onStage(ComposeJobState.RenderingOverlay)
            overlayRenderer.renderToPngFile(
                request = RenderWatermarkOverlayRequest(
                    width = request.selectedMedia.width,
                    height = request.selectedMedia.height,
                    template = request.template,
                ),
                outputFile = job.overlayPngFile,
            )

            onStage(ComposeJobState.Exporting)
            val outputTemp = composeEngine.compose(
                ComposeMediaEngineRequest(
                    selectedMedia = request.selectedMedia,
                    sourceFile = job.sourceFile,
                    overlayPngFile = job.overlayPngFile,
                    outputFile = job.outputFile,
                ),
            )

            onStage(ComposeJobState.SavingToGallery)
            return when (request.selectedMedia) {
                is SelectedMedia.Image -> galleryExporter.exportImage(outputTemp, request.outputDisplayName)
                is SelectedMedia.Video -> galleryExporter.exportVideo(outputTemp, request.outputDisplayName)
            }
        } finally {
            tempMediaJobManager.cleanup(job.jobDir)
        }
    }

    private fun validateMedia(media: SelectedMedia) {
        when (media) {
            is SelectedMedia.Image -> {
                if (media.mimeType == "image/gif") {
                    throw IllegalArgumentException("不支援 GIF 動畫圖片")
                }
            }
            is SelectedMedia.Video -> {
                VideoConstraintValidator.validate(media)?.let { throw IllegalArgumentException(it) }
            }
        }
    }

    private suspend fun copyUriToFile(uri: Uri, target: File) = withContext(Dispatchers.IO) {
        appContext.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("無法讀取來源檔案")
    }
}

