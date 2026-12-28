package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf

/** Credit in the Me tab, in the whole app (docs/tasks.md T37). */
@HiltAndroidTest
class CreditE2eTest : E2eTest() {

    private fun savedBalance(): String? =
        runBlocking { keyValueStores.create("credit").observeString("balance").first() }

    @Test
    fun `the row shows the balance of the server, opens the Credit page and then the history, and logout removes the saved balance`() {
        markOnboardingSeen()
        seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save the one needed.
        runBlocking { keyValueStores.create("feature_flags").putBoolean("credit_balance", true) }
        backend.creditBalance = 70
        launch(deepLink("me"))

        waitForText("70")
        assertEquals("70|0190d0f2-aaaa", savedBalance())
        text(string(R.string.credit_title)).performClick()
        waitForText(string(R.string.credit_history_title))
        assertEquals(listOf<NavKey>(ProfileNavKey, CreditNavKey), backStack())
        text(string(R.string.credit_history_title)).performClick()
        waitForText(string(R.string.credit_reason_welcome))
        assertEquals(listOf(ProfileNavKey, CreditNavKey, CreditHistoryNavKey), backStack())

        scenario?.onActivity { it.navigator.goBack() }
        scenario?.onActivity { it.navigator.goBack() }
        waitForText(string(R.string.profile_sessions_title))
        scrollToText(string(R.string.profile_logout)).performClick()
        // The dialog repeats the label of the button that opened it.
        waitForText(string(R.string.profile_logout_confirm_title))
        compose.onNode(hasText(string(R.string.profile_logout)) and hasAnyAncestor(isDialog())).performClick()
        // The logout continues on the main looper after each storage step (decisions.md T30).
        waitFor("the saved balance to be removed") {
            shadowOf(Looper.getMainLooper()).idle()
            savedBalance() == null
        }
    }
}
