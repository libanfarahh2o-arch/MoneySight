package com.moneysight.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Background Watermark pattern drawing repeated diagonal text "SECONDARY"
 * across the light yellowish / cream background when in Secondary Mode.
 */
@Composable
fun SecondaryWatermarkBackground(
    modifier: Modifier = Modifier,
    isDark: Boolean = false
) {
    val watermarkColor = if (isDark) {
        Color(0xFFF59E0B).copy(alpha = 0.08f)
    } else {
        Color(0xFFD97706).copy(alpha = 0.12f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val textPaint = android.graphics.Paint().apply {
            color = watermarkColor.toArgb()
            textSize = 13.sp.toPx()
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            letterSpacing = 0.12f
        }

        val stepX = 150.dp.toPx()
        val stepY = 110.dp.toPx()

        withTransform({
            rotate(degrees = -25f, pivot = Offset(size.width / 2f, size.height / 2f))
        }) {
            var y = -size.height
            while (y < size.height * 2.5f) {
                var x = -size.width
                while (x < size.width * 2.5f) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "SECONDARY",
                        x,
                        y,
                        textPaint
                    )
                    x += stepX
                }
                y += stepY
            }
        }
    }
}
