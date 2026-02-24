package com.example.watermark.ui.common

import android.graphics.Color
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.watermark.domain.model.WatermarkTemplate
import com.example.watermark.media.overlay.WatermarkLayoutCalculator
import kotlin.math.roundToInt

@Composable
fun WatermarkTemplatePreviewCard(
    template: WatermarkTemplate,
    layoutCalculator: WatermarkLayoutCalculator,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .border(1.dp, androidx.compose.ui.graphics.Color(0x22000000))
            .background(
                Brush.linearGradient(
                    listOf(
                        androidx.compose.ui.graphics.Color(0xFFE7F1FF),
                        androidx.compose.ui.graphics.Color(0xFFFFF3E6),
                    ),
                ),
            ),
    ) {
        WatermarkOverlayPreview(
            template = template,
            layoutCalculator = layoutCalculator,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun WatermarkOverlayPreview(
    template: WatermarkTemplate,
    layoutCalculator: WatermarkLayoutCalculator,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.roundToPx() }.coerceAtLeast(1)
        val heightPx = with(density) { maxHeight.roundToPx() }.coerceAtLeast(1)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.LEFT
                textSize = template.fontScaleRatio * minOf(widthPx, heightPx)
                val rgb = (template.textColorArgb and 0x00FFFFFF).toInt()
                color = Color.argb(255, Color.red(rgb), Color.green(rgb), Color.blue(rgb))
                alpha = (template.opacity.coerceIn(0f, 1f) * 255f).roundToInt()
            }
            val fm = paint.fontMetrics
            val textWidth = paint.measureText(template.text)
            val textHeight = fm.descent - fm.ascent
            val baselineOffset = -fm.ascent
            val placements = layoutCalculator.calculatePlacements(
                canvasWidth = widthPx,
                canvasHeight = heightPx,
                template = template,
                textWidth = textWidth,
                textHeight = textHeight,
            )
            val nativeCanvas = drawContext.canvas.nativeCanvas
            placements.forEach { placement ->
                if (placement.rotationDeg == 0f) {
                    nativeCanvas.drawText(
                        template.text,
                        placement.topLeftX,
                        placement.topLeftY + baselineOffset,
                        paint,
                    )
                } else {
                    nativeCanvas.save()
                    nativeCanvas.rotate(
                        placement.rotationDeg,
                        placement.topLeftX + textWidth / 2f,
                        placement.topLeftY + textHeight / 2f,
                    )
                    nativeCanvas.drawText(
                        template.text,
                        placement.topLeftX,
                        placement.topLeftY + baselineOffset,
                        paint,
                    )
                    nativeCanvas.restore()
                }
            }
        }
    }
}

