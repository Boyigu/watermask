package com.example.watermark.ui.common

data class ColorPreset(
    val label: String,
    val rgb: Long,
)

object ColorPresets {
    val items: List<ColorPreset> = listOf(
        ColorPreset("白色", 0x00FFFFFF),
        ColorPreset("黑色", 0x00000000),
        ColorPreset("紅色", 0x00FF3B30),
        ColorPreset("綠色", 0x0034C759),
        ColorPreset("藍色", 0x000A84FF),
        ColorPreset("黃色", 0x00FFD60A),
    )
}

