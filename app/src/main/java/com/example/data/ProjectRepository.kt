package com.example.data

import com.example.data.db.ProjectDao
import com.example.data.db.ProjectEntity
import com.example.model.BackgroundStyle
import com.example.model.DeviceColor
import com.example.model.DeviceType
import com.example.model.FontChoice
import com.example.model.ScreenshotSlide
import com.example.model.StorePreset
import com.example.model.TextLayoutPosition
import com.example.model.TransformStyle
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class ProjectRepository(private val projectDao: ProjectDao) {

    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    suspend fun getProjectById(id: String): ProjectEntity? = projectDao.getProjectById(id)

    suspend fun saveProject(project: ProjectEntity) {
        projectDao.insertProject(project)
    }

    suspend fun deleteProject(id: String) {
        projectDao.deleteProjectById(id)
    }

    suspend fun seedInitialProjectsIfNeeded() {
        if (projectDao.getProjectCount() == 0) {
            val defaultProjects = createDefaultProjects()
            for (p in defaultProjects) {
                projectDao.insertProject(p)
            }
        }
    }

    companion object {
        fun serializeSlides(slides: List<ScreenshotSlide>): String {
            val array = JSONArray()
            for (slide in slides) {
                val obj = JSONObject().apply {
                    put("id", slide.id)
                    put("orderIndex", slide.orderIndex)
                    put("headline", slide.headline)
                    put("subtitle", slide.subtitle)
                    put("badgeText", slide.badgeText)
                    put("showBadge", slide.showBadge)
                    put("badgeColorHex", slide.badgeColorHex)
                    put("imageUri", slide.imageUri ?: "")
                    put("sampleScreenKey", slide.sampleScreenKey)
                    put("deviceType", slide.deviceType.name)
                    put("deviceColor", slide.deviceColor.name)
                    put("transformStyle", slide.transformStyle.name)
                    put("backgroundStyle", slide.backgroundStyle.name)
                    put("customGradientStart", slide.customGradientStart)
                    put("customGradientEnd", slide.customGradientEnd)
                    put("customGradientAngle", slide.customGradientAngle.toDouble())
                    put("storePreset", slide.storePreset.name)
                    put("fontChoice", slide.fontChoice.name)
                    put("textPosition", slide.textPosition.name)
                    put("textColorHex", slide.textColorHex)
                    put("deviceScale", slide.deviceScale.toDouble())
                    put("deviceOffsetY", slide.deviceOffsetY.toDouble())
                    put("shadowElevation", slide.shadowElevation.toDouble())
                    put("showDeviceGlare", slide.showDeviceGlare)
                    put("showBackgroundOrbs", slide.showBackgroundOrbs)
                    put("panoramicIndex", slide.panoramicIndex)
                    put("totalPanoramicSlides", slide.totalPanoramicSlides)
                }
                array.put(obj)
            }
            return array.toString()
        }

        fun deserializeSlides(jsonStr: String): List<ScreenshotSlide> {
            if (jsonStr.isBlank()) return listOf(createDefaultSlide())
            return try {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<ScreenshotSlide>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ScreenshotSlide(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            orderIndex = obj.optInt("orderIndex", i),
                            headline = obj.optString("headline", "Next-Gen Mobile App"),
                            subtitle = obj.optString("subtitle", "Engineered for speed & delightful experience."),
                            badgeText = obj.optString("badgeText", "★ 4.9 RATING"),
                            showBadge = obj.optBoolean("showBadge", true),
                            badgeColorHex = obj.optLong("badgeColorHex", 0xFF6366F1),
                            imageUri = obj.optString("imageUri").takeIf { it.isNotBlank() },
                            sampleScreenKey = obj.optString("sampleScreenKey", "FITNESS"),
                            deviceType = runCatching { DeviceType.valueOf(obj.optString("deviceType")) }.getOrDefault(DeviceType.IPHONE_PRO),
                            deviceColor = runCatching { DeviceColor.valueOf(obj.optString("deviceColor")) }.getOrDefault(DeviceColor.NATURAL_TITANIUM),
                            transformStyle = runCatching { TransformStyle.valueOf(obj.optString("transformStyle")) }.getOrDefault(TransformStyle.CENTER_STRAIGHT),
                            backgroundStyle = runCatching { BackgroundStyle.valueOf(obj.optString("backgroundStyle")) }.getOrDefault(BackgroundStyle.GRADIENT_COSMIC),
                            customGradientStart = obj.optLong("customGradientStart", 0xFF4338CA),
                            customGradientEnd = obj.optLong("customGradientEnd", 0xFF06B6D4),
                            customGradientAngle = obj.optDouble("customGradientAngle", 135.0).toFloat(),
                            storePreset = runCatching { StorePreset.valueOf(obj.optString("storePreset")) }.getOrDefault(StorePreset.IOS_6_7),
                            fontChoice = runCatching { FontChoice.valueOf(obj.optString("fontChoice")) }.getOrDefault(FontChoice.DISPLAY_BOLD),
                            textPosition = runCatching { TextLayoutPosition.valueOf(obj.optString("textPosition")) }.getOrDefault(TextLayoutPosition.TEXT_TOP_DEVICE_BOTTOM),
                            textColorHex = obj.optLong("textColorHex", 0xFFFFFFFF),
                            deviceScale = obj.optDouble("deviceScale", 0.98).toFloat(),
                            deviceOffsetY = obj.optDouble("deviceOffsetY", 0.0).toFloat(),
                            shadowElevation = obj.optDouble("shadowElevation", 24.0).toFloat(),
                            showDeviceGlare = obj.optBoolean("showDeviceGlare", true),
                            showBackgroundOrbs = obj.optBoolean("showBackgroundOrbs", true),
                            panoramicIndex = obj.optInt("panoramicIndex", i),
                            totalPanoramicSlides = obj.optInt("totalPanoramicSlides", array.length())
                        )
                    )
                }
                if (list.isEmpty()) listOf(createDefaultSlide()) else list
            } catch (e: Exception) {
                listOf(createDefaultSlide())
            }
        }

        fun createDefaultSlide(
            headline: String = "Design Like Magic",
            subtitle: String = "App Store & Play Store screenshots generated in seconds.",
            badge: String = "⚡ ULTRA HD EXPORT",
            sampleKey: String = "AI_CHAT",
            bgStyle: BackgroundStyle = BackgroundStyle.GRADIENT_COSMIC,
            transform: TransformStyle = TransformStyle.CENTER_STRAIGHT,
            index: Int = 0,
            total: Int = 3
        ): ScreenshotSlide {
            return ScreenshotSlide(
                headline = headline,
                subtitle = subtitle,
                badgeText = badge,
                sampleScreenKey = sampleKey,
                backgroundStyle = bgStyle,
                transformStyle = transform,
                panoramicIndex = index,
                totalPanoramicSlides = total
            )
        }

        private fun createDefaultProjects(): List<ProjectEntity> {
            val fitnessSlides = listOf(
                ScreenshotSlide(
                    orderIndex = 0,
                    headline = "Track Every Calorie & Rep",
                    subtitle = "Real-time biometrics with intelligent heart rate analysis.",
                    badgeText = "★ 4.9 RATING • #1 FITNESS",
                    badgeColorHex = 0xFF10B981,
                    sampleScreenKey = "FITNESS",
                    backgroundStyle = BackgroundStyle.GRADIENT_EMERALD,
                    transformStyle = TransformStyle.CENTER_STRAIGHT,
                    panoramicIndex = 0,
                    totalPanoramicSlides = 3
                ),
                ScreenshotSlide(
                    orderIndex = 1,
                    headline = "Close Your Daily Rings",
                    subtitle = "Gamified active streak challenges and personalized workouts.",
                    badgeText = "🔥 100K+ ACTIVE ATHLETES",
                    badgeColorHex = 0xFFF59E0B,
                    sampleScreenKey = "FITNESS",
                    backgroundStyle = BackgroundStyle.GRADIENT_EMERALD,
                    transformStyle = TransformStyle.TILT_LEFT_3D,
                    panoramicIndex = 1,
                    totalPanoramicSlides = 3
                ),
                ScreenshotSlide(
                    orderIndex = 2,
                    headline = "Detailed Sleep & Recovery",
                    subtitle = "Wake up energized with adaptive circadian rhythm insights.",
                    badgeText = "⚡ SMART SYNC WITH WATCH",
                    badgeColorHex = 0xFF06B6D4,
                    sampleScreenKey = "FITNESS",
                    backgroundStyle = BackgroundStyle.GRADIENT_EMERALD,
                    transformStyle = TransformStyle.FLOATING_BOTTOM,
                    panoramicIndex = 2,
                    totalPanoramicSlides = 3
                )
            )

            val aiSlides = listOf(
                ScreenshotSlide(
                    orderIndex = 0,
                    headline = "Think Faster with Orbit AI",
                    subtitle = "Supercharged multi-modal companion for daily productivity.",
                    badgeText = "🤖 AI POWERED • GEMINI 2.0",
                    badgeColorHex = 0xFF818CF8,
                    sampleScreenKey = "AI_CHAT",
                    backgroundStyle = BackgroundStyle.GRADIENT_COSMIC,
                    transformStyle = TransformStyle.CENTER_STRAIGHT,
                    panoramicIndex = 0,
                    totalPanoramicSlides = 3
                ),
                ScreenshotSlide(
                    orderIndex = 1,
                    headline = "Instant Voice & Vision",
                    subtitle = "Speak naturally or snap photos for immediate insights.",
                    badgeText = "⚡ REAL-TIME LATENCY <200MS",
                    badgeColorHex = 0xFF22D3EE,
                    sampleScreenKey = "AI_CHAT",
                    backgroundStyle = BackgroundStyle.GRADIENT_COSMIC,
                    transformStyle = TransformStyle.TILT_RIGHT_3D,
                    panoramicIndex = 1,
                    totalPanoramicSlides = 3
                ),
                ScreenshotSlide(
                    orderIndex = 2,
                    headline = "100+ Pro Prompt Templates",
                    subtitle = "Code generation, creative writing, and research summaries.",
                    badgeText = "💎 PRO ACCESS INCLUDED",
                    badgeColorHex = 0xFFEC4899,
                    sampleScreenKey = "AI_CHAT",
                    backgroundStyle = BackgroundStyle.GRADIENT_COSMIC,
                    transformStyle = TransformStyle.DUAL_DEVICES,
                    panoramicIndex = 2,
                    totalPanoramicSlides = 3
                )
            )

            val cryptoSlides = listOf(
                ScreenshotSlide(
                    orderIndex = 0,
                    headline = "Next-Gen Crypto & DeFi",
                    subtitle = "Live candlestick charts, automated alerts & gasless swaps.",
                    badgeText = "🔒 AUDITED & NON-CUSTODIAL",
                    badgeColorHex = 0xFF06B6D4,
                    sampleScreenKey = "CRYPTO",
                    backgroundStyle = BackgroundStyle.GRADIENT_CYBER,
                    transformStyle = TransformStyle.CENTER_STRAIGHT,
                    panoramicIndex = 0,
                    totalPanoramicSlides = 3
                ),
                ScreenshotSlide(
                    orderIndex = 1,
                    headline = "500+ Assets in One Portfolio",
                    subtitle = "Track spot balances, staking yield, and NFTs across 12 chains.",
                    badgeText = "⚡ 0.0% TRADING FEES",
                    badgeColorHex = 0xFFF59E0B,
                    sampleScreenKey = "CRYPTO",
                    backgroundStyle = BackgroundStyle.GRADIENT_CYBER,
                    transformStyle = TransformStyle.TILT_LEFT_3D,
                    panoramicIndex = 1,
                    totalPanoramicSlides = 3
                )
            )

            return listOf(
                ProjectEntity(
                    id = "proj_orbit_ai",
                    name = "Orbit AI Assistant",
                    description = "3-Slide App Store Showcase Pack with Cosmic Indigo Theme",
                    category = "Productivity & AI",
                    slideCount = aiSlides.size,
                    slidesJson = serializeSlides(aiSlides)
                ),
                ProjectEntity(
                    id = "proj_pulsefit",
                    name = "PulseFit Pro Launch",
                    description = "Fitness & Workout Mockup Deck with Emerald Gradients",
                    category = "Health & Fitness",
                    slideCount = fitnessSlides.size,
                    slidesJson = serializeSlides(fitnessSlides)
                ),
                ProjectEntity(
                    id = "proj_aura_crypto",
                    name = "Aura DeFi Wallet",
                    description = "Fintech & Crypto Portfolio Screenshots with Cyber Theme",
                    category = "Finance & Crypto",
                    slideCount = cryptoSlides.size,
                    slidesJson = serializeSlides(cryptoSlides)
                )
            )
        }
    }
}
