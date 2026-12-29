package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.RecordingHostApi
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.blockImages
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.ui.state.UiMessage
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.designsystem.theme.pokeColorScheme
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAMES = 5
private const val FRAME_MS = 16L

/** Light and dark from one activity (decisions.md T37); the pictures of the page are blocked. With the badge of dev. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class RewardsScreenshotTest {

    @Before
    fun setUp() = blockImages()

    /** The shop with the message of the top up button over it. */
    @Test
    fun topup() = capture("rewards_topup_message", UiMessage(R.string.rewards_topup_unavailable))

    /** The colours of the app reach the page: its background is the scheme's, and follows a change of theme. */
    @Test
    fun themed() = runComposeUiTest {
        var themeId by mutableStateOf<String?>("fire")
        setContent {
            PokeTheme(darkTheme = false, themeId = themeId) {
                RewardsScreen(
                    RewardsUiState("rewards"),
                    remember { RecordingHostApi() },
                    onAction = {},
                    snackbarHostState = remember { SnackbarHostState() },
                    showBadge = true,
                    darkTheme = false,
                )
            }
        }
        shoot("rewards_fire.png")
        assertEquals(pokeColorScheme("fire", darkTheme = false).background.toArgb(), corner())

        themeId = "water"
        waitForIdle()

        assertEquals(pokeColorScheme("water", darkTheme = false).background.toArgb(), corner())
    }

    /** A pixel of the page where nothing is drawn on its background. */
    private fun ComposeUiTest.corner(): Int {
        mainClock.advanceTimeBy(FRAME_MS * FRAMES)
        waitForIdle()
        val image = onRoot().captureToImage().asAndroidBitmap()
        return image.getPixel(1, image.height / 2)
    }

    @Test
    fun cart() = capture("rewards_cart", message = null, startPath = "rewards/cart")

    @Test
    @Config(qualifiers = ScreenshotDevices.TABLET)
    fun wide() = capture("rewards_wide", message = null)

    private fun capture(name: String, message: UiMessage?, startPath: String = "rewards") = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent {
            PokeTheme(dark) {
                RewardsScreen(
                    RewardsUiState(startPath, message = message),
                    remember { RecordingHostApi() },
                    onAction = {},
                    snackbarHostState = remember { SnackbarHostState() },
                    showBadge = true,
                    darkTheme = dark,
                )
            }
        }
        listOf(false to "light", true to "dark").forEach { (isDark, suffix) ->
            dark = isDark
            shoot("${name}_$suffix.png")
        }
    }

    private fun ComposeUiTest.shoot(file: String) {
        waitForIdle()
        mainClock.advanceTimeBy(FRAME_MS * FRAMES)
        waitForIdle()
        onRoot().captureToImage().asAndroidBitmap().captureRoboImage(file)
    }
}
