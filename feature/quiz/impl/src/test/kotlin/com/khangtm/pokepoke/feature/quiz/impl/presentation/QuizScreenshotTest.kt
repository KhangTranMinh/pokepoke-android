package com.khangtm.pokepoke.feature.quiz.impl.presentation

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

private const val FRAMES = 40
private const val FRAME_MS = 16L

/** As in the Explore tab: few screens per class (fresh JVM each), light and dark from one activity (T21). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class QuizScreenshotBase {

    @OptIn(ExperimentalTestApi::class)
    internal fun capture(name: String, state: QuizUiState) {
        FakeImages().install()
        runComposeUiTest {
            var dark by mutableStateOf(false)
            setContent { PokeTheme(dark) { QuizScreen(state, onAction = {}) } }
            listOf(false to "light", true to "dark").forEach { (isDark, suffix) ->
                dark = isDark
                waitForIdle()
                mainClock.advanceTimeBy(FRAME_MS * FRAMES)
                waitForIdle()
                onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
            }
        }
    }
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class QuizScreenshot1Test : QuizScreenshotBase() {
    @Test
    fun playing() = capture("quiz_playing", QuizSamples.playing)

    @Test
    fun wrongRetry() = capture("quiz_wrong_retry", QuizSamples.wrongRetry)
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class QuizScreenshot2Test : QuizScreenshotBase() {
    @Test
    fun sendFailed() = capture("quiz_send_failed", QuizSamples.sendFailed)

    @Test
    fun correct() = capture("quiz_correct", QuizSamples.correct)
}

@Config(qualifiers = "vi-w320dp-h640dp-xhdpi")
class QuizScreenshot3Test : QuizScreenshotBase() {
    @Test
    fun narrowVietnamese() = capture("quiz_playing_vi_narrow", QuizSamples.wrongRetry)

    @Test
    fun narrowVietnameseWrong() = capture("quiz_wrong_vi_narrow", QuizSamples.wrong)
}

@Config(qualifiers = ScreenshotDevices.PHONE, fontScale = 2f)
class QuizScreenshot4Test : QuizScreenshotBase() {
    @Test
    fun largeText() = capture("quiz_playing_large_text", QuizSamples.playing)
}

@Config(qualifiers = ScreenshotDevices.TABLET)
class QuizScreenshot5Test : QuizScreenshotBase() {
    @Test
    fun wide() = capture("quiz_correct_wide", QuizSamples.correct)
}

@Config(qualifiers = "w673dp-h841dp-xhdpi")
class QuizScreenshot6Test : QuizScreenshotBase() {
    @Test
    fun foldable() = capture("quiz_playing_foldable", QuizSamples.playing)
}

@Config(qualifiers = ScreenshotDevices.PHONE)
class QuizScreenshot7Test : QuizScreenshotBase() {
    @Test
    fun dailyLimit() = capture("quiz_daily_limit", QuizSamples.dailyLimit)

    @Test
    fun noQuiz() = capture("quiz_no_quiz", QuizSamples.noQuiz)
}
