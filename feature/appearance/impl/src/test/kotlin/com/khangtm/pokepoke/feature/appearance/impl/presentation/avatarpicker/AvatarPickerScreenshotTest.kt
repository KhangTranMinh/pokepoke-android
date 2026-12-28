package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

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

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class AvatarPickerScreenshotTest {

    @Test
    fun light() = capture("appearance_avatar_picker_light", dark = false)

    @Test
    fun dark() = capture("appearance_avatar_picker_dark", dark = true)

    private fun capture(name: String, dark: Boolean) = runComposeUiTest {
        setContent { PokeTheme(dark) { AvatarPickerScreen(pickerPreviewState, onAction = {}, onPick = {}, onClose = {}) } }
        waitForIdle()
        onRoot().captureToImage().asAndroidBitmap().captureRoboImage("$name.png")
    }
}
