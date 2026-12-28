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
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanAction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.planOffers
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.planDayText
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PaymentCard
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PaymentSections
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.hasSections
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components.CurrentPlanSection
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components.PlanColumn
import com.khangtm.pokepoke.feature.payment.impl.presentation.subscription.components.PlanComparison
import com.khangtm.pokepoke.ui.designsystem.component.PokeDialog
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.component.PokeSectionHeader
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.MessageEffect
import com.khangtm.pokepoke.ui.state.asString
import com.khangtm.pokepoke.ui.state.messageText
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
                if (state.payment.hasSections(plans = true)) {
                    item(key = "payment") {
                        PaymentSections(state.payment, plans = true) { onAction(SubscriptionUiAction.Payment(it)) }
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
                    planDayText(subscription.currentPeriodEnd, subscription.testMode),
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
    item(key = "current-title") { PokeSectionHeader(stringResource(R.string.payment_current_plan)) }
    item(key = "current") { CurrentPlanSection(content.subscription, state.isWorking, onAction) }
    item(key = "plans-title") { PokeSectionHeader(stringResource(R.string.payment_plans)) }
    if (content.plans.isEmpty()) {
        item(key = "no-plans") {
            Text(stringResource(R.string.payment_plans_empty), Modifier.padding(horizontal = PokeSpacing.lg))
        }
        return
    }
    item(key = "plans") {
        val subscription = content.subscription?.takeIf {
            it.status != SubscriptionStatus.EXPIRED && it.status != SubscriptionStatus.UNKNOWN
        }
        val columns = planOffers(content.plans, content.subscription).map { offer ->
            val isChange = offer.action == PlanAction.CHANGE_AT_PERIOD_END
            PlanColumn(
                offer = offer,
                isCurrent = subscription?.planId == offer.plan.id,
                isNext = subscription?.nextPlanId == offer.plan.id,
                isBuying = state.payment.buyingProductId == offer.plan.id.id,
                enabled = !state.isWorking && (isChange || state.payment.canBuy),
            )
        }
        PlanComparison(columns, content.benefits.filter { it.isAvailableHere }) { column ->
            val offer = column.offer
            onAction(
                if (offer.action == PlanAction.CHANGE_AT_PERIOD_END) {
                    SubscriptionUiAction.ChangePlan(offer.plan.id)
                } else {
                    SubscriptionUiAction.Payment(PaymentUiAction.Buy(offer.plan.id.id))
                },
            )
        }
    }
}
