package com.khangtm.pokepoke.e2e

import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.khangtm.pokepoke.feature.appearance.api.AppearanceNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey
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
        waitForText(string(R.string.profile_sessions_title))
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
        assertEquals(false, backend.calls.any { it.contains("/v1/me/appearance") })
    }
}
