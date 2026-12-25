package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.test.onAllNodesWithText
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/** The app as shipped: the Explore tab is there only while a flag turns one of its cards on. */
@HiltAndroidTest
class ExploreHiddenE2eTest : E2eTest() {

    private fun saveEveryFlag(enabled: Boolean) = runBlocking {
        val store = keyValueStores.create("feature_flags")
        AppFeature.entries.forEach { store.putBoolean(it.key, enabled) }
    }

    private fun assertFourTabs() {
        listOf(R.string.home_tab, R.string.explore_tab, R.string.favourite_tab, R.string.profile_tab)
            .forEach { tab(it).assertExists() }
    }

    private fun assertThreeTabs() {
        listOf(R.string.home_tab, R.string.favourite_tab, R.string.profile_tab).forEach { tab(it).assertExists() }
        assertEquals(0, compose.onAllNodesWithText(string(R.string.explore_tab)).fetchSemanticsNodes().size)
    }

    @Test
    fun `with every flag off there are the three tabs`() {
        markOnboardingSeen()
        saveEveryFlag(false)

        launch()
        waitForText("Bulbasaur")

        assertThreeTabs()
    }

    @Test
    fun `with every flag on there are four tabs`() {
        markOnboardingSeen()
        saveEveryFlag(true)

        launch()
        waitForText("Bulbasaur")

        assertFourTabs()
    }

    @Test
    fun `the explore deeplink ends on Home with the paused notice`() {
        markOnboardingSeen()

        launch(deepLink("explore"))

        waitForText("Bulbasaur")
        waitFor("the paused notice") {
            shadowOf(Looper.getMainLooper()).idle()
            ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
        }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
        assertThreeTabs()
    }
}
