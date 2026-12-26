package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.blockImages
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.RecordingHostApi
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAMES = 5
private const val FRAME_MS = 16L

/** Light and dark from one activity (decisions.md T37); the pictures of the page are blocked. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class CrossPlatformDemoScreenshotTest {

    @Before
    fun setUp() = blockImages()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun page() = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent {
            PokeTheme(dark) {
                CrossPlatformDemoScreen(CrossPlatformDemoUiState(), RecordingHostApi(), {}, darkTheme = dark)
            }
        }
        listOf(false to "light", true to "dark").forEach { (isDark, suffix) ->
            dark = isDark
            waitForIdle()
            mainClock.advanceTimeBy(FRAME_MS * FRAMES)
            waitForIdle()
            onRoot().captureToImage().asAndroidBitmap().captureRoboImage("cross_platform_demo_$suffix.png")
        }
    }
}
