package com.example.watermark.media.overlay

import com.example.watermark.domain.model.WatermarkCorner
import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.model.WatermarkTemplate
import org.junit.Assert.assertTrue
import org.junit.Test

class WatermarkLayoutCalculatorTest {
    private val calculator = WatermarkLayoutCalculator()

    @Test
    fun `bottom end corner stays within bounds`() {
        val placements = calculator.calculatePlacements(
            canvasWidth = 1080,
            canvasHeight = 1920,
            template = template(mode = WatermarkMode.CORNER, corner = WatermarkCorner.BOTTOM_END),
            textWidth = 200f,
            textHeight = 60f,
        )
        val p = placements.single()
        assertTrue(p.topLeftX >= 0f)
        assertTrue(p.topLeftY >= 0f)
        assertTrue(p.topLeftX + 200f <= 1080f)
        assertTrue(p.topLeftY + 60f <= 1920f)
    }

    @Test
    fun `tile mode produces multiple placements`() {
        val placements = calculator.calculatePlacements(
            canvasWidth = 1080,
            canvasHeight = 1920,
            template = template(mode = WatermarkMode.TILE, corner = null),
            textWidth = 220f,
            textHeight = 60f,
        )
        assertTrue(placements.size > 4)
    }

    private fun template(mode: WatermarkMode, corner: WatermarkCorner?) = WatermarkTemplate(
        id = 1L,
        name = "t",
        text = "SCOTT",
        mode = mode,
        corner = corner,
        textColorArgb = 0x00FFFFFF,
        opacity = 0.2f,
        fontScaleRatio = 0.04f,
        marginRatioX = 0.03f,
        marginRatioY = 0.03f,
        tileRotationDeg = -25f,
        tileSpacingRatioX = 0.12f,
        tileSpacingRatioY = 0.12f,
        createdAtEpochMs = 0,
        updatedAtEpochMs = 0,
    )
}

