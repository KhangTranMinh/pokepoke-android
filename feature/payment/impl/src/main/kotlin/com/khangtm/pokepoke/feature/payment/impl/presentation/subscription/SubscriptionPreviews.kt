package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.feature.payment.impl.domain.model.BenefitKey
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PendingPayment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Subscription
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import java.time.Instant

private val previewPlans = listOf(SubscriptionPlan(PlanId.MONTHLY, 99_000), SubscriptionPlan(PlanId.YEARLY, 990_000))

private val previewBenefits = listOf(
    PlanBenefit(BenefitKey.REWARD_DISCOUNT_PERCENT, listOf("android", "ios"), 0, 5, 10),
    PlanBenefit(BenefitKey.THEMES, listOf("android", "ios"), 0, 3, PlanBenefit.ALL),
    PlanBenefit(BenefitKey.APP_ICONS, listOf("ios"), 0, 2, PlanBenefit.ALL),
)

internal fun previewSubscription(
    status: SubscriptionStatus,
    planId: PlanId = PlanId.MONTHLY,
    nextPlanId: PlanId? = null,
    testMode: Boolean = false,
) = Subscription(
    planId = planId,
    status = status,
    currentPeriodStart = Instant.parse("2027-01-20T08:01:00Z"),
    currentPeriodEnd = Instant.parse("2027-02-20T08:01:00Z"),
    graceEndsAt = Instant.parse("2027-02-23T08:01:00Z").takeIf { status == SubscriptionStatus.PAST_DUE },
    nextPlanId = nextPlanId,
    cardLast4 = "0103",
    testMode = testMode,
)

internal fun subscriptionPreviewState(subscription: Subscription?) = SubscriptionUiState(
    content = SubscriptionContent.Loaded(subscription, previewPlans, previewBenefits),
)

/** The yearly plan paid, its card still being processed. */
internal fun processingSubscriptionPreviewState() = subscriptionPreviewState(null).copy(
    payment = PaymentUiState(
        progress = PaymentProgress(
            pending = PendingPayment("u1", "p1"),
            latest = Payment("p1", "yearly", PaymentStatus.PROCESSING, null),
        ),
    ),
)

@Composable
private fun Preview(subscription: Subscription?) = PokeTheme {
    SubscriptionScreen(subscriptionPreviewState(subscription), onAction = {}, SnackbarHostState())
}

@PreviewLightDark
@Composable
private fun NoPlanPreview() = Preview(null)

@PreviewLightDark
@Composable
private fun ActivePreview() = Preview(previewSubscription(SubscriptionStatus.ACTIVE))

@PreviewLightDark
@Composable
private fun PastDuePreview() = Preview(previewSubscription(SubscriptionStatus.PAST_DUE))

@PreviewLightDark
@Composable
private fun ProcessingPreview() = PokeTheme {
    SubscriptionScreen(processingSubscriptionPreviewState(), onAction = {}, SnackbarHostState())
}
