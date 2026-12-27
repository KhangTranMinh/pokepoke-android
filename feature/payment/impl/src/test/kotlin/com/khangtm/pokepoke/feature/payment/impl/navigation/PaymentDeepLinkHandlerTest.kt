package com.khangtm.pokepoke.feature.payment.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaymentDeepLinkHandlerTest {

    private fun handle(vararg segments: String) = PaymentDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `me subscription opens the plans above the Me tab`() {
        assertEquals(NavRequest.ResetTo(listOf(ProfileNavKey, SubscriptionNavKey)), handle("me", "subscription"))
    }

    @Test
    fun `the old store links and the Credit page are not this handler's`() {
        assertNull(handle("store"))
        assertNull(handle("store", "subscription"))
        assertNull(handle("me", "credit"))
        assertNull(handle("me", "subscription", "x"))
    }
}
