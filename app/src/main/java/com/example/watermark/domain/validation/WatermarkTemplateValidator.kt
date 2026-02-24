package com.example.watermark.domain.validation

import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.model.WatermarkTemplate

object WatermarkTemplateValidator {
    private const val MIN_OPACITY = 0.05f
    private const val MAX_OPACITY = 1f

    fun validateName(name: String): String? = when {
        name.isBlank() -> "模板名稱不可空白"
        name.length > 30 -> "模板名稱最多 30 字"
        else -> null
    }

    fun validateText(text: String): String? = when {
        text.isBlank() -> "浮水印文字不可空白"
        text.length > 40 -> "浮水印文字最多 40 字"
        else -> null
    }

    fun validateTemplate(template: WatermarkTemplate): List<String> {
        val errors = buildList {
            validateName(template.name)?.let(::add)
            validateText(template.text)?.let(::add)
            if (template.opacity !in MIN_OPACITY..MAX_OPACITY) {
                add("透明度需介於 0.05 到 1.0")
            }
            if (template.fontScaleRatio !in 0.02f..0.12f) {
                add("文字大小比例需介於 0.02 到 0.12")
            }
            if (template.marginRatioX !in 0f..0.3f || template.marginRatioY !in 0f..0.3f) {
                add("邊距比例超出範圍")
            }
            if (template.mode == WatermarkMode.CORNER && template.corner == null) {
                add("角落模式需要指定位置")
            }
            if (template.tileSpacingRatioX !in 0.01f..1f || template.tileSpacingRatioY !in 0.01f..1f) {
                add("平鋪間距比例超出範圍")
            }
        }
        return errors
    }
}

