package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BadgePill(
    text: String,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    val icon = when {
        text.contains("★") || text.contains("4.9") || text.contains("5.0") -> Icons.Default.Star
        text.contains("🔥") || text.contains("HOT") -> Icons.Default.LocalFireDepartment
        text.contains("⚡") || text.contains("FAST") || text.contains("SPEED") -> Icons.Default.ElectricBolt
        text.contains("🔒") || text.contains("SECURE") || text.contains("PRIVACY") -> Icons.Default.Lock
        else -> Icons.Default.AutoAwesome
    }

    // Clean display text without raw leading symbols if we are rendering an icon
    val cleanText = text.replace("★", "").replace("🔥", "").replace("⚡", "").replace("🤖", "").replace("🔒", "").trim()

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        badgeColor.copy(alpha = 0.28f),
                        badgeColor.copy(alpha = 0.14f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.horizontalGradient(
                    listOf(
                        badgeColor.copy(alpha = 0.8f),
                        badgeColor.copy(alpha = 0.4f)
                    )
                ),
                shape
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = cleanText.ifBlank { text },
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }
    }
}
