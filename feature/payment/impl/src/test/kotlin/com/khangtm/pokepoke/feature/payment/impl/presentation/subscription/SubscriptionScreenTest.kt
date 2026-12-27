package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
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

        onNodeWithText("Cancel renewal").performClick()
        scrollTo("Yearly plan")
        onNodeWithText("Yearly plan").performClick()

        assertEquals(
            listOf(SubscriptionUiAction.Cancel, SubscriptionUiAction.Payment(PaymentUiAction.Buy("yearly"))),
            actions,
        )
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

        onNodeWithText("Keep current plan").performClick()

        assertEquals(listOf<SubscriptionUiAction>(SubscriptionUiAction.ChangePlan(PlanId.YEARLY)), actions)
    }

    @Test
    fun `an unknown status has no actions`() = runComposeUiTest {
        show(subscriptionPreviewState(previewSubscription(SubscriptionStatus.UNKNOWN)))

        onNodeWithText("Status unknown").assertExists()
        onNodeWithText("Cancel renewal").assertDoesNotExist()
        onNodeWithText("Resume renewal").assertDoesNotExist()
    }

    @Test
    fun `a benefit of another platform only is not available`() = runComposeUiTest {
        show(subscriptionPreviewState(null))

        scrollTo("App icons")

        onNodeWithText("Not available", substring = true).assertExists()
    }

    @Test
    fun `the way to the history is there even when the plans did not load`() = runComposeUiTest {
        show(SubscriptionUiState(content = SubscriptionContent.Error(AppError.NoConnection)))

        scrollTo("Payment history")
        onNodeWithText("Payment history").performClick()

        assertEquals(listOf<SubscriptionUiAction>(SubscriptionUiAction.OpenTransactions), actions)
    }
}
