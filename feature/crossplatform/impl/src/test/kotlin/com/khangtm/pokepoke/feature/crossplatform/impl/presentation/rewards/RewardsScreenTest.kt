package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.RecordingHostApi
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components.blockImages
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.state.UiMessage
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The reward shop screen: the library's page with the callbacks and the messages of the app. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class RewardsScreenTest {

    private val actions = mutableListOf<RewardsUiAction>()
    private val hostApi = RecordingHostApi()

    @Before
    fun setUp() = blockImages()

    @Test
    fun `a key on the cart opens the page on the cart`() = runComposeUiTest {
        setContent {
            PokeTheme { RewardsScreen(RewardsUiState("rewards/cart"), hostApi, actions::add, SnackbarHostState()) }
        }
        waitForIdle()

        onNodeWithText("Cart").assertExists()
        assertEquals(setOf("GET v1/me/cart"), hostApi.requests.toSet())
        assertTrue(RewardsUiAction.ScreenViewed("cart") in actions)
    }

    @Test
    fun `the top up and close buttons of the page reach the ViewModel`() = runComposeUiTest {
        setContent {
            PokeTheme { RewardsScreen(RewardsUiState("rewards"), hostApi, actions::add, SnackbarHostState()) }
        }
        waitForIdle()
        actions.clear()

        onNodeWithText("Top up").performClick()
        onNodeWithContentDescription("Close").performClick()
        waitForIdle()

        assertEquals(listOf(RewardsUiAction.OpenTopup, RewardsUiAction.Close), actions)
    }

    @Test
    fun `the message of the app shows over the page`() = runComposeUiTest {
        val state = RewardsUiState("rewards", message = UiMessage(R.string.rewards_topup_unavailable))
        setContent { PokeTheme { RewardsScreen(state, hostApi, actions::add, SnackbarHostState()) } }
        waitForIdle()

        onNodeWithText("Topping up credit isn't available yet.").assertExists()
    }
}
