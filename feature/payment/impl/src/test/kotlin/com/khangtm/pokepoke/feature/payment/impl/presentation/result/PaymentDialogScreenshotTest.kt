package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PurchaseFailure
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PurchaseDialog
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
class PaymentDialogScreenshotTest {

    private fun capture(name: String, content: @Composable () -> Unit) {
        for ((suffix, dark) in listOf("light" to false, "dark" to true)) {
            runComposeUiTest {
                setContent { PokeTheme(dark) { content() } }
                waitForIdle()
                onNode(isDialog()).captureRoboImage("${name}_$suffix.png")
            }
        }
    }

    @Test
    fun pack() = capture("payment_success_pack") { PaymentResultScreen(packSuccessPreviewState, onAction = {}) }

    @Test
    fun plan() = capture("payment_success_plan") { PaymentResultScreen(planSuccessPreviewState, onAction = {}) }

    @Test
    @Config(qualifiers = "+vi")
    fun packInVietnamese() =
        capture("payment_success_pack_vi") { PaymentResultScreen(packSuccessPreviewState, onAction = {}) }

    @Test
    fun purchaseError() = capture("payment_purchase_error") {
        val failure = PurchaseFailure("r", "credit_300", 300, AppError.NoConnection)
        PurchaseDialog(PaymentUiState(failure = failure), onAction = {})
    }
}
