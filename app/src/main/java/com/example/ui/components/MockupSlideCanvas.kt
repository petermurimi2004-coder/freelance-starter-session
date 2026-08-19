package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ScreenshotSlide
import com.example.model.TextLayoutPosition

@Composable
fun MockupSlideCanvas(
    slide: ScreenshotSlide,
    modifier: Modifier = Modifier,
    isExportMode: Boolean = false
) {
    val aspectRatio = slide.storePreset.aspectRatio
    val cornerRadius = if (isExportMode) 0.dp else 24.dp

    Box(
        modifier = modifier
            .then(
                if (!isExportMode) {
                    Modifier.shadow(16.dp, RoundedCornerShape(cornerRadius), spotColor = Color(0x66000000))
                } else {
                    Modifier
                }
            )
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // 1. Background Layer (Gradients & Atmospheric Orbs)
        GradientBackdrop(slide = slide)

        // 2. Main Content Layout
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTopText = slide.textPosition == TextLayoutPosition.TEXT_TOP_DEVICE_BOTTOM ||
                    slide.textPosition == TextLayoutPosition.TEXT_FLOATING_HEADER

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (isTopText) {
                    // Header Marketing Copy
                    MarketingTextHeader(slide = slide)
                    Spacer(modifier = Modifier.height(10.dp))
                    // Device Mockup Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        DeviceMockupContainer(slide = slide) {
                            MockScreenContent(slide = slide)
                        }
                    }
                } else {
                    // Device Mockup Container at Top
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        DeviceMockupContainer(slide = slide) {
                            MockScreenContent(slide = slide)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    // Headline at Bottom
                    MarketingTextHeader(slide = slide)
                }
            }
        }
    }
}

@Composable
private fun MarketingTextHeader(
    slide: ScreenshotSlide,
    modifier: Modifier = Modifier
) {
    val textColor = Color(slide.textColorHex)
    val subtextColor = if (slide.backgroundStyle.isLight) Color(0xFF475569) else Color(0xFFCBD5E1)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Optional Pill Badge
        if (slide.showBadge && slide.badgeText.isNotBlank()) {
            BadgePill(
                text = slide.badgeText,
                badgeColor = Color(slide.badgeColorHex)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Headline
        Text(
            text = slide.headline,
            color = textColor,
            fontSize = 24.sp,
            fontFamily = slide.fontChoice.fontFamily,
            fontWeight = slide.fontChoice.weight,
            textAlign = TextAlign.Center,
            lineHeight = 29.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        // Subtitle
        if (slide.subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = slide.subtitle,
                color = subtextColor,
                fontSize = 13.sp,
                fontFamily = slide.fontChoice.fontFamily,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
