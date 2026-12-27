package com.khangtm.pokepoke.feature.shop.impl.domain

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.shop.impl.ShopHarness
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ShopSessionCleanerTest {

    @Test
    fun `the pending payment is removed when the session ends`() = runTest {
        val shop = ShopHarness()
        shop.start("r1", "credit_300")

        ShopSessionCleaner(shop.repository, shop.subscriptions).clear()

        assertEquals(DataResult.Success(null), shop.repository.getPending("u1"))
    }
}
