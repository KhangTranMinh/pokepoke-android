package com.khangtm.pokepoke.feature.shop.impl.domain.usecase

import com.khangtm.pokepoke.feature.shop.impl.FakeSubscriptionApi.Companion.plan
import com.khangtm.pokepoke.feature.shop.impl.ShopHarness
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FollowPlanDeadlineUseCaseTest {

    private val shop = ShopHarness()
    private val end = Instant.parse("2027-02-20T08:01:00Z").toEpochMilli()
    private val follow = FollowPlanDeadlineUseCaseImpl(shop.observeSubscription, shop.refreshSubscription) { shop.now }

    private val gets get() = shop.subscriptionApi.calls.size

    @Test
    fun `asks just after the end, then no more than every 10 seconds, until the answer moves on`() = runTest {
        shop.subscriptionApi.current = plan()
        shop.now = end - 60_000
        shop.refreshSubscription()
        val following = follow().launchIn(this)
        runCurrent()

        advanceTimeBy(60_000 + DEADLINE_SLACK_MILLIS)
        assertEquals(1, gets)
        shop.now = end + 2_000
        advanceTimeBy(1)
        assertEquals(2, gets)

        // Still "active" past its end: the server's job has not run. Nothing is decided here.
        advanceTimeBy(MIN_RELOAD_WAIT_MILLIS - 1)
        assertEquals(2, gets)
        advanceTimeBy(2)
        assertEquals(3, gets)

        shop.subscriptionApi.current = plan("expired")
        advanceTimeBy(MIN_RELOAD_WAIT_MILLIS)
        runCurrent()
        val afterExpired = gets
        advanceTimeBy(10 * MIN_RELOAD_WAIT_MILLIS)
        assertEquals(afterExpired, gets)
        following.cancel()
    }

    @Test
    fun `no plan, no questions`() = runTest {
        shop.refreshSubscription()
        val following = follow().launchIn(this)

        advanceTimeBy(100 * MIN_RELOAD_WAIT_MILLIS)

        assertEquals(1, gets)
        following.cancel()
    }
}
