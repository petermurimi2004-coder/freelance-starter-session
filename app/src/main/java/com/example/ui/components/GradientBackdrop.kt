package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.model.BackgroundStyle
import com.example.model.ScreenshotSlide
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GradientBackdrop(
    slide: ScreenshotSlide,
    modifier: Modifier = Modifier
) {
    val bgStyle = slide.backgroundStyle
    val isPanoramic = slide.totalPanoramicSlides > 1
    val panRatio = if (isPanoramic) {
        slide.panoramicIndex.toFloat() / (slide.totalPanoramicSlides - 1).coerceAtLeast(1)
    } else {
        0.5f
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Calculate gradient brush based on style & panoramic position
            val brush = when (bgStyle) {
                BackgroundStyle.GRADIENT_CUSTOM -> {
                    val angleRad = Math.toRadians(slide.customGradientAngle.toDouble()).toFloat()
                    val startX = (width / 2f) - cos(angleRad) * (width / 2f)
                    val startY = (height / 2f) - sin(angleRad) * (height / 2f)
                    val endX = (width / 2f) + cos(angleRad) * (width / 2f)
                    val endY = (height / 2f) + sin(angleRad) * (height / 2f)
                    Brush.linearGradient(
                        colors = listOf(Color(slide.customGradientStart), Color(slide.customGradientEnd)),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY)
                    )
                }
                else -> {
                    // Panoramic adjusted start & end
                    val panOffsetX = (panRatio - 0.5f) * width * 1.4f
                    val colors = if (bgStyle.middleColor != null) {
                        listOf(Color(bgStyle.startColor), Color(bgStyle.middleColor), Color(bgStyle.endColor))
                    } else {
                        listOf(Color(bgStyle.startColor), Color(bgStyle.endColor))
                    }
                    Brush.linearGradient(
                        colors = colors,
                        start = Offset(-width * 0.2f + panOffsetX, 0f),
                        end = Offset(width * 1.2f + panOffsetX, height)
                    )
                }
            }

            drawRect(brush = brush)

            // Atmospheric Glowing Ambient Orbs
            if (slide.showBackgroundOrbs) {
                drawAtmosphericOrbs(slide, panRatio)
            }
        }
    }
}

private fun DrawScope.drawAtmosphericOrbs(slide: ScreenshotSlide, panRatio: Float) {
    val width = size.width
    val height = size.height

    // Top-Right Glowing Orb
    val orb1X = width * (0.85f - panRatio * 0.4f)
    val orb1Y = height * 0.18f
    val orb1Color = when (slide.backgroundStyle) {
        BackgroundStyle.GRADIENT_COSMIC -> Color(0xFF06B6D4)
        BackgroundStyle.GRADIENT_CYBER -> Color(0xFFEC4899)
        BackgroundStyle.GRADIENT_EMERALD -> Color(0xFF34D399)
        BackgroundStyle.GRADIENT_SOLAR -> Color(0xFFFBBF24)
        BackgroundStyle.GRADIENT_AURORA -> Color(0xFFFFD166)
        else -> Color.White
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(orb1Color.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(orb1X, orb1Y),
            radius = width * 0.65f
        ),
        center = Offset(orb1X, orb1Y),
        radius = width * 0.65f
    )

    // Bottom-Left Secondary Orb
    val orb2X = width * (0.15f + panRatio * 0.3f)
    val orb2Y = height * 0.82f
    val orb2Color = when (slide.backgroundStyle) {
        BackgroundStyle.GRADIENT_COSMIC -> Color(0xFF818CF8)
        BackgroundStyle.GRADIENT_CYBER -> Color(0xFF6366F1)
        BackgroundStyle.GRADIENT_EMERALD -> Color(0xFF059669)
        BackgroundStyle.GRADIENT_SOLAR -> Color(0xFFEA580C)
        BackgroundStyle.GRADIENT_AURORA -> Color(0xFFE11D48)
        else -> Color(0xFF6366F1)
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(orb2Color.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(orb2X, orb2Y),
            radius = width * 0.75f
        ),
        center = Offset(orb2X, orb2Y),
        radius = width * 0.75f
    )
}
