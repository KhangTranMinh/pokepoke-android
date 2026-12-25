package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class AppUpdateScreenshotTest {

    private fun capture(name: String, state: AppUpdateUiState) = runComposeScreenshotLightDark(name) { dark ->
        PokeTheme(dark) { Screen(state) }
    }

    @Composable
    private fun Screen(state: AppUpdateUiState) {
        AppUpdateScreen(state, onAction = {}, onUpdate = {}) { Surface(Modifier.fillMaxSize()) {} }
    }

    @Test
    fun banner() = capture("app_update_banner", AppUpdateSamples.banner)

    @Test
    fun required() = capture("app_update_required", AppUpdateSamples.required)

    @Test
    fun requiredWithoutUrl() = capture("app_update_required_no_url", AppUpdateSamples.requiredWithoutUrl)
}
