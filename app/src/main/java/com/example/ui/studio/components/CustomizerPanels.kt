package com.example.ui.studio.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tablet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SampleScreens
import com.example.model.BackgroundStyle
import com.example.model.DeviceColor
import com.example.model.DeviceType
import com.example.model.FontChoice
import com.example.model.SampleAppScreen
import com.example.model.ScreenshotSlide
import com.example.model.StorePreset
import com.example.model.TextLayoutPosition
import com.example.model.TransformStyle
import com.example.ui.studio.StudioViewModel

@Composable
fun DeviceCustomizerPanel(
    slide: ScreenshotSlide,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Device Type Choice
        Text("Device Model Frame", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeviceType.values().forEach { device ->
                val selected = slide.deviceType == device
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateCurrentSlide { it.copy(deviceType = device) } },
                    label = { Text(device.label, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = when (device) {
                                DeviceType.IPHONE_PRO -> Icons.Default.PhoneIphone
                                DeviceType.TABLET_PRO -> Icons.Default.Tablet
                                else -> Icons.Default.Smartphone
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("device_chip_${device.name}")
                )
            }
        }

        // Frame Color Choice
        Text("Frame Material & Color", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DeviceColor.values().forEach { colorOption ->
                val isSelected = slide.deviceColor == colorOption
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colorOption.frameColor)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                        .clickable { viewModel.updateCurrentSlide { it.copy(deviceColor = colorOption) } }
                        .testTag("color_${colorOption.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 3D Angle & Perspective
        Text("3D Orientation & Perspective", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TransformStyle.values().forEach { transform ->
                val selected = slide.transformStyle == transform
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateCurrentSlide { it.copy(transformStyle = transform) } },
                    label = { Text(transform.label, fontSize = 12.sp) },
                    modifier = Modifier.testTag("transform_${transform.name}")
                )
            }
        }

        // Sliders: Scale & Y-Offset
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Device Scale", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(slide.deviceScale * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = slide.deviceScale,
                onValueChange = { viewModel.updateCurrentSlide { s -> s.copy(deviceScale = it) } },
                valueRange = 0.7f..1.3f,
                modifier = Modifier.testTag("slider_device_scale")
            )
        }

        // Toggles: Glare & Background Orbs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Screen Glass Reflection", fontSize = 14.sp)
            Switch(
                checked = slide.showDeviceGlare,
                onCheckedChange = { viewModel.updateCurrentSlide { s -> s.copy(showDeviceGlare = it) } },
                modifier = Modifier.testTag("switch_glare")
            )
        }
    }
}

