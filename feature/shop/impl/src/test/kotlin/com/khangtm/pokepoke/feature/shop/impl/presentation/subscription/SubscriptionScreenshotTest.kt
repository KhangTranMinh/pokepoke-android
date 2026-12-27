package com.khangtm.pokepoke.feature.shop.impl.presentation.subscription

import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.shop.impl.domain.model.SubscriptionStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The states of a plan. Two classes: many captures in one JVM come out blank (decisions.md T21). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class SubscriptionScreenshotTest {

    @get:Rule
    val zone = FixedTimeZone()

    @Test
    fun noPlan() = captureSubscription("shop_plan_none", subscriptionPreviewState(null))

    @Test
    fun active() = captureSubscription("shop_plan_active", planState(SubscriptionStatus.ACTIVE))

    @Test
    fun canceledInTestMode() = captureSubscription(
        "shop_plan_canceled_test",
        subscriptionPreviewState(previewSubscription(SubscriptionStatus.CANCELED, testMode = true)),
    )

    @Test
    fun pastDue() = captureSubscription("shop_plan_past_due", planState(SubscriptionStatus.PAST_DUE))

    @Test
    fun expired() = captureSubscription("shop_plan_expired", planState(SubscriptionStatus.EXPIRED))
}
