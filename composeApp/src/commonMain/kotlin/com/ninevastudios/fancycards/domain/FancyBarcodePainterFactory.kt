package com.ninevastudios.fancycards.domain

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import qrgenerator.barcodepainter.BarcodeFormat
import qrgenerator.barcodepainter.BarcodePathGenerator
import qrgenerator.barcodepainter.PainterFactory
import qrgenerator.qrkitpainter.BufferedPainter

class FancyBarcodePainterFactory : PainterFactory {
    override fun createPainter(
        content: String,
        format: BarcodeFormat,
        brush: Brush,
        pathGenerator: BarcodePathGenerator
    ): Painter {
        return CustomBarcodePainter(
            format.generator.generate(content),
            brush,
            ::defaultBarcodePathGenerator
        )
    }

    private fun defaultBarcodePathGenerator(dimensions: Size, barcodeData: BooleanArray): Path {
        val path = Path()
        val width = dimensions.width / barcodeData.size
        barcodeData.forEachIndexed { index, bit ->
            if (bit) {
                path.addRect(
                    Rect(
                        left = index * width,
                        top = 0f,
                        right = (index + 1) * width,
                        bottom = dimensions.height
                    )
                )
            }
        }
        return path
    }
}

private class CustomBarcodePainter(
    private val barcodeData: BooleanArray,
    private val brush: Brush = SolidColor(Color.Black),
    private val pathGenerator: BarcodePathGenerator
) : BufferedPainter() {
    override fun DrawScope.bufferContent() {
        drawPath(
            path = pathGenerator(size, barcodeData),
            brush = brush
        )
    }

    override val intrinsicSize: Size
        get() = Size(
            width = 6f * barcodeData.size,
            height = 450f
        )
}
