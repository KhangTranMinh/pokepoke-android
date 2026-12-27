package com.khangtm.pokepoke.feature.shop.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShopDeepLinkHandlerTest {

    private fun handle(vararg segments: String) = ShopDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `store opens the Shop above the Me tab`() {
        assertEquals(NavRequest.ResetTo(listOf(ProfileNavKey, ShopNavKey)), handle("store"))
    }

    @Test
    fun `other links are not handled`() {
        assertNull(handle("shop"))
        assertNull(handle("store", "x"))
    }
}
