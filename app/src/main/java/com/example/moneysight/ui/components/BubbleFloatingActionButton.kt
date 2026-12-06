package com.moneysight.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneysight.app.ui.theme.LocalMoneySightColors

/**
 * Custom 3D Smooth Glossy Glass Bubble Floating Action Button.
 * Renders a smooth 3D glass sphere with an Icon ON TOP and bold Title Text UNDERNEATH.
 * Fully adapts to Dark Mode with glowing pastel accent text & icons on dark 3D glass spheres.
 */
@Composable
fun BubbleFloatingActionButton(
    onClick: () -> Unit,
    primaryColor: Color,
    text: String,
    modifier: Modifier = Modifier,
    iconVector: ImageVector? = null,
    iconEmoji: String? = null,
    textColor: Color = primaryColor,
    solidBgColor: Color? = null,
    fontSize: Float = 12.5f,
    size: Dp = 56.dp
) {
    val isDark = LocalMoneySightColors.current.isDark

    val buttonTextColor = if (solidBgColor != null) {
        Color.White
    } else if (isDark) {
        when (text) {
            "SIM" -> Color(0xFFC4B5FD)      // Glowing pastel lavender
            "IF" -> Color(0xFF2DD4BF)       // Glowing pastel turquoise
            "STAMP", "ON" -> Color(0xFFFDBA74) // Glowing pastel amber
            "SUM" -> Color(0xFF2DD4BF)
            "GRAPH" -> Color(0xFFC4B5FD)
            else -> Color.White
        }
    } else {
        textColor
    }

    val buttonIconTint = if (solidBgColor != null) {
        Color.White
    } else if (isDark) {
        buttonTextColor
    } else {
        primaryColor
    }

    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.Transparent,
        contentColor = buttonTextColor,
        shape = CircleShape,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 6.dp,
            pressedElevation = 10.dp
        ),
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Smooth 3D Glass Bubble Sphere Canvas Drawing
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // 1. 3D Radial Sphere Background Fill
                val sphereBrush = if (solidBgColor != null) {
                    Brush.radialGradient(
                        colors = listOf(
                            solidBgColor.copy(alpha = 0.95f),
                            solidBgColor,
                            solidBgColor
                        ),
                        center = Offset(w * 0.35f, h * 0.30f),
                        radius = w * 0.85f
                    )
                } else if (isDark) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF334155),
                            Color(0xFF1E293B),
                            Color(0xFF0F172A)
                        ),
                        center = Offset(w * 0.35f, h * 0.30f),
                        radius = w * 0.85f
                    )
                } else {
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.98f),
                            Color(0xFFF8FAFC).copy(alpha = 0.92f),
                            Color(0xFFE2E8F0).copy(alpha = 0.85f)
                        ),
                        center = Offset(w * 0.35f, h * 0.30f),
                        radius = w * 0.85f
                    )
                }
                drawCircle(brush = sphereBrush)

                // 2. Curved Crescent Glass Reflection Highlight (Top-Left Edge Sheen)
                val strokeHighlight = 3.dp.toPx()
                val offsetH = strokeHighlight / 2f
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.50f else 0.90f),
                            Color.White.copy(alpha = if (isDark) 0.15f else 0.30f),
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.6f, h * 0.6f)
                    ),
                    startAngle = 170f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(offsetH, offsetH),
                    size = androidx.compose.ui.geometry.Size(w - strokeHighlight, h - strokeHighlight),
                    style = Stroke(width = strokeHighlight, cap = StrokeCap.Round)
                )

                // 3. Bottom Glass Refraction Glow
                val strokeRefract = 2.dp.toPx()
                drawArc(
                    color = if (solidBgColor != null) Color.White.copy(alpha = 0.35f) else buttonTextColor.copy(alpha = 0.25f),
                    startAngle = 10f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(strokeRefract, strokeRefract),
                    size = androidx.compose.ui.geometry.Size(w - strokeRefract * 2, h - strokeRefract * 2),
                    style = Stroke(width = strokeRefract, cap = StrokeCap.Round)
                )

                // 4. Smooth Glass Rim Outline Ring
                val strokeRim = 1.2.dp.toPx()
                val rimBrush = if (solidBgColor != null) {
                    Brush.sweepGradient(listOf(Color.White.copy(alpha = 0.8f), solidBgColor, Color.White.copy(alpha = 0.8f)))
                } else if (isDark) {
                    Brush.sweepGradient(listOf(Color(0xFF64748B), buttonTextColor, Color(0xFF64748B)))
                } else {
                    Brush.sweepGradient(listOf(Color.White, primaryColor.copy(alpha = 0.45f), Color.White))
                }
                drawCircle(
                    brush = rimBrush,
                    radius = (w / 2f) - (strokeRim / 2f),
                    style = Stroke(width = strokeRim)
                )
            }

            // Vertical Column: Icon ON TOP, Text UNDERNEATH!
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (iconVector != null) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = buttonIconTint,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (iconEmoji != null) {
                    Text(
                        text = iconEmoji,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(1.dp))

                Text(
                    text = text,
                    style = TextStyle(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = fontSize.sp,
                        color = buttonTextColor,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
    }
}
