package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanAction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.planOffers
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.TransactionsLink
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planDateText
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PaymentCard
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PaymentSections
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.hasSections
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components.BenefitRow
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components.CurrentPlanSection
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components.PlanOfferRow
import com.khangtm.pokepoke.ui.common.MessageEffect
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.common.messageText
import com.khangtm.pokepoke.ui.designsystem.PokeDialog
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun SubscriptionScreen(
    state: SubscriptionUiState,
    onAction: (SubscriptionUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(SubscriptionUiAction.MessageShown) },
    )
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.payment_subscription_title),
                subtitle = stringResource(R.string.payment_simulated_subtitle),
                onBack = { onAction(SubscriptionUiAction.Back) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(vertical = PokeSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
            ) {
                if (state.payment.hasSections) {
                    item(key = "payment") {
                        PaymentSections(state.payment) { onAction(SubscriptionUiAction.Payment(it)) }
                    }
                }
                when (val content = state.content) {
                    SubscriptionContent.Loading -> item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(PokeSpacing.xl), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is SubscriptionContent.Error -> item(key = "error") {
                        PaymentCard(stringResource(R.string.payment_subscription_load_failed)) {
                            Text(content.error.messageText().asString())
                            PokeSecondaryButton(
                                text = stringResource(R.string.ui_retry),
                                onClick = { onAction(SubscriptionUiAction.Reload) },
                            )
                        }
                    }
                    is SubscriptionContent.Loaded -> loaded(content, state, onAction)
                }
                item(key = "transactions") {
                    TransactionsLink { onAction(SubscriptionUiAction.OpenTransactions) }
                }
            }
        }
    }
    val subscription = (state.content as? SubscriptionContent.Loaded)?.subscription
    if (state.showCancelConfirm && subscription != null) {
        PokeDialog(
            title = stringResource(R.string.payment_cancel_title),
            text = if (subscription.status == SubscriptionStatus.PAST_DUE) {
                stringResource(R.string.payment_cancel_message_past_due)
            } else {
                stringResource(
                    R.string.payment_cancel_message,
                    planDateText(subscription.currentPeriodEnd, subscription.testMode),
                )
            },
            confirmText = stringResource(R.string.payment_cancel),
            onConfirm = { onAction(SubscriptionUiAction.ConfirmCancel) },
            dismissText = stringResource(R.string.designsystem_cancel),
            onDismiss = { onAction(SubscriptionUiAction.DismissCancel) },
        )
    }
}

private fun LazyListScope.loaded(
    content: SubscriptionContent.Loaded,
    state: SubscriptionUiState,
    onAction: (SubscriptionUiAction) -> Unit,
) {
    item(key = "current") { CurrentPlanSection(content.subscription, state.isWorking, onAction) }
    item(key = "plans-title") { SectionTitle(R.string.payment_plans) }
    if (content.plans.isEmpty()) {
        item(key = "no-plans") {
            Text(stringResource(R.string.payment_plans_empty), Modifier.padding(horizontal = PokeSpacing.lg))
        }
    }
    items(planOffers(content.plans, content.subscription), key = { it.plan.id }) { offer ->
        val isChange = offer.action == PlanAction.CHANGE_AT_PERIOD_END
        PlanOfferRow(
            offer = offer,
            isBuying = state.payment.buyingProductId == offer.plan.id.id,
            enabled = !state.isWorking && (isChange || state.payment.canBuy),
            onPress = {
                onAction(
                    if (isChange) {
                        SubscriptionUiAction.ChangePlan(offer.plan.id)
                    } else {
                        SubscriptionUiAction.Payment(PaymentUiAction.Buy(offer.plan.id.id))
                    },
                )
            },
        )
    }
    if (content.benefits.isNotEmpty()) {
        item(key = "benefits-title") { SectionTitle(R.string.payment_benefits) }
        items(content.benefits, key = { it.key }) { BenefitRow(it) }
    }
}

@Composable
private fun SectionTitle(title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = PokeSpacing.lg).semantics { heading() },
    )
}
