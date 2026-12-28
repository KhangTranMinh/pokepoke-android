package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import java.util.TimeZone
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The history with lines. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class TransactionsScreenshotTest {

    @Test
    fun lines() = capture("payment_transactions", itemsPreviewState)

    @Test
    fun moreFailed() = capture("payment_transactions_more_error", moreErrorPreviewState)

    private fun capture(name: String, state: TransactionsUiState) {
        // The times on screen are the phone's: one zone for every machine.
        val zone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        try {
            for ((suffix, dark) in listOf("light" to false, "dark" to true)) {
                runComposeUiTest {
                    setContent { PokeTheme(dark) { TransactionsScreen(state, onAction = {}, SnackbarHostState()) } }
                    waitForIdle()
                    onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
                }
            }
        } finally {
            TimeZone.setDefault(zone)
        }
    }
}
