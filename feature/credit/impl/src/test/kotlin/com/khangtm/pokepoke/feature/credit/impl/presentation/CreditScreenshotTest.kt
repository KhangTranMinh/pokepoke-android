package com.khangtm.pokepoke.feature.credit.impl.presentation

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
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import java.util.Locale
import java.util.TimeZone
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAMES = 5
private const val FRAME_MS = 16L

/**
 * Later pictures of one test JVM come out blank (decisions.md T21), so there are two screens per class, each class runs
 * in a fresh JVM (`forkEvery = 1`) and light and dark are taken from one activity.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
abstract class CreditScreenshotBase {

    @Before
    fun fixTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
    }

    /** `<name>_light.png` and `<name>_dark.png` of the screen in [state]. */
    @OptIn(ExperimentalTestApi::class)
    internal fun capture(name: String, state: CreditUiState) = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent { PokeTheme(dark) { CreditScreen(state, onAction = {}) } }
        listOf(false to "light", true to "dark").forEach { (isDark, suffix) ->
            dark = isDark
            waitForIdle()
            mainClock.advanceTimeBy(FRAME_MS * FRAMES)
            waitForIdle()
            onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
        }
    }
}

class CreditScreenshot1Test : CreditScreenshotBase() {

    @Test
    fun loading() = capture("credit_loading", CreditSamples.loading)

    @Test
    fun items() = capture("credit_items", CreditSamples.items)
}

class CreditScreenshot2Test : CreditScreenshotBase() {

    @Test
    fun stale() = capture("credit_stale", CreditSamples.stale)

    @Test
    fun loadingMore() = capture("credit_loading_more", CreditSamples.loadingMore)
}

class CreditScreenshot3Test : CreditScreenshotBase() {

    @Test
    fun empty() = capture("credit_empty", CreditSamples.empty)

    @Test
    fun error() = capture("credit_error", CreditSamples.error)
}

class CreditScreenshot4Test : CreditScreenshotBase() {

    @Test
    fun loadMoreError() = capture("credit_load_more_error", CreditSamples.loadMoreError)
}

@Config(qualifiers = "+vi", fontScale = 2f)
class CreditScreenshot5Test : CreditScreenshotBase() {

    @Test
    fun largeFontVietnamese() = capture("credit_large_font_vi", CreditSamples.stale)
}
