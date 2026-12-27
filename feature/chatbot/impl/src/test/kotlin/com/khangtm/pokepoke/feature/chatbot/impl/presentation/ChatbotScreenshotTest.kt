package com.khangtm.pokepoke.feature.chatbot.impl.presentation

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
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.components.ChatbotButton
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
abstract class ChatbotScreenshotBase {

    @OptIn(ExperimentalTestApi::class)
    internal fun capture(name: String, state: ChatbotUiState) = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent { PokeTheme(dark) { ChatbotScreen(state, onAction = {}) } }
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
class ChatbotScreenshot1Test : ChatbotScreenshotBase() {
    @Test
    fun conversation() = capture("chatbot_conversation", ChatbotSamples.conversation)

    @Test
    fun sending() = capture("chatbot_sending", ChatbotSamples.sending)
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class ChatbotScreenshot2Test : ChatbotScreenshotBase() {
    @Test
    fun failed() = capture("chatbot_failed", ChatbotSamples.failed)

    @Test
    fun outOfCredit() = capture("chatbot_out_of_credit", ChatbotSamples.outOfCredit)
}

@Config(qualifiers = "vi-w320dp-h640dp-xhdpi")
class ChatbotScreenshot3Test : ChatbotScreenshotBase() {
    @Test
    fun narrowVietnamese() = capture("chatbot_out_of_credit_vi_narrow", ChatbotSamples.outOfCredit)

    @Test
    fun narrowVietnameseTooLong() = capture("chatbot_too_long_vi_narrow", ChatbotSamples.tooLong)
}

@Config(qualifiers = ScreenshotDevices.PHONE, fontScale = 2f)
class ChatbotScreenshot4Test : ChatbotScreenshotBase() {
    @Test
    fun largeText() = capture("chatbot_failed_large_text", ChatbotSamples.failed)
}

@Config(qualifiers = ScreenshotDevices.TABLET)
class ChatbotScreenshot5Test : ChatbotScreenshotBase() {
    @Test
    fun wide() = capture("chatbot_conversation_wide", ChatbotSamples.conversation)
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class ChatbotScreenshot6Test : ChatbotScreenshotBase() {
    @Test
    fun error() = capture("chatbot_error", ChatbotSamples.error)

    @Test
    fun button() = runComposeScreenshotLightDark("chatbot_button") { dark ->
        PokeTheme(dark) {
            Surface(color = MaterialTheme.colorScheme.background) {
                // Room around it for the shadow.
                Box(Modifier.padding(start = 16.dp, top = 16.dp)) { ChatbotButton(isShown = true, onClick = {}) }
            }
        }
    }
}
