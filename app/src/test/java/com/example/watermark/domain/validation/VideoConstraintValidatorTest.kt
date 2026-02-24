package com.example.watermark.domain.validation

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class VideoConstraintValidatorTest {
    @Test
    fun `duration over limit fails`() {
        val result = VideoConstraintValidator.validate(
            width = 1920,
            height = 1080,
            durationMs = VideoConstraintValidator.MAX_DURATION_MS + 1,
        )
        assertNotNull(result)
    }

    @Test
    fun `resolution over limit fails`() {
        val result = VideoConstraintValidator.validate(
            width = 2560,
            height = 1440,
            durationMs = 30_000,
        )
        assertNotNull(result)
    }

    @Test
    fun `boundary values pass`() {
        val result = VideoConstraintValidator.validate(
            width = 1920,
            height = 1080,
            durationMs = VideoConstraintValidator.MAX_DURATION_MS,
        )
        assertNull(result)
    }
}

