package com.example.watermark.domain.repo

import com.example.watermark.domain.model.WatermarkTemplate
import kotlinx.coroutines.flow.Flow

interface WatermarkTemplateRepository {
    suspend fun getAll(): List<WatermarkTemplate>
    fun observeAll(): Flow<List<WatermarkTemplate>>
    suspend fun getById(id: Long): WatermarkTemplate?
    suspend fun create(template: WatermarkTemplate): Long
    suspend fun update(template: WatermarkTemplate)
    suspend fun delete(id: Long)
}

