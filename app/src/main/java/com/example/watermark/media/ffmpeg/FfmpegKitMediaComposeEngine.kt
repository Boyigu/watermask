package com.example.watermark.media.ffmpeg

import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import com.example.watermark.domain.model.SelectedMedia
import com.example.watermark.domain.service.MediaComposeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class FfmpegKitMediaComposeEngine(
    private val commandBuilder: FfmpegCommandBuilder,
) : MediaComposeEngine {
    override suspend fun compose(request: ComposeMediaEngineRequest): File = withContext(Dispatchers.IO) {
        val command = when (request.selectedMedia) {
            is SelectedMedia.Image -> commandBuilder.buildImageOverlayCommand(
                sourceFile = request.sourceFile,
                overlayPngFile = request.overlayPngFile,
                outputFile = request.outputFile,
            )
            is SelectedMedia.Video -> commandBuilder.buildVideoOverlayCommand(
                sourceFile = request.sourceFile,
                overlayPngFile = request.overlayPngFile,
                outputFile = request.outputFile,
            )
        }

        val session = FFmpegKit.execute(command)
        val returnCode = session.returnCode
        if (!ReturnCode.isSuccess(returnCode) || !request.outputFile.exists()) {
            val log = session.allLogsAsString
            throw IllegalStateException("FFmpeg 合成失敗: ${log.takeLast(1200)}")
        }
        request.outputFile
    }
}

