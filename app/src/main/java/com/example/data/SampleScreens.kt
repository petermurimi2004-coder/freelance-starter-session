package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.SampleAppScreen

object SampleScreens {
    val FITNESS = SampleAppScreen(
        key = "FITNESS",
        title = "PulseFit Pro",
        category = "Health & Fitness",
        defaultHeadline = "Crush Daily Fitness Goals",
        defaultSubtitle = "Track heart rate, active calorie burn & workout recovery with precision.",
        defaultBadge = "★ 4.9 RATING • #1 FITNESS",
        drawableResId = R.drawable.img_sample_fitness,
        accentColor = Color(0xFF10B981)
    )

    val CRYPTO = SampleAppScreen(
        key = "CRYPTO",
        title = "Aura DeFi & Crypto",
        category = "Finance & Crypto",
        defaultHeadline = "Trade & Track Crypto Live",
        defaultSubtitle = "Real-time charts, zero gas fees & instant non-custodial swaps.",
        defaultBadge = "⚡ ZERO FEES • 500+ ASSETS",
        drawableResId = R.drawable.img_sample_crypto,
        accentColor = Color(0xFF06B6D4)
    )

    val AI_CHAT = SampleAppScreen(
        key = "AI_CHAT",
        title = "Orbit AI Assistant",
        category = "Productivity & AI",
        defaultHeadline = "Supercharge Your Thinking",
        defaultSubtitle = "Instant intelligent answers, code drafting & multi-modal creative workflows.",
        defaultBadge = "🤖 AI POWERED • GEMINI 2.0",
        drawableResId = R.drawable.img_sample_aichat,
        accentColor = Color(0xFF818CF8)
    )

    val ECOMMERCE = SampleAppScreen(
        key = "ECOMMERCE",
        title = "Velvet Luxe Fashion",
        category = "Shopping & Fashion",
        defaultHeadline = "Curated Designer Drops",
        defaultSubtitle = "Discover limited edition luxury apparel with seamless 1-tap checkout.",
        defaultBadge = "🔥 30% OFF FIRST ORDER",
        drawableResId = null,
        accentColor = Color(0xFFEC4899)
    )

    val MUSIC = SampleAppScreen(
        key = "MUSIC",
        title = "SoundWave Hi-Res",
        category = "Music & Audio",
        defaultHeadline = "Studio Master Audio",
        defaultSubtitle = "Lossless streaming, spatial 3D audio & synchronized lyrics.",
        defaultBadge = "🎧 LOSSLESS 24-BIT FLAC",
        drawableResId = null,
        accentColor = Color(0xFFF59E0B)
    )

    val TASK_FLOW = SampleAppScreen(
        key = "TASK_FLOW",
        title = "Zenith Workflow",
        category = "Business & Tasks",
        defaultHeadline = "Focus, Plan & Achieve More",
        defaultSubtitle = "Smart kanban sprints, calendar sync & automated habit streaks.",
        defaultBadge = "🚀 10X TEAM VELOCITY",
        drawableResId = null,
        accentColor = Color(0xFF6366F1)
    )

    val ALL_SAMPLES = listOf(FITNESS, CRYPTO, AI_CHAT, ECOMMERCE, MUSIC, TASK_FLOW)

    fun getByKey(key: String): SampleAppScreen {
        return ALL_SAMPLES.firstOrNull { it.key == key } ?: FITNESS
    }
}
