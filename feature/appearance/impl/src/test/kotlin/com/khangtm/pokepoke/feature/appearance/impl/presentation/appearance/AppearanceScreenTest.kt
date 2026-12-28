package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class AppearanceScreenTest {

    private val actions = mutableListOf<AppearanceUiAction>()

    private fun ComposeUiTest.show(state: AppearanceUiState) =
        setContent { PokeTheme { AppearanceScreen(state, actions::add, SnackbarHostState()) } }

    @Test
    fun `a locked frame says which plan and sends the tap`() = runComposeUiTest {
        show(lockedPreviewState)

        onAllNodesWithText("Needs the monthly plan").onFirst().assertIsDisplayed()
        onNodeWithText("Needs the yearly plan · Comes back with the plan").assertIsDisplayed()
        onNodeWithText("Basic frame").performClick()

        assertEquals(listOf<AppearanceUiAction>(AppearanceUiAction.PickFrame("basic")), actions)
    }

    @Test
    fun `a locked frame cannot be tapped while subscriptions are off`() = runComposeUiTest {
        val ready = lockedPreviewState.content as AppearanceContent.Ready
        show(lockedPreviewState.copy(content = ready.copy(canSubscribe = false)))

        onNodeWithText("Basic frame").assertIsNotEnabled()
    }

    @Test
    fun `the plan dialog offers the plans`() = runComposeUiTest {
        show(unlockedPreviewState.copy(planRequired = PlanRequired(PlanTier.YEARLY, canSubscribe = true)))

        onNodeWithText("See plans").performClick()

        assertEquals(listOf<AppearanceUiAction>(AppearanceUiAction.SeePlans), actions)
    }
}
