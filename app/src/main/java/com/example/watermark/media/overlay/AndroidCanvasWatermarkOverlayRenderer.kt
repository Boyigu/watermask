package com.example.watermark.media.overlay

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.watermark.domain.model.RenderWatermarkOverlayRequest
import com.example.watermark.domain.service.WatermarkOverlayRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

class AndroidCanvasWatermarkOverlayRenderer(
    private val layoutCalculator: WatermarkLayoutCalculator,
) : WatermarkOverlayRenderer {
    override suspend fun renderToPngFile(
        request: RenderWatermarkOverlayRequest,
        outputFile: File,
    ): File = withContext(Dispatchers.Default) {
        val bitmap = Bitmap.createBitmap(request.width, request.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isDither = true
            style = Paint.Style.FILL
            textAlign = Paint.Align.LEFT
        }
        val rgb = (request.template.textColorArgb and 0x00FFFFFF).toInt()
        paint.color = Color.argb(255, Color.red(rgb), Color.green(rgb), Color.blue(rgb))
        paint.alpha = (request.template.opacity.coerceIn(0f, 1f) * 255f).roundToInt()
        paint.textSize = request.template.fontScaleRatio * minOf(request.width, request.height)

        val fontMetrics = paint.fontMetrics
        val textWidth = paint.measureText(request.template.text)
        val textHeight = fontMetrics.descent - fontMetrics.ascent
        val baselineOffset = -fontMetrics.ascent

        val placements = layoutCalculator.calculatePlacements(
            canvasWidth = request.width,
            canvasHeight = request.height,
            template = request.template,
            textWidth = textWidth,
            textHeight = textHeight,
        )

        placements.forEach { placement ->
            if (placement.rotationDeg == 0f) {
                canvas.drawText(
                    request.template.text,
                    placement.topLeftX,
                    placement.topLeftY + baselineOffset,
                    paint,
                )
            } else {
                canvas.save()
                val pivotX = placement.topLeftX + textWidth / 2f
                val pivotY = placement.topLeftY + textHeight / 2f
                canvas.rotate(placement.rotationDeg, pivotX, pivotY)
                canvas.drawText(
                    request.template.text,
                    placement.topLeftX,
                    placement.topLeftY + baselineOffset,
                    paint,
                )
                canvas.restore()
            }
        }

        outputFile.parentFile?.mkdirs()
        outputFile.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        outputFile
    }
}

