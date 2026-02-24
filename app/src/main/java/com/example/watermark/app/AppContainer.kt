package com.example.watermark.app

import android.content.Context
import androidx.room.Room
import com.example.watermark.data.db.AppDatabase
import com.example.watermark.data.repo.RoomWatermarkTemplateRepository
import com.example.watermark.domain.repo.WatermarkTemplateRepository
import com.example.watermark.domain.service.GalleryExporter
import com.example.watermark.domain.service.MediaComposeEngine
import com.example.watermark.domain.service.MediaMetadataReader
import com.example.watermark.domain.service.WatermarkOverlayRenderer
import com.example.watermark.media.MediaComposeOrchestrator
import com.example.watermark.media.export.MediaStoreGalleryExporter
import com.example.watermark.media.ffmpeg.FfmpegCommandBuilder
import com.example.watermark.media.ffmpeg.FfmpegKitMediaComposeEngine
import com.example.watermark.media.metadata.AndroidMediaMetadataReader
import com.example.watermark.media.overlay.AndroidCanvasWatermarkOverlayRenderer
import com.example.watermark.media.overlay.WatermarkLayoutCalculator
import com.example.watermark.media.temp.TempMediaJobManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "watermark.db").build()
    }

    val watermarkTemplateRepository: WatermarkTemplateRepository by lazy {
        RoomWatermarkTemplateRepository(database.watermarkTemplateDao())
    }

    val mediaMetadataReader: MediaMetadataReader by lazy {
        AndroidMediaMetadataReader(appContext)
    }

    val watermarkLayoutCalculator: WatermarkLayoutCalculator by lazy {
        WatermarkLayoutCalculator()
    }

    val watermarkOverlayRenderer: WatermarkOverlayRenderer by lazy {
        AndroidCanvasWatermarkOverlayRenderer(watermarkLayoutCalculator)
    }

    val mediaComposeEngine: MediaComposeEngine by lazy {
        FfmpegKitMediaComposeEngine(FfmpegCommandBuilder())
    }

    val galleryExporter: GalleryExporter by lazy {
        MediaStoreGalleryExporter(appContext)
    }

    val tempMediaJobManager: TempMediaJobManager by lazy {
        TempMediaJobManager(appContext)
    }

    val mediaComposeOrchestrator: MediaComposeOrchestrator by lazy {
        MediaComposeOrchestrator(
            appContext = appContext,
            metadataReader = mediaMetadataReader,
            overlayRenderer = watermarkOverlayRenderer,
            composeEngine = mediaComposeEngine,
            galleryExporter = galleryExporter,
            tempMediaJobManager = tempMediaJobManager,
        )
    }
}

