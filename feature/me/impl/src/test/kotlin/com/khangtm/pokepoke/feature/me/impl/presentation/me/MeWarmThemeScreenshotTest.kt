package com.khangtm.pokepoke.feature.me.impl.presentation.me

import androidx.compose.material3.SnackbarHostState
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import java.util.Locale
import java.util.TimeZone
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The Me tab in the themes fire, electric, psychic; few captures per class, or they come out blank (decisions.md T21). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class MeWarmThemeScreenshotTest {

    @Before
    fun fixTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
    }

    @Test
    fun fire() = capture("fire")

    @Test
    fun electric() = capture("electric")

    @Test
    fun psychic() = capture("psychic")

    private fun capture(themeId: String) = runComposeScreenshotLightDark("me_theme_$themeId") { dark ->
        PokeTheme(dark, themeId) {
            MeScreen(MeSamples.appearance, onAction = {}, snackbarHostState = SnackbarHostState())
        }
    }
}
