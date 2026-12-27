package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PurchaseFailure
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class ShopScreenshotTest {

    @Test
    fun packs() = capture("shop_packs", shopPreviewState)

    @Test
    fun unfinished() = capture("shop_unfinished", unfinishedPreviewState)

    @Test
    fun succeeded() = capture("shop_succeeded", succeededPreviewState)

    @Test
    @Config(qualifiers = "+vi")
    fun unfinishedInVietnamese() = capture("shop_unfinished_vi", unfinishedPreviewState.copy(payment = unfinishedPreviewState.payment.copy(noBrowser = true)))

    @Test
    fun largeFont() {
        RuntimeEnvironment.setFontScale(2f)
        capture("shop_large_font", unfinishedPreviewState)
    }

    @Test
    fun failure() = capture(
        "shop_failure",
        shopPreviewState.copy(payment = PaymentUiState(failure = PurchaseFailure("r", "credit_300", AppError.NoConnection))),
    )

    private fun capture(name: String, state: ShopUiState) {
        for ((suffix, dark) in listOf("light" to false, "dark" to true)) {
            runComposeUiTest {
                setContent { PokeTheme(dark) { ShopScreen(state, onAction = {}) } }
                waitForIdle()
                onRoot().captureToImage().asAndroidBitmap()
                    .captureRoboImage("${name}_$suffix.png")
            }
        }
    }
}
