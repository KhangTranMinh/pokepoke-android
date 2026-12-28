package com.khangtm.pokepoke.feature.chat.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import com.khangtm.pokepoke.feature.chat.impl.presentation.components.ChatButton
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAMES = 40
private const val FRAME_MS = 16L

/** Few screens per class (fresh JVM each), light and dark from one activity (T21). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class ChatScreenshotBase {

    @OptIn(ExperimentalTestApi::class)
    internal fun capture(name: String, state: ChatUiState) = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent { PokeTheme(dark) { ChatScreen(state, onAction = {}) } }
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
class ChatScreenshot1Test : ChatScreenshotBase() {
    @Test
    fun conversation() = capture("chat_conversation", ChatSamples.conversation)

    @Test
    fun sending() = capture("chat_sending", ChatSamples.sending)
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class ChatScreenshot2Test : ChatScreenshotBase() {
    @Test
    fun failed() = capture("chat_failed", ChatSamples.failed)

    @Test
    fun outOfCredit() = capture("chat_out_of_credit", ChatSamples.outOfCredit)
}

@Config(qualifiers = "vi-w320dp-h640dp-xhdpi")
class ChatScreenshot3Test : ChatScreenshotBase() {
    @Test
    fun narrowVietnamese() = capture("chat_out_of_credit_vi_narrow", ChatSamples.outOfCredit)

    @Test
    fun narrowVietnameseTooLong() = capture("chat_too_long_vi_narrow", ChatSamples.tooLong)
}

@Config(qualifiers = ScreenshotDevices.PHONE, fontScale = 2f)
class ChatScreenshot4Test : ChatScreenshotBase() {
    @Test
    fun largeText() = capture("chat_failed_large_text", ChatSamples.failed)
}

@Config(qualifiers = ScreenshotDevices.TABLET)
class ChatScreenshot5Test : ChatScreenshotBase() {
    @Test
    fun wide() = capture("chat_conversation_wide", ChatSamples.conversation)
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class ChatScreenshot6Test : ChatScreenshotBase() {
    @Test
    fun error() = capture("chat_error", ChatSamples.error)

    @Test
    fun button() = runComposeScreenshotLightDark("chat_button") { dark ->
        PokeTheme(dark) {
            Surface(color = MaterialTheme.colorScheme.background) {
                // Room around it for the shadow.
                Box(Modifier.padding(start = 16.dp, top = 16.dp)) { ChatButton(isShown = true, onClick = {}) }
            }
        }
    }
}
