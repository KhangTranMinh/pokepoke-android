package com.khangtm.pokepoke.e2e

import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.khangtm.pokepoke.feature.appearance.api.AppearanceNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.theme.AppThemeViewModel
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

/** The avatar and frame of the user (phase3.md §10): from the Me tab to the server and back. */
@HiltAndroidTest
class AppearanceE2eTest : E2eTest() {

    private fun openMeTab(appearance: Boolean) {
        markOnboardingSeen()
        seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save them.
        val flags = mapOf("appearance" to appearance, "subscription" to true)
        runBlocking {
            flags.forEach { (flag, enabled) -> keyValueStores.create("feature_flags").putBoolean(flag, enabled) }
        }
        backend.features = flags
        launch(deepLink("home"))
        waitForText("Bulbasaur")
        tab(R.string.profile_tab).performClick()
        waitForText(string(R.string.payment_transactions_title))
    }

    private fun drawnTheme(): String? {
        var theme: String? = null
        checkNotNull(scenario).onActivity {
            theme = ViewModelProvider(it)[AppThemeViewModel::class.java].theme.value?.themeId
        }
        return theme
    }

    private fun waitForTheme(themeId: String?) = waitFor("the theme $themeId, is ${drawnTheme()}") {
        runMainLooper()
        drawnTheme() == themeId
    }

    @Test
    fun `the theme follows the server, changes on the spot and goes with the sign-out`() {
        backend.planStatus = "active"
        openMeTab(appearance = true)
        // Asked because the app opened signed in: nobody has to visit the appearance screen.
        waitForTheme("fire")

        text(string(R.string.appearance_title)).performClick()
        waitForText(string(R.string.appearance_themes))
        text(string(R.string.details_type_water)).performScrollTo().performClick()
        waitForTheme("water")
        assertEquals(
            """{"avatarPokemonId":null,"frameId":null,"themeId":"water","iconId":"ball"}""",
            backend.appearanceBodies.single(),
        )

        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForText(string(R.string.appearance_title))
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(string(R.string.profile_logout)))
        text(string(R.string.profile_logout)).performClick()
        waitForText(string(R.string.profile_logout_confirm_title))
        compose.onNode(hasText(string(R.string.profile_logout)) and hasAnyAncestor(isDialog())).performClick()

        waitForTheme(null)
    }

    @Test
    fun `the saved theme is drawn from the start, also when the server does not answer`() {
        backend.appearanceDown = true
        runBlocking {
            keyValueStores.create("appearance").putString(
                "saved",
                """{"userId":"0190d0f2-aaaa","answer":{"selected":{"themeId":"water"},"effective":{"themeId":"water"}}}""",
            )
        }

        openMeTab(appearance = true)

        assertEquals("water", drawnTheme())
    }

    private fun savedCopy(): String? =
        runBlocking { keyValueStores.create("appearance").observeAll().first()["saved"] as String? }

    @Test
    fun `an avatar is chosen from the Me tab and saved without touching the theme and icon`() {
        openMeTab(appearance = true)
        waitForText(string(R.string.appearance_title))
        text(string(R.string.appearance_title)).performClick()
        waitFor("the appearance screen") {
            runMainLooper()
            backStack() == listOf(ProfileNavKey, AppearanceNavKey)
        }
        waitForText(string(R.string.appearance_pick_avatar))

        text(string(R.string.appearance_pick_avatar)).performClick()
        waitForText("Bulbasaur")
        text("Bulbasaur").performClick()

        waitFor("the saved avatar") {
            runMainLooper()
            savedCopy().orEmpty().contains("img.example/1.png")
        }
        assertEquals(
            """{"avatarPokemonId":1,"frameId":null,"themeId":"fire","iconId":"ball"}""",
            backend.appearanceBodies.single(),
        )

        // No plan: the locked frame leads to the plans.
        waitForText(string(R.string.appearance_frame_gold))
        waitForDescription(string(R.string.appearance_locked))
        // Rows are disabled until the save above is answered: a tap before that is lost.
        waitFor("the rows to be tappable") {
            runMainLooper()
            compose.onAllNodes(hasText(string(R.string.appearance_frame_gold)) and isEnabled())
                .fetchSemanticsNodes().isNotEmpty()
        }
        // Below the fold on the small screen of this test.
        text(string(R.string.appearance_frame_gold)).performScrollTo().performClick()
        waitFor("the plans") {
            runMainLooper()
            backStack() == listOf(ProfileNavKey, AppearanceNavKey, SubscriptionNavKey)
        }
    }

    @Test
    fun `with the flag off the Me tab has no row and the app asks nothing about the avatar`() {
        openMeTab(appearance = false)

        text(string(R.string.appearance_title)).assertDoesNotExist()
        assertEquals(null, drawnTheme())
        assertEquals(false, backend.calls.any { it.contains("/v1/me/appearance") })
    }
}
