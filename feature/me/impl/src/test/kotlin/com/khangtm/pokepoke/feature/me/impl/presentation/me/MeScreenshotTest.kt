package com.khangtm.pokepoke.feature.me.impl.presentation.me

import androidx.compose.material3.SnackbarHostState
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import java.util.Locale
import java.util.TimeZone
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class MeScreenshotTest {

    @Before
    fun fixTimeZone() {
        // The sign-in time is formatted in the default zone; pin it so the images do not depend on the machine.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
    }

    private fun capture(name: String, state: MeUiState) = runComposeScreenshotLightDark(name) { dark ->
        PokeTheme(dark) { MeScreen(state, onAction = {}, snackbarHostState = SnackbarHostState()) }
    }

    @Test
    fun loading() = capture("me_loading", MeSamples.loading)

    @Test
    fun loggedIn() = capture("me_logged_in", MeSamples.loggedIn)

    @Test
    fun shareUsageOff() = capture("me_share_usage_off", MeSamples.shareUsageOff)

    @Test
    fun loggedOut() = capture("me_logged_out", MeSamples.loggedOut)

    @Test
    fun languageDialog() = capture("me_language_dialog", MeSamples.languageDialog)

    @Test
    fun logoutDialog() = capture("me_logout_dialog", MeSamples.logoutDialog)

    @Test
    fun loggedInCredit() = capture("me_logged_in_credit", MeSamples.credit)

    @Test
    fun loggedInCreditStale() = capture("me_logged_in_credit_stale", MeSamples.creditStale)

    @Test
    fun loggedInPayments() = capture(
        "me_logged_in_payments",
        MeSamples.credit.copy(subscription = SubscriptionRow(PlanTier.MONTHLY), showsPaymentHistory = true),
    )
}
