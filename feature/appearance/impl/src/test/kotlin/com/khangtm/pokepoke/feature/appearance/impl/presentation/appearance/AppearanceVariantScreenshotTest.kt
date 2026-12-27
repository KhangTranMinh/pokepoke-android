package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class AppearanceVariantScreenshotTest {

    @Test
    @Config(qualifiers = "+vi")
    fun lockedInVietnamese() = capture("appearance_vi", lockedPreviewState)

    @Test
    fun largeFont() {
        RuntimeEnvironment.setFontScale(2f)
        capture("appearance_large_font", lockedPreviewState)
    }

    private fun capture(name: String, state: AppearanceUiState) {
        for ((suffix, dark) in listOf("light" to false, "dark" to true)) {
            runComposeUiTest {
                setContent { PokeTheme(dark) { AppearanceScreen(state, onAction = {}, SnackbarHostState()) } }
                waitForIdle()
                onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
            }
        }
    }
}
