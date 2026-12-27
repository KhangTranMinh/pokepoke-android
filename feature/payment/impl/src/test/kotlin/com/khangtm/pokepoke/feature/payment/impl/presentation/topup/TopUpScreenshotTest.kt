package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PurchaseFailure
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

abstract class TopUpScreenshotBase {

    /** The section under the bar of the page it sits on; the balance and the history are the page's own. */
    internal fun capture(name: String, state: TopUpUiState) {
        for ((suffix, dark) in listOf("light" to false, "dark" to true)) {
            runComposeUiTest {
                setContent {
                    PokeTheme(dark) {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            topBar = {
                                PokeTopAppBar(
                                    title = stringResource(R.string.credit_title),
                                    subtitle = stringResource(R.string.payment_simulated_subtitle),
                                )
                            },
                        ) { padding -> TopUpSection(state, onAction = {}, Modifier.padding(padding)) }
                    }
                }
                waitForIdle()
                onRoot().captureToImage().asAndroidBitmap()
                    .captureRoboImage("${name}_$suffix.png")
            }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class TopUpScreenshotTest : TopUpScreenshotBase() {

    @Test
    fun packs() = capture("topup_packs", topUpPreviewState)

    @Test
    fun unfinished() = capture("topup_unfinished", unfinishedPreviewState)
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class TopUpScreenshot2Test : TopUpScreenshotBase() {

    @Test
    fun succeeded() = capture("topup_succeeded", succeededPreviewState)

    @Test
    @Config(qualifiers = "+vi")
    fun unfinishedInVietnamese() = capture("topup_unfinished_vi", unfinishedPreviewState.copy(payment = unfinishedPreviewState.payment.copy(noBrowser = true)))
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class TopUpScreenshot3Test : TopUpScreenshotBase() {

    @Test
    fun largeFont() {
        RuntimeEnvironment.setFontScale(2f)
        capture("topup_large_font", unfinishedPreviewState)
    }

    /** Too narrow for the credits and the price side by side. */
    @Test
    @Config(qualifiers = "w320dp-h891dp")
    fun largeFontNarrow() {
        RuntimeEnvironment.setFontScale(2f)
        capture("topup_large_font_narrow", topUpPreviewState)
    }
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class TopUpScreenshot4Test : TopUpScreenshotBase() {

    @Test
    fun failure() = capture(
        "topup_failure",
        topUpPreviewState.copy(payment = PaymentUiState(failure = PurchaseFailure("r", "credit_300", AppError.NoConnection))),
    )
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class TopUpScreenshot5Test : TopUpScreenshotBase() {

    @Test
    fun switchedOff() = capture("topup_off", topUpOffPreviewState)
}
