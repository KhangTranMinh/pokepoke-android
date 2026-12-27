package com.khangtm.pokepoke.feature.main.impl.presentation

import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** With the Explore tab: the narrowest phone and an unfolded foldable, in the longer language too. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MainShellFourTabsScreenshotTest {

    private fun capture(name: String) = runComposeScreenshotLightDark(name) { dark ->
        PokeTheme(dark) {
            ShellWithContent(FakeNavigator(listOf(ExploreKey)), destinations = destinationsWithExplore())
        }
    }

    @Test
    @Config(qualifiers = NARROW)
    fun narrowPhone() = capture("main_shell_four_tabs_narrow")

    @Test
    @Config(qualifiers = "vi-$NARROW")
    fun narrowPhoneVietnamese() = capture("main_shell_four_tabs_narrow_vi")

    @Test
    @Config(qualifiers = "vi-${ScreenshotDevices.TABLET}")
    fun foldableVietnamese() = capture("main_shell_four_tabs_wide_vi")

    @Test
    @Config(qualifiers = NARROW)
    fun overlayAboveTheBar() = captureOverlay("main_shell_overlay")

    @Test
    @Config(qualifiers = ScreenshotDevices.TABLET)
    fun overlayBesideTheRail() = captureOverlay("main_shell_overlay_wide")

    private fun captureOverlay(name: String) = runComposeScreenshotLightDark(name) { dark ->
        PokeTheme(dark) {
            ShellWithContent(
                FakeNavigator(listOf(ExploreKey)),
                destinations = destinationsWithExplore(),
                overlays = setOf(TestOverlay()),
            )
        }
    }

    private companion object {
        const val NARROW = "w320dp-h640dp-xhdpi"
    }
}
