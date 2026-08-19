package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

enum class DeviceType(val label: String, val description: String) {
    IPHONE_PRO("iPhone 16 Pro", "Dynamic Island & Titanium Bezels"),
    PIXEL_PRO("Pixel 9 Pro", "Center Punch Hole & Metallic Frame"),
    TABLET_PRO("iPad Pro 13\"", "Slim Uniform Bezel Tablet"),
    FRAMELESS_GLASS("3D Glass Card", "Floating Frameless Perspective"),
    MINIMAL_BORDER("Minimalist", "Ultra-thin Clean Border")
}

enum class DeviceColor(val label: String, val hex: Long, val frameColor: Color, val accentColor: Color) {
    NATURAL_TITANIUM("Natural Titanium", 0xFF8A8B8F, Color(0xFF8A8B8F), Color(0xFFC4C5C8)),
    SPACE_BLACK("Space Black", 0xFF1C1D1F, Color(0xFF18181B), Color(0xFF3F3F46)),
    DEEP_TITANIUM("Deep Slate", 0xFF27272A, Color(0xFF27272A), Color(0xFF52525B)),
    SILVER_CHROME("Silver Chrome", 0xFFE2E8F0, Color(0xFFE2E8F0), Color(0xFFFFFFFF)),
    MIDNIGHT_BLUE("Midnight Blue", 0xFF1E293B, Color(0xFF1E293B), Color(0xFF38BDF8)),
    SUNSET_GOLD("Desert Gold", 0xFF78350F, Color(0xFF78350F), Color(0xFFFDE68A)),
    EMERALD_PINE("Emerald Pine", 0xFF064E3B, Color(0xFF064E3B), Color(0xFF6EE7B7))
}

enum class TransformStyle(
    val label: String,
    val rotationZ: Float,
    val rotationY: Float,
    val scaleFactor: Float,
    val offsetYRatio: Float,
    val hasSecondaryDevice: Boolean = false
) {
    CENTER_STRAIGHT("Centered", 0f, 0f, 1.0f, 0.05f),
    TILT_LEFT_3D("Tilt Left (-10°)", -10f, 8f, 0.95f, 0.08f),
    TILT_RIGHT_3D("Tilt Right (+10°)", 10f, -8f, 0.95f, 0.08f),
    FLOATING_BOTTOM("Bottom Peek", 0f, 0f, 1.08f, 0.22f),
    DUAL_DEVICES("Dual Overlap", -6f, 5f, 0.88f, 0.08f, true),
    ISOMETRIC_SKEW("Isometric 3D", -15f, 15f, 0.90f, 0.10f)
}

enum class BackgroundStyle(
    val label: String,
    val startColor: Long,
    val endColor: Long,
    val middleColor: Long? = null,
    val isLight: Boolean = false
) {
    GRADIENT_AURORA("Aurora Sunset", 0xFFFF5E62, 0xFFFF9966, 0xFFFF5E62),
    GRADIENT_COSMIC("Cosmic Indigo", 0xFF0F172A, 0xFF312E81, 0xFF06B6D4),
    GRADIENT_CYBER("Neon Cyber", 0xFF1E1B4B, 0xFF701A75, 0xFF4338CA),
    GRADIENT_EMERALD("Luxe Emerald", 0xFF022C22, 0xFF064E3B, 0xFF10B981),
    GRADIENT_SOLAR("Solar Glow", 0xFF451A03, 0xFF9A3412, 0xFFF59E0B),
    GRADIENT_PASTEL("Pastel Dream", 0xFFE0E7FF, 0xFFFCE7F3, 0xFFEDE9FE, isLight = true),
    GRADIENT_MINIMAL_STUDIO("Minimal Sand", 0xFFF8FAFC, 0xFFE2E8F0, 0xFFF1F5F9, isLight = true),
    GRADIENT_OBSIDIAN_DARK("Obsidian Matrix", 0xFF090A0F, 0xFF18181B, 0xFF27272A),
    GRADIENT_OCEAN("Deep Ocean", 0xFF082F49, 0xFF0E7490, 0xFF38BDF8),
    GRADIENT_CUSTOM("Custom", 0xFF6366F1, 0xFF06B6D4)
}

