package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class SubscriptionScreenTest {

    private val actions = mutableListOf<SubscriptionUiAction>()

    private fun ComposeUiTest.show(state: SubscriptionUiState) =
        setContent { PokeTheme { SubscriptionScreen(state, actions::add, SnackbarHostState()) } }

    private fun ComposeUiTest.scrollTo(text: String) =
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))

    @Test
    fun `an active plan can be canceled and upgraded`() = runComposeUiTest {
        show(subscriptionPreviewState(previewSubscription(SubscriptionStatus.ACTIVE)))

        onNodeWithText("Monthly plan\u00A0·\u00A0••••\u00A00103").assertExists()
        onNodeWithText("Renews", substring = true).assertExists()
        onNodeWithContentDescription("Cancel renewal").performClick()
        onNodeWithContentDescription("Monthly plan, In use").assertExists()
        scrollTo("Upgrade")
        onNodeWithContentDescription("Yearly plan, Upgrade").performClick()

        assertEquals(
            listOf(SubscriptionUiAction.Cancel, SubscriptionUiAction.Payment(PaymentUiAction.Buy("yearly"))),
            actions,
        )
    }

    @Test
    fun `a plan being processed is one line, and no plan can be bought meanwhile`() = runComposeUiTest {
        show(processingSubscriptionPreviewState())

        onNodeWithText("Processing payment…").assertExists().assertHasNoClickAction()
        onNodeWithContentDescription("Monthly plan, Subscribe").assertIsNotEnabled()
    }

    @Test
    fun `without a plan both can be bought and no column is in use`() = runComposeUiTest {
        show(subscriptionPreviewState(null))

        onNodeWithText("No plan yet").assertExists()
        onNodeWithContentDescription("Monthly plan, Subscribe").performClick()
        onNodeWithContentDescription("Yearly plan, Subscribe").performClick()
        onNodeWithText("In use").assertDoesNotExist()

        assertEquals(
            listOf<SubscriptionUiAction>(
                SubscriptionUiAction.Payment(PaymentUiAction.Buy("monthly")),
                SubscriptionUiAction.Payment(PaymentUiAction.Buy("yearly")),
            ),
            actions,
        )
    }

    @Test
    fun `a cell is read with its benefit and plan, and a benefit of another platform is left out`() = runComposeUiTest {
        show(subscriptionPreviewState(null))

        onNodeWithContentDescription("Themes, Monthly plan, 3").assertExists()
        onNodeWithContentDescription("Themes, Yearly plan, All").assertExists()
        onNodeWithContentDescription("Reward discount, Monthly plan, 5%").assertExists()
        onNodeWithText("App icons").assertDoesNotExist()
        onNodeWithText("Payment history").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w320dp-h891dp")
    fun `on a narrow screen the plans are one under the other, each with its benefits`() = runComposeUiTest {
        show(subscriptionPreviewState(previewSubscription(SubscriptionStatus.ACTIVE)))

        scrollTo("Yearly plan")
        onNodeWithContentDescription("Themes, Yearly plan, All").assertExists()
        scrollTo("Upgrade")
        onNodeWithContentDescription("Yearly plan, Upgrade").performClick()

        assertEquals(listOf<SubscriptionUiAction>(SubscriptionUiAction.Payment(PaymentUiAction.Buy("yearly"))), actions)
    }

    @Test
    fun `the dialog of a past due plan says it ends at once`() = runComposeUiTest {
        show(subscriptionPreviewState(previewSubscription(SubscriptionStatus.PAST_DUE)).copy(showCancelConfirm = true))

        onNodeWithText("The plan ends right away and you will not be charged again.").assertExists()
    }

    @Test
    fun `a waiting change can be dropped`() = runComposeUiTest {
        val subscription = previewSubscription(SubscriptionStatus.ACTIVE, PlanId.YEARLY, nextPlanId = PlanId.MONTHLY)
        show(subscriptionPreviewState(subscription))

        onNodeWithContentDescription("Monthly plan, From next period").assertExists()
        onNodeWithText("Keep current plan").performClick()

        assertEquals(listOf<SubscriptionUiAction>(SubscriptionUiAction.ChangePlan(PlanId.YEARLY)), actions)
    }

    @Test
    fun `a canceled plan can be resumed`() = runComposeUiTest {
        show(subscriptionPreviewState(previewSubscription(SubscriptionStatus.CANCELED)))

        onNodeWithText("Canceled", substring = true).assertExists()
        onNodeWithText("Resume").performClick()

        assertEquals(listOf<SubscriptionUiAction>(SubscriptionUiAction.Resume), actions)
    }

    @Test
    fun `an unknown status has no actions`() = runComposeUiTest {
        show(subscriptionPreviewState(previewSubscription(SubscriptionStatus.UNKNOWN)))

        onNodeWithText("Status unknown").assertExists()
        onNodeWithContentDescription("Cancel renewal").assertDoesNotExist()
        onNodeWithText("Resume").assertDoesNotExist()
    }
}
