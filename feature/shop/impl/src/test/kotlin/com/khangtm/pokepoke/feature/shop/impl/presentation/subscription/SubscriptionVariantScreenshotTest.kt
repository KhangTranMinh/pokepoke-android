package com.khangtm.pokepoke.feature.shop.impl.presentation.subscription

import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.shop.impl.domain.model.SubscriptionStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Another language, a large font, the dialog and the whole screen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class SubscriptionVariantScreenshotTest {

    @get:Rule
    val zone = FixedTimeZone()

    @Test
    @Config(qualifiers = "+vi")
    fun waitingChangeInVietnamese() = captureSubscription(
        "shop_plan_change_vi",
        subscriptionPreviewState(
            previewSubscription(SubscriptionStatus.ACTIVE, PlanId.YEARLY, nextPlanId = PlanId.MONTHLY),
        ),
    )

    @Test
    fun cancelPastDue() = captureSubscription(
        "shop_plan_cancel_dialog",
        planState(SubscriptionStatus.PAST_DUE).copy(showCancelConfirm = true),
    )

    @Test
    fun largeFont() {
        RuntimeEnvironment.setFontScale(2f)
        captureSubscription("shop_plan_large_font", planState(SubscriptionStatus.ACTIVE))
    }

    /** Tall enough for the plans and the benefits under the current plan. */
    @Test
    @Config(qualifiers = "w411dp-h1400dp-420dpi")
    fun wholeScreen() = captureSubscription("shop_plan_whole", planState(SubscriptionStatus.ACTIVE))
}
