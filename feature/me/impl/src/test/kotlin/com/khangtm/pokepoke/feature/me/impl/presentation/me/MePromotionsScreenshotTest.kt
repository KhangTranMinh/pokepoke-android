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

/** The switch for promotional messages; its own class, or the capture comes out blank (decisions.md T21). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class MePromotionsScreenshotTest {

    @Before
    fun fixTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
    }

    @Test
    fun loggedInWithPromotions() = runComposeScreenshotLightDark("me_logged_in_promotions") { dark ->
        PokeTheme(dark) { MeScreen(MeSamples.promotions, onAction = {}, snackbarHostState = SnackbarHostState()) }
    }
}
