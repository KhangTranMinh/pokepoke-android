package com.khangtm.pokepoke.e2e

import androidx.compose.ui.test.onAllNodesWithText
import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The app-version gate (docs/tasks.md T35, backend api.md §12) with the real app and a fake server. */
@HiltAndroidTest
class AppUpdateE2eTest : E2eTest() {

    @Test
    fun `without app config the app runs and every request carries its platform and version`() {
        markOnboardingSeen()
        launch()

        waitForText("Bulbasaur")
        waitFor("the app config request") { requests.any { it == "/v1/app-config?platform=android" } }
        assertEquals(setOf("android ${BuildConfig.VERSION_NAME}"), backend.appHeaders.toSet())
    }

    @Test
    fun `a minimum version above the running one blocks the app`() {
        backend.minVersion = "999.0.0"
        markOnboardingSeen()
        launch()

        waitForText(string(R.string.app_update_required_title))
        assertTrue(compose.onAllNodesWithText("Bulbasaur").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `a 426 on any request blocks the app`() {
        backend.requireUpdate = true
        markOnboardingSeen()
        launch()

        waitForText(string(R.string.app_update_required_title))
    }
}
