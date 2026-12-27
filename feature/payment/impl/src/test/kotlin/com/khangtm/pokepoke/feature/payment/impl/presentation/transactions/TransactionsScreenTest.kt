package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentTransaction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionKind
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.state.LoadMoreState
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class TransactionsScreenTest {

    private val actions = mutableListOf<TransactionsUiAction>()

    private fun ComposeUiTest.show(state: TransactionsUiState) =
        setContent { PokeTheme { TransactionsScreen(state, actions::add, SnackbarHostState()) } }

    private fun line(kind: TransactionKind, amountVnd: Long, credits: Int?, status: TransactionStatus) =
        PaymentTransaction(
            id = "a",
            kind = kind,
            productId = "credit_300",
            amountVnd = amountVnd,
            status = status,
            failure = PaymentFailure.CARD_DECLINED.takeIf { status == TransactionStatus.FAILED },
            cardLast4 = "0806",
            credits = credits,
            periodStart = null,
            periodEnd = null,
            createdAt = Instant.parse("2027-02-20T08:01:05Z"),
        )

    private fun ComposeUiTest.showLine(line: PaymentTransaction) =
        show(TransactionsUiState(topUps = TransactionsTab(TransactionsContent.Items(listOf(line), LoadMoreState.EndReached))))

    private fun ComposeUiTest.assertShown(text: String) =
        onNodeWithText(text, substring = true).assertExists()

    private fun ComposeUiTest.assertNotShown(text: String) =
        onAllNodesWithText(text, substring = true).assertCountEquals(0)

    @Test
    fun `a failed top up says why and shows no credit added`() = runComposeUiTest {
        showLine(line(TransactionKind.TOPUP, 25_000, 300, TransactionStatus.FAILED))

        assertShown("Failed: The card was declined.")
        assertShown("300 credit pack")
        assertNotShown("+300")
    }

    @Test
    fun `a top up that worked shows the credit added`() = runComposeUiTest {
        showLine(line(TransactionKind.TOPUP, 25_000, 300, TransactionStatus.SUCCEEDED))

        assertShown("+300 credits")
        assertNotShown("Failed")
    }

    @Test
    fun `a refund shows a negative amount and the credit taken back`() = runComposeUiTest {
        showLine(line(TransactionKind.REFUND, -25_000, -300, TransactionStatus.SUCCEEDED))

        assertShown("300 credit pack · refund")
        assertShown("-₫25,000")
        assertShown("-300 credits")
    }

    @Test
    fun `an unknown kind is Other`() = runComposeUiTest {
        showLine(line(TransactionKind.OTHER, 1_000, null, TransactionStatus.UNKNOWN))

        assertShown("Other")
    }

    @Test
    fun `a later page that failed offers Retry under the lines`() = runComposeUiTest {
        show(moreErrorPreviewState)

        onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Retry"))
        onNodeWithText("Retry").performClick()

        assertEquals(listOf<TransactionsUiAction>(TransactionsUiAction.RetryLoadMore(TransactionType.TOPUP)), actions)
    }

    @Test
    fun `an empty history says so`() = runComposeUiTest {
        show(emptyPreviewState)

        onNodeWithText("No transactions yet").assertExists()
    }

    @Test
    fun `the tabs are labelled and pressing the other one selects it`() = runComposeUiTest {
        show(itemsPreviewState)

        onNodeWithText("Top-ups").assertIsSelected()
        onNodeWithText("Plans").performClick()

        assertEquals(listOf<TransactionsUiAction>(TransactionsUiAction.Select(TransactionType.SUBSCRIPTION)), actions)
    }

    @Test
    fun `a renewal and a refund say so`() = runComposeUiTest {
        show(
            TransactionsUiState(
                topUps = TransactionsTab(
                    TransactionsContent.Items(
                        listOf(
                            line(TransactionKind.SUBSCRIPTION_RENEWAL, 99_000, null, TransactionStatus.SUCCEEDED)
                                .copy(id = "r", productId = "monthly"),
                            line(TransactionKind.REFUND, -99_000, null, TransactionStatus.SUCCEEDED)
                                .copy(id = "f", productId = "monthly"),
                        ),
                        LoadMoreState.EndReached,
                    ),
                ),
            ),
        )

        assertShown("Monthly plan · renewal")
        assertShown("Monthly plan · refund")
    }
}
