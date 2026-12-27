package com.khangtm.pokepoke.feature.credit.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreditDeepLinkHandlerTest {

    private fun handle(vararg segments: String) = CreditDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `me credit opens the Credit page above the Me tab`() {
        assertEquals(NavRequest.ResetTo(listOf(MeNavKey, CreditNavKey)), handle("me", "credit"))
    }

    @Test
    fun `other paths are not handled`() {
        assertNull(handle("me"))
        assertNull(handle("credit"))
        assertNull(handle("me", "credit", "1"))
    }
}
