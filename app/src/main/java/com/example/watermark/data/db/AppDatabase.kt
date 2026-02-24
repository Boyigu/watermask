package com.example.watermark.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WatermarkTemplateEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun watermarkTemplateDao(): WatermarkTemplateDao
}

