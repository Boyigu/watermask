package com.example.watermark.data.repo

import com.example.watermark.data.db.WatermarkTemplateDao
import com.example.watermark.data.db.toDomain
import com.example.watermark.data.db.toEntity
import com.example.watermark.domain.model.WatermarkTemplate
import com.example.watermark.domain.repo.WatermarkTemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomWatermarkTemplateRepository(
    private val dao: WatermarkTemplateDao,
) : WatermarkTemplateRepository {
    override suspend fun getAll(): List<WatermarkTemplate> = dao.getAllOnce().map { it.toDomain() }

    override fun observeAll(): Flow<List<WatermarkTemplate>> =
        dao.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): WatermarkTemplate? = dao.getById(id)?.toDomain()

    override suspend fun create(template: WatermarkTemplate): Long = dao.insert(template.toEntity())

    override suspend fun update(template: WatermarkTemplate) {
        dao.update(template.toEntity())
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}

