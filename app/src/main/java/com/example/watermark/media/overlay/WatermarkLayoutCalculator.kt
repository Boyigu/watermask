package com.example.watermark.media.overlay

import com.example.watermark.domain.model.WatermarkCorner
import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.model.WatermarkTemplate
import kotlin.math.max

data class WatermarkTextPlacement(
    val topLeftX: Float,
    val topLeftY: Float,
    val rotationDeg: Float,
)

class WatermarkLayoutCalculator {
    fun calculatePlacements(
        canvasWidth: Int,
        canvasHeight: Int,
        template: WatermarkTemplate,
        textWidth: Float,
        textHeight: Float,
    ): List<WatermarkTextPlacement> {
        if (canvasWidth <= 0 || canvasHeight <= 0 || textWidth <= 0f || textHeight <= 0f) {
            return emptyList()
        }
        return when (template.mode) {
            WatermarkMode.CORNER -> listOf(cornerPlacement(canvasWidth, canvasHeight, template, textWidth, textHeight))
            WatermarkMode.TILE -> tilePlacements(canvasWidth, canvasHeight, template, textWidth, textHeight)
        }
    }

    private fun cornerPlacement(
        canvasWidth: Int,
        canvasHeight: Int,
        template: WatermarkTemplate,
        textWidth: Float,
        textHeight: Float,
    ): WatermarkTextPlacement {
        val marginX = canvasWidth * template.marginRatioX
        val marginY = canvasHeight * template.marginRatioY
        val corner = template.corner ?: WatermarkCorner.BOTTOM_END

        val x = when (corner) {
            WatermarkCorner.TOP_START, WatermarkCorner.BOTTOM_START -> marginX
            WatermarkCorner.TOP_END, WatermarkCorner.BOTTOM_END -> canvasWidth - marginX - textWidth
        }.coerceAtLeast(0f)

        val y = when (corner) {
            WatermarkCorner.TOP_START, WatermarkCorner.TOP_END -> marginY
            WatermarkCorner.BOTTOM_START, WatermarkCorner.BOTTOM_END -> canvasHeight - marginY - textHeight
        }.coerceAtLeast(0f)

        return WatermarkTextPlacement(
            topLeftX = x.coerceAtMost(canvasWidth - textWidth),
            topLeftY = y.coerceAtMost(canvasHeight - textHeight),
            rotationDeg = 0f,
        )
    }

    private fun tilePlacements(
        canvasWidth: Int,
        canvasHeight: Int,
        template: WatermarkTemplate,
        textWidth: Float,
        textHeight: Float,
    ): List<WatermarkTextPlacement> {
        val spacingX = max(canvasWidth * template.tileSpacingRatioX, textWidth * 0.35f)
        val spacingY = max(canvasHeight * template.tileSpacingRatioY, textHeight * 0.8f)
        val stepX = textWidth + spacingX
        val stepY = textHeight + spacingY

        val startX = -canvasWidth.toFloat()
        val endX = canvasWidth * 2f
        val startY = -canvasHeight.toFloat()
        val endY = canvasHeight * 2f

        val placements = ArrayList<WatermarkTextPlacement>(256)
        var row = 0
        var y = startY
        while (y <= endY && placements.size < MAX_TILE_PLACEMENTS) {
            val rowOffset = if (row % 2 == 0) 0f else stepX / 2f
            var x = startX - rowOffset
            while (x <= endX && placements.size < MAX_TILE_PLACEMENTS) {
                placements += WatermarkTextPlacement(
                    topLeftX = x,
                    topLeftY = y,
                    rotationDeg = template.tileRotationDeg,
                )
                x += stepX
            }
            y += stepY
            row++
        }
        return placements
    }

    private companion object {
        private const val MAX_TILE_PLACEMENTS = 2500
    }
}

