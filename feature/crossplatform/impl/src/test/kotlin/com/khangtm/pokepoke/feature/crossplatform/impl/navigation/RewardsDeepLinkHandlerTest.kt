package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RewardsDeepLinkHandlerTest {

    private fun handle(vararg segments: String) =
        RewardsDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `rewards opens the shop above Explore`() {
        assertEquals(NavRequest.ResetTo(listOf(ExploreNavKey, RewardsNavKey("rewards"))), handle("rewards"))
    }

    @Test
    fun `rewards cart opens the page on the cart`() {
        assertEquals(NavRequest.ResetTo(listOf(ExploreNavKey, RewardsNavKey("rewards/cart"))), handle("rewards", "cart"))
    }

    @Test
    fun `other links are not handled`() {
        assertNull(handle("reward"))
        assertNull(handle("cart"))
        assertNull(handle("rewards", "checkout"))
        assertNull(handle("rewards", "cart", "x"))
    }
}
