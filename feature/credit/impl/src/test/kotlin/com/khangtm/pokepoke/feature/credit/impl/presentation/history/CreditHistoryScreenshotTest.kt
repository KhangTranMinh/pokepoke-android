package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import androidx.compose.material3.SnackbarHostState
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
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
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
abstract class CreditHistoryScreenshotBase {

    @Before
    fun fixTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
    }

    /** `<name>_light.png` and `<name>_dark.png` of the screen in [state]. */
    @OptIn(ExperimentalTestApi::class)
    internal fun capture(name: String, state: CreditHistoryUiState) = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent { PokeTheme(dark) { CreditHistoryScreen(state, onAction = {}, SnackbarHostState()) } }
        listOf(false to "light", true to "dark").forEach { (isDark, suffix) ->
            dark = isDark
            waitForIdle()
            mainClock.advanceTimeBy(FRAME_MS * FRAMES)
            waitForIdle()
            onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
        }
    }
}

class CreditHistoryScreenshot1Test : CreditHistoryScreenshotBase() {

    @Test
    fun loading() = capture("credit_history_loading", CreditHistorySamples.loading)

    @Test
    fun items() = capture("credit_history_items", CreditHistorySamples.items)
}

class CreditHistoryScreenshot2Test : CreditHistoryScreenshotBase() {

    @Test
    fun loadingMore() = capture("credit_history_loading_more", CreditHistorySamples.loadingMore)

    @Test
    fun loadMoreError() = capture("credit_history_load_more_error", CreditHistorySamples.loadMoreError)
}

class CreditHistoryScreenshot3Test : CreditHistoryScreenshotBase() {

    @Test
    fun empty() = capture("credit_history_empty", CreditHistorySamples.empty)

    @Test
    fun error() = capture("credit_history_error", CreditHistorySamples.error)
}

@Config(qualifiers = "+vi", fontScale = 2f)
class CreditHistoryScreenshot4Test : CreditHistoryScreenshotBase() {

    @Test
    fun largeFontVietnamese() = capture("credit_history_large_font_vi", CreditHistorySamples.items)
}
