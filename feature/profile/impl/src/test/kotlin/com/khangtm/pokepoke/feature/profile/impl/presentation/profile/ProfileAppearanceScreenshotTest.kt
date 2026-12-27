package com.khangtm.pokepoke.feature.profile.impl.presentation.profile

import androidx.compose.material3.SnackbarHostState
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import java.util.Locale
import java.util.TimeZone
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The header with a frame and the row "Avatar"; its own class, or the capture comes out blank (decisions.md T21). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class ProfileAppearanceScreenshotTest {

    @Before
    fun fixTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
    }

    @Test
    fun loggedInWithFrame() = runComposeScreenshotLightDark("profile_logged_in_appearance") { dark ->
        PokeTheme(dark) { ProfileScreen(ProfileSamples.appearance, onAction = {}, snackbarHostState = SnackbarHostState()) }
    }
}
