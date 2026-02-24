package com.example.watermark.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.watermark.domain.model.WatermarkCorner
import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.model.WatermarkTemplate

@Entity(tableName = "watermark_templates")
data class WatermarkTemplateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val text: String,
    val mode: String,
    val corner: String?,
    val textColorArgb: Long,
    val opacity: Float,
    val fontScaleRatio: Float,
    val marginRatioX: Float,
    val marginRatioY: Float,
    val tileRotationDeg: Float,
    val tileSpacingRatioX: Float,
    val tileSpacingRatioY: Float,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

fun WatermarkTemplateEntity.toDomain(): WatermarkTemplate = WatermarkTemplate(
    id = id,
    name = name,
    text = text,
    mode = WatermarkMode.valueOf(mode),
    corner = corner?.let(WatermarkCorner::valueOf),
    textColorArgb = textColorArgb,
    opacity = opacity,
    fontScaleRatio = fontScaleRatio,
    marginRatioX = marginRatioX,
    marginRatioY = marginRatioY,
    tileRotationDeg = tileRotationDeg,
    tileSpacingRatioX = tileSpacingRatioX,
    tileSpacingRatioY = tileSpacingRatioY,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun WatermarkTemplate.toEntity(): WatermarkTemplateEntity = WatermarkTemplateEntity(
    id = id,
    name = name,
    text = text,
    mode = mode.name,
    corner = corner?.name,
    textColorArgb = textColorArgb,
    opacity = opacity,
    fontScaleRatio = fontScaleRatio,
    marginRatioX = marginRatioX,
    marginRatioY = marginRatioY,
    tileRotationDeg = tileRotationDeg,
    tileSpacingRatioX = tileSpacingRatioX,
    tileSpacingRatioY = tileSpacingRatioY,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

