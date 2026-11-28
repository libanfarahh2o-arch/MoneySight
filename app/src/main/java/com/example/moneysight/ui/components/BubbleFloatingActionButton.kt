package com.moneysight.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Custom 3D Bubble Floating Action Button.
 * Renders a glossy, radial gradient glass bubble with a top-left light reflection arc.
 */
@Composable
fun BubbleFloatingActionButton(
    onClick: () -> Unit,
    primaryColor: Color,
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
    fontSize: Float = 14f,
    size: Dp = 56.dp
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.Transparent,
        contentColor = textColor,
        shape = CircleShape,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 8.dp,
            pressedElevation = 12.dp
        ),
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.50f),
                            primaryColor.copy(alpha = 0.90f),
                            primaryColor
                        ),
                        center = Offset(40f, 40f),
                        radius = 110f
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Top-Left 3D Glossy Light Reflection Arc
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                val highlightPath = Path().apply {
                    addOval(
                        Rect(
                            left = w * 0.18f,
                            top = h * 0.12f,
                            right = w * 0.65f,
                            bottom = h * 0.38f
                        )
                    )
                }
                drawPath(
                    path = highlightPath,
                    color = Color.White.copy(alpha = 0.40f)
                )
            }

            Text(
                text = text,
                style = TextStyle(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize.sp,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}
