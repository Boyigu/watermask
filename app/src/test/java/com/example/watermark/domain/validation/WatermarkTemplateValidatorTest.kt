package com.example.watermark.domain.validation

import com.example.watermark.domain.model.WatermarkCorner
import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.model.WatermarkTemplate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WatermarkTemplateValidatorTest {
    @Test
    fun `blank text is invalid`() {
        assertNotNull(WatermarkTemplateValidator.validateText(" "))
    }

    @Test
    fun `too long text is invalid`() {
        assertNotNull(WatermarkTemplateValidator.validateText("a".repeat(41)))
    }

    @Test
    fun `valid template passes`() {
        val template = sampleTemplate()
        assertFalse(WatermarkTemplateValidator.validateTemplate(template).isNotEmpty())
        assertNull(WatermarkTemplateValidator.validateName(template.name))
        assertNull(WatermarkTemplateValidator.validateText(template.text))
    }

    private fun sampleTemplate() = WatermarkTemplate(
        id = 1L,
        name = "SCOTT 右下角",
        text = "SCOTT",
        mode = WatermarkMode.CORNER,
        corner = WatermarkCorner.BOTTOM_END,
        textColorArgb = 0x00FFFFFF,
        opacity = 0.2f,
        fontScaleRatio = 0.04f,
        marginRatioX = 0.02f,
        marginRatioY = 0.02f,
        tileRotationDeg = -25f,
        tileSpacingRatioX = 0.1f,
        tileSpacingRatioY = 0.1f,
        createdAtEpochMs = 0L,
        updatedAtEpochMs = 0L,
    )
}

