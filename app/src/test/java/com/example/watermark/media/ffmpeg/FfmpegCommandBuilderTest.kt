package com.example.watermark.media.ffmpeg

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FfmpegCommandBuilderTest {
    private val builder = FfmpegCommandBuilder()

    @Test
    fun `image command includes overlay and quality`() {
        val cmd = builder.buildImageOverlayCommand(
            sourceFile = File("/tmp/source.jpg"),
            overlayPngFile = File("/tmp/overlay.png"),
            outputFile = File("/tmp/out.jpg"),
        )
        assertTrue(cmd.contains("overlay=0:0"))
        assertTrue(cmd.contains("-q:v 2"))
        assertTrue(cmd.contains("-frames:v 1"))
    }

    @Test
    fun `video command includes codecs and yuv format`() {
        val cmd = builder.buildVideoOverlayCommand(
            sourceFile = File("/tmp/source.mp4"),
            overlayPngFile = File("/tmp/overlay.png"),
            outputFile = File("/tmp/out.mp4"),
        )
        assertTrue(cmd.contains("overlay=0:0,format=yuv420p"))
        assertTrue(cmd.contains("-c:v mpeg4"))
        assertTrue(cmd.contains("-c:a aac"))
    }
}
