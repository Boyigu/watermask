package com.example.watermark.media.ffmpeg

import java.io.File

class FfmpegCommandBuilder {
    fun buildImageOverlayCommand(
        sourceFile: File,
        overlayPngFile: File,
        outputFile: File,
    ): String = listOf(
        "-y",
        "-i", quote(sourceFile),
        "-i", quote(overlayPngFile),
        "-filter_complex", quote("overlay=0:0"),
        "-q:v", "2",
        "-frames:v", "1",
        quote(outputFile),
    ).joinToString(" ")

    fun buildVideoOverlayCommand(
        sourceFile: File,
        overlayPngFile: File,
        outputFile: File,
    ): String = listOf(
        "-y",
        "-i", quote(sourceFile),
        "-i", quote(overlayPngFile),
        "-filter_complex", quote("overlay=0:0,format=yuv420p"),
        "-c:v", "mpeg4",
        "-q:v", "4",
        "-c:a", "aac",
        "-movflags", "+faststart",
        quote(outputFile),
    ).joinToString(" ")

    private fun quote(file: File): String = quote(file.absolutePath)

    private fun quote(text: String): String = "'${text.replace("'", "'\\''")}'"
}
