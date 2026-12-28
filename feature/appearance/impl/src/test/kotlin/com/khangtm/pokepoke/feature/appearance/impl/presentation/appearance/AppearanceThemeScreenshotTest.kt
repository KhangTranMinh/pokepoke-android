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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The whole screen, themes included: locked in the default look, and wearing the water theme. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h1300dp-420dpi")
class AppearanceThemeScreenshotTest {

    @Test
    fun locked() = capture("appearance_themes_locked", lockedPreviewState, themeId = null)

    @Test
    fun chosen() = capture("appearance_themes_water", unlockedPreviewState, themeId = "water")

    private fun capture(name: String, state: AppearanceUiState, themeId: String?) {
        for ((suffix, dark) in listOf("light" to false, "dark" to true)) {
            runComposeUiTest {
                setContent { PokeTheme(dark, themeId) { AppearanceScreen(state, onAction = {}, SnackbarHostState()) } }
                waitForIdle()
                onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
            }
        }
    }
}
