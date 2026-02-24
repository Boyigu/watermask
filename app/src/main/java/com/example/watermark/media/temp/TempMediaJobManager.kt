package com.example.watermark.media.temp

import android.content.Context
import java.io.File
import java.util.UUID

class TempMediaJobManager(
    private val context: Context,
) {
    data class JobFiles(
        val jobDir: File,
        val sourceFile: File,
        val overlayPngFile: File,
        val outputFile: File,
    )

    fun createJobFiles(sourceExtension: String, outputExtension: String): JobFiles {
        val root = File(context.cacheDir, "compose_jobs").apply { mkdirs() }
        val jobDir = File(root, UUID.randomUUID().toString()).apply { mkdirs() }
        val sourceFile = File(jobDir, "source.$sourceExtension")
        val overlay = File(jobDir, "overlay.png")
        val output = File(jobDir, "output.$outputExtension")
        return JobFiles(jobDir, sourceFile, overlay, output)
    }

    fun cleanup(jobDir: File) {
        if (!jobDir.exists()) return
        jobDir.deleteRecursively()
    }
}