enum class StorePreset(
    val label: String,
    val shortName: String,
    val width: Int,
    val height: Int,
    val storeCategory: String
) {
    IOS_6_7("iPhone 6.7\" Display", "iOS 6.7\"", 1290, 2796, "Apple App Store"),
    IOS_6_5("iPhone 6.5\" Display", "iOS 6.5\"", 1242, 2688, "Apple App Store"),
    PLAY_STORE_PHONE("Google Play Phone", "Play Store", 1080, 2400, "Google Play"),
    IPAD_12_9("iPad 12.9\" Display", "iPad 13\"", 2048, 2732, "Apple App Store"),
    PROMO_BANNER("Feature Graphic", "Banner", 1200, 630, "Promo / Marketing"),
    STORY_POST("Social Story / Reel", "Story", 1080, 1920, "Social Media");

    val aspectRatio: Float get() = width.toFloat() / height.toFloat()
}

enum class FontChoice(val label: String, val fontFamily: FontFamily, val weight: FontWeight) {
    DISPLAY_BOLD("Bold Modern", FontFamily.SansSerif, FontWeight.ExtraBold),
    MODERN_CLEAN("Clean Sans", FontFamily.SansSerif, FontWeight.SemiBold),
    EDITORIAL_SERIF("Editorial Serif", FontFamily.Serif, FontWeight.Bold),
    CYBER_MONO("Cyber Mono", FontFamily.Monospace, FontWeight.Bold),
    ELEGANT_ROUNDED("Smooth Rounded", FontFamily.SansSerif, FontWeight.Medium)
}

enum class TextLayoutPosition(val label: String) {
    TEXT_TOP_DEVICE_BOTTOM("Headline on Top"),
    TEXT_BOTTOM_DEVICE_TOP("Headline at Bottom"),
    TEXT_FLOATING_HEADER("Compact Floating Header")
}

data class SampleAppScreen(
    val key: String,
    val title: String,
    val category: String,
    val defaultHeadline: String,
    val defaultSubtitle: String,
    val defaultBadge: String,
    val drawableResId: Int? = null,
    val accentColor: Color = Color(0xFF6366F1)
)

data class ScreenshotSlide(
    val id: String = java.util.UUID.randomUUID().toString(),
    val orderIndex: Int = 0,
    val headline: String = "Create Stunning Screenshots",
    val subtitle: String = "Wrap your app in 3D device frames & high-res gradients in seconds.",
    val badgeText: String = "★ 4.9 RATED",
    val showBadge: Boolean = true,
    val badgeColorHex: Long = 0xFF6366F1,
    val imageUri: String? = null, // Custom user gallery image URI
    val sampleScreenKey: String = "FITNESS", // Built-in sample screen key
    val deviceType: DeviceType = DeviceType.IPHONE_PRO,
    val deviceColor: DeviceColor = DeviceColor.NATURAL_TITANIUM,
    val transformStyle: TransformStyle = TransformStyle.CENTER_STRAIGHT,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.GRADIENT_COSMIC,
    val customGradientStart: Long = 0xFF4338CA,
    val customGradientEnd: Long = 0xFF06B6D4,
    val customGradientAngle: Float = 135f,
    val storePreset: StorePreset = StorePreset.IOS_6_7,
    val fontChoice: FontChoice = FontChoice.DISPLAY_BOLD,
    val textPosition: TextLayoutPosition = TextLayoutPosition.TEXT_TOP_DEVICE_BOTTOM,
    val textColorHex: Long = 0xFFFFFFFF,
    val deviceScale: Float = 0.98f,
    val deviceOffsetY: Float = 0f,
    val shadowElevation: Float = 24f,
    val showDeviceGlare: Boolean = true,
    val showBackgroundOrbs: Boolean = true,
    val panoramicIndex: Int = 0, // for continuous multi-slide panoramas
    val totalPanoramicSlides: Int = 3
)
