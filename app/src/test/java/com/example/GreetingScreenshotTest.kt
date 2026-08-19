package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.model.ScreenshotSlide
import com.example.ui.components.MockupSlideCanvas
import com.example.ui.theme.ScreenshotMagicTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun studio_canvas_screenshot() {
    composeTestRule.setContent {
      ScreenshotMagicTheme {
        MockupSlideCanvas(
          slide = ScreenshotSlide(
            headline = "Screenshot Magic",
            subtitle = "Design beautiful App Store mockups in seconds.",
            badgeText = "⚡ NEW 2.0"
          )
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