@Composable
fun ScreenCustomizerPanel(
    slide: ScreenshotSlide,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.applyUserImageUri(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Image Import Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (slide.imageUri != null) "Custom Screenshot Loaded" else "Import Screenshot from Gallery",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Upload any high-res PNG or JPEG screenshot from your Android photo library to preview it instantly inside the 3D frame.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("button_import_image")
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (slide.imageUri != null) "Change Photo" else "Pick Image")
                    }

                    if (slide.imageUri != null) {
                        OutlinedButton(
                            onClick = { viewModel.removeUserImage() },
                            modifier = Modifier.testTag("button_remove_image")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Built-in Demo Presets
        Text("Or Choose Built-in App Presets", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        SampleScreens.ALL_SAMPLES.forEach { sample ->
            val isSelected = slide.sampleScreenKey == sample.key && slide.imageUri == null
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.applySampleTemplate(sample) }
                    .testTag("sample_${sample.key}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sample.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(sample.category, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun TextCustomizerPanel(
    slide: ScreenshotSlide,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Headline Field
        Text("Marketing Headline", fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = slide.headline,
            onValueChange = { viewModel.updateCurrentSlide { s -> s.copy(headline = it) } },
            label = { Text("Catchy Title (e.g. Track Daily Habits)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_headline")
        )

        // Slogan Quick Suggestions
        Text("Suggested High-Converting Headlines", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val suggestions = listOf(
                "Create Stunning Mockups",
                "10X Faster Workflows",
                "Track Every Single Rep",
                "Next-Gen AI Companion",
                "Instant Real-Time Sync",
                "Zero Gas Fees & Instant Swaps"
            )
            suggestions.forEach { slogan ->
                FilterChip(
                    selected = slide.headline == slogan,
                    onClick = { viewModel.updateCurrentSlide { s -> s.copy(headline = slogan) } },
                    label = { Text(slogan, fontSize = 11.sp) }
                )
            }
        }

        // Subtitle Field
        Text("Supporting Subtitle", fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = slide.subtitle,
            onValueChange = { viewModel.updateCurrentSlide { s -> s.copy(subtitle = it) } },
            label = { Text("Value proposition or key feature detail") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_subtitle")
        )

        // Marketing Badge Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show Marketing Badge", fontWeight = FontWeight.Bold)
            Switch(
                checked = slide.showBadge,
                onCheckedChange = { viewModel.updateCurrentSlide { s -> s.copy(showBadge = it) } },
                modifier = Modifier.testTag("switch_show_badge")
            )
        }

        if (slide.showBadge) {
            OutlinedTextField(
                value = slide.badgeText,
                onValueChange = { viewModel.updateCurrentSlide { s -> s.copy(badgeText = it) } },
                label = { Text("Badge Text (e.g. ★ 4.9 RATED • #1 PRODUCTIVITY)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_badge_text")
            )

            // Badge Color Presets
            Text("Badge Color Accent", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val badgeColors = listOf(
                    0xFF6366F1, 0xFF06B6D4, 0xFF10B981, 0xFFEC4899, 0xFFF59E0B, 0xFFEF4444
                )
                badgeColors.forEach { colorHex ->
                    val isSelected = slide.badgeColorHex == colorHex
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(colorHex))
                            .border(
                                width = if (isSelected) 2.5.dp else 0.dp,
                                color = Color.White,
                                shape = CircleShape
                            )
                            .clickable { viewModel.updateCurrentSlide { it.copy(badgeColorHex = colorHex) } }
                    )
                }
            }
        }

        // Font Style
        Text("Font Typography", fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FontChoice.values().forEach { font ->
                val selected = slide.fontChoice == font
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateCurrentSlide { it.copy(fontChoice = font) } },
                    label = { Text(font.label, fontSize = 12.sp) }
                )
            }
        }

        // Text Position
        Text("Layout Orientation", fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextLayoutPosition.values().forEach { pos ->
                val selected = slide.textPosition == pos
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateCurrentSlide { it.copy(textPosition = pos) } },
                    label = { Text(pos.label, fontSize = 12.sp) }
                )
            }
        }
    }
}

@Composable
fun BackgroundCustomizerPanel(
    slide: ScreenshotSlide,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Panoramic Toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Seamless Panoramic Deck", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Gradients connect and shift seamlessly across sequential slides.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = slide.totalPanoramicSlides > 1,
                    onCheckedChange = { viewModel.togglePanoramicMode() },
                    modifier = Modifier.testTag("switch_panoramic")
                )
            }
        }

        // Gradients Grid
        Text("Curated Studio Gradients", fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val bgStyles = BackgroundStyle.values().filter { it != BackgroundStyle.GRADIENT_CUSTOM }
            bgStyles.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { bg ->
                        val isSelected = slide.backgroundStyle == bg
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(bg.startColor), Color(bg.endColor))
                                    )
                                )
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.updateCurrentSlide { it.copy(backgroundStyle = bg) } }
                                .padding(10.dp)
                                .testTag("bg_${bg.name}"),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = bg.label,
                                color = if (bg.isLight) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Ambient Orbs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Atmospheric Glowing Glow Orbs", fontSize = 14.sp)
            Switch(
                checked = slide.showBackgroundOrbs,
                onCheckedChange = { viewModel.updateCurrentSlide { s -> s.copy(showBackgroundOrbs = it) } }
            )
        }
    }
}

@Composable
fun PresetsCustomizerPanel(
    slide: ScreenshotSlide,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("App Store & Social Format Dimensions", fontWeight = FontWeight.Bold)

        StorePreset.values().forEach { preset ->
            val isSelected = slide.storePreset == preset
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateCurrentSlide { it.copy(storePreset = preset) } }
                    .testTag("preset_${preset.name}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(preset.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${preset.width} × ${preset.height} px • ${preset.storeCategory}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { viewModel.applyPresetToAllSlides(slide.storePreset) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("button_apply_all_presets")
        ) {
            Text("Apply ${slide.storePreset.shortName} to All Slides")
        }
    }
}
