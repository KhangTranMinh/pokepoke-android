package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import java.util.TimeZone
import org.junit.rules.ExternalResource

/** The times on screen are the phone's: one zone for every machine. */
class FixedTimeZone : ExternalResource() {
    private val previous = TimeZone.getDefault()

    override fun before() = TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))

    override fun after() = TimeZone.setDefault(previous)
}

internal fun planState(status: SubscriptionStatus) = subscriptionPreviewState(previewSubscription(status))

@OptIn(ExperimentalTestApi::class)
internal fun captureSubscription(name: String, state: SubscriptionUiState) {
    for ((suffix, dark) in listOf("light" to false, "dark" to true)) {
        runComposeUiTest {
            setContent { PokeTheme(dark) { SubscriptionScreen(state, onAction = {}, SnackbarHostState()) } }
            waitForIdle()
            // A dialog is a second root, above the screen.
            if (state.showCancelConfirm) {
                onNode(isDialog()).captureRoboImage("${name}_$suffix.png")
            } else {
                onRoot().captureToImage().asAndroidBitmap().captureRoboImage("${name}_$suffix.png")
            }
        }
    }
}
