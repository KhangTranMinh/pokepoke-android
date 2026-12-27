package com.khangtm.pokepoke.feature.explore.impl.presentation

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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAMES = 5
private const val FRAME_MS = 16L

/** As in the credit history: few screens per class (fresh JVM each), light and dark from one activity (T21). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class ExploreScreenshotBase {

    @OptIn(ExperimentalTestApi::class)
    internal fun capture(name: String, state: ExploreUiState) = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent { PokeTheme(dark) { ExploreScreen(state, onAction = {}) } }
        listOf(false to "light", true to "dark").forEach { (isDark, suffix) ->
            dark = isDark
            waitForIdle()
            mainClock.advanceTimeBy(FRAME_MS * FRAMES)
            waitForIdle()
            onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
        }
    }
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class ExploreScreenshot1Test : ExploreScreenshotBase() {

    @Test
    fun cards() = capture("explore_cards", ExploreSamples.cards)

    @Test
    fun empty() = capture("explore_empty", ExploreSamples.empty)
}

@Config(qualifiers = "vi-w320dp-h640dp-xhdpi")
class ExploreScreenshot2Test : ExploreScreenshotBase() {

    @Test
    fun narrowVietnamese() = capture("explore_cards_vi_narrow", ExploreSamples.vietnamese)
}

@Config(qualifiers = ScreenshotDevices.TABLET)
class ExploreScreenshot3Test : ExploreScreenshotBase() {

    @Test
    fun wideSignedIn() = capture("explore_cards_wide", ExploreSamples.cards.copy(showsLoginHint = false))
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class ExploreScreenshot4Test : ExploreScreenshotBase() {

    @Test
    fun loading() = capture("explore_loading", ExploreSamples.loading)
}

@Config(qualifiers = ScreenshotDevices.PHONE, fontScale = 2f)
class ExploreScreenshot5Test : ExploreScreenshotBase() {

    @Test
    fun largeFont() = capture("explore_cards_large_font", ExploreSamples.cards)
}
