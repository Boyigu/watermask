package com.example.watermark.domain.validation

import com.example.watermark.domain.model.SelectedMedia

object VideoConstraintValidator {
    const val MAX_DURATION_MS = 10 * 60 * 1000L
    const val MAX_LONG_EDGE = 1920
    const val MAX_SHORT_EDGE = 1080

    fun validate(video: SelectedMedia.Video): String? {
        return validate(
            width = video.width,
            height = video.height,
            durationMs = video.durationMs,
        )
    }

    fun validate(width: Int, height: Int, durationMs: Long?): String? {
        val duration = durationMs ?: return "無法讀取影片長度"
        if (duration > MAX_DURATION_MS) return "影片長度超過 10 分鐘限制"
        val longEdge = maxOf(width, height)
        val shortEdge = minOf(width, height)
        if (longEdge > MAX_LONG_EDGE || shortEdge > MAX_SHORT_EDGE) return "影片解析度超過 1080p 限制"
        return null
    }
}
