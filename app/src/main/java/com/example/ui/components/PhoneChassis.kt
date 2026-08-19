package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.model.DeviceColor
import com.example.model.DeviceType
import com.example.model.ScreenshotSlide
import com.example.model.TransformStyle

@Composable
fun DeviceMockupContainer(
    slide: ScreenshotSlide,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transform = slide.transformStyle
    val deviceScale = slide.deviceScale * transform.scaleFactor
    val totalRotationZ = transform.rotationZ
    val totalRotationY = transform.rotationY

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset(y = (slide.deviceOffsetY + (transform.offsetYRatio * 150f)).dp),
        contentAlignment = Alignment.Center
    ) {
        // If DUAL_DEVICES, render angled secondary device in background
        if (transform == TransformStyle.DUAL_DEVICES) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = deviceScale * 0.88f
                        scaleY = deviceScale * 0.88f
                        rotationZ = 12f
                        rotationY = -10f
                        translationX = 70f
                        translationY = -40f
                        alpha = 0.75f
                        shadowElevation = slide.shadowElevation * 0.6f
                        cameraDistance = 12f * density
                    }
                    .width(260.dp)
                    .height(530.dp)
            ) {
                DeviceFrameWrapper(
                    deviceType = slide.deviceType,
                    deviceColor = slide.deviceColor,
                    showGlare = false,
                    content = content
                )
            }
        }

        // Primary Foreground Device
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = deviceScale
                    scaleY = deviceScale
                    rotationZ = totalRotationZ
                    rotationY = totalRotationY
                    shadowElevation = slide.shadowElevation
                    cameraDistance = 12f * density
                }
                .width(
                    when (slide.deviceType) {
                        DeviceType.TABLET_PRO -> 360.dp
                        else -> 280.dp
                    }
                )
                .height(
                    when (slide.deviceType) {
                        DeviceType.TABLET_PRO -> 490.dp
                        else -> 570.dp
                    }
                )
        ) {
            DeviceFrameWrapper(
                deviceType = slide.deviceType,
                deviceColor = slide.deviceColor,
                showGlare = slide.showDeviceGlare,
                content = content
            )
        }
    }
}

@Composable
fun DeviceFrameWrapper(
    deviceType: DeviceType,
    deviceColor: DeviceColor,
    showGlare: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    when (deviceType) {
        DeviceType.IPHONE_PRO -> IPhoneProFrame(
            deviceColor = deviceColor,
            showGlare = showGlare,
            modifier = modifier,
            content = content
        )
        DeviceType.PIXEL_PRO -> PixelProFrame(
            deviceColor = deviceColor,
            showGlare = showGlare,
            modifier = modifier,
            content = content
        )
        DeviceType.TABLET_PRO -> TabletProFrame(
            deviceColor = deviceColor,
            showGlare = showGlare,
            modifier = modifier,
            content = content
        )
        DeviceType.FRAMELESS_GLASS -> FramelessGlassFrame(
            showGlare = showGlare,
            modifier = modifier,
            content = content
        )
        DeviceType.MINIMAL_BORDER -> MinimalBorderFrame(
            deviceColor = deviceColor,
            modifier = modifier,
            content = content
        )
    }
}

@Composable
private fun IPhoneProFrame(
    deviceColor: DeviceColor,
    showGlare: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val outerShape = RoundedCornerShape(44.dp)
    val innerShape = RoundedCornerShape(38.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            // Outer Titanium Chassis with metallic bevel
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        deviceColor.frameColor,
                        deviceColor.accentColor.copy(alpha = 0.7f),
                        deviceColor.frameColor
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(400f, 800f)
                ),
                shape = outerShape
            )
            .border(
                width = 3.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        deviceColor.accentColor.copy(alpha = 0.9f),
                        deviceColor.frameColor.copy(alpha = 0.4f),
                        deviceColor.accentColor.copy(alpha = 0.8f)
                    )
                ),
                shape = outerShape
            )
            .padding(4.5.dp)
    ) {
        // Inner Black Bezel
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000), shape = innerShape)
                .padding(4.dp)
                .clip(innerShape)
        ) {
            // Screen Content
            content()

            // Dynamic Island
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 11.dp)
                    .width(82.dp)
                    .height(24.dp)
                    .background(Color(0xFF000000), shape = RoundedCornerShape(12.dp))
                    .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
            ) {
                // Front Camera Lens reflection
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(9.dp)
                        .background(Color(0xFF0F172A), shape = CircleShape)
                        .border(1.dp, Color(0xFF1E3A5F), CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(3.dp)
                            .background(Color(0xFF38BDF8).copy(alpha = 0.8f), shape = CircleShape)
                    )
                }
            }

            // Screen Glare Overlay
            if (showGlare) {
                ScreenGlareOverlay()
            }
        }
    }
}

@Composable
private fun PixelProFrame(
    deviceColor: DeviceColor,
    showGlare: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val outerShape = RoundedCornerShape(36.dp)
    val innerShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        deviceColor.frameColor,
                        deviceColor.accentColor.copy(alpha = 0.5f),
                        deviceColor.frameColor
                    )
                ),
                shape = outerShape
            )
            .border(2.5.dp, deviceColor.accentColor.copy(alpha = 0.6f), outerShape)
            .padding(4.dp)
    ) {
        // Inner Bezel
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF050505), shape = innerShape)
                .padding(3.dp)
                .clip(innerShape)
        ) {
            content()

            // Center Punch Hole Camera
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 12.dp)
                    .size(11.dp)
                    .background(Color.Black, shape = CircleShape)
                    .border(1.dp, Color(0xFF1E293B), CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(4.dp)
                        .background(Color(0xFF0369A1), shape = CircleShape)
                )
            }

            if (showGlare) {
                ScreenGlareOverlay()
            }
        }
    }
}

@Composable
private fun TabletProFrame(
    deviceColor: DeviceColor,
    showGlare: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val outerShape = RoundedCornerShape(26.dp)
    val innerShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(deviceColor.frameColor, shape = outerShape)
            .border(2.dp, deviceColor.accentColor.copy(alpha = 0.5f), outerShape)
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black, shape = innerShape)
                .padding(6.dp)
                .clip(innerShape)
        ) {
            content()

            // Top center tablet camera
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 2.dp)
                    .size(5.dp)
                    .background(Color(0xFF1E293B), shape = CircleShape)
            )

            if (showGlare) {
                ScreenGlareOverlay()
            }
        }
    }
}

@Composable
private fun FramelessGlassFrame(
    showGlare: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .shadow(24.dp, shape = shape, spotColor = Color(0x66000000))
            .border(
                1.5.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.5f),
                        Color.White.copy(alpha = 0.05f),
                        Color.White.copy(alpha = 0.3f)
                    )
                ),
                shape
            )
            .clip(shape)
    ) {
        content()
        if (showGlare) {
            ScreenGlareOverlay()
        }
    }
}

@Composable
private fun MinimalBorderFrame(
    deviceColor: DeviceColor,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .border(2.dp, deviceColor.accentColor, shape)
            .clip(shape)
    ) {
        content()
    }
}

@Composable
private fun ScreenGlareOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.03f),
                            Color.Transparent,
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.9f, size.height * 0.45f)
                    )
                )
            }
    )
}
