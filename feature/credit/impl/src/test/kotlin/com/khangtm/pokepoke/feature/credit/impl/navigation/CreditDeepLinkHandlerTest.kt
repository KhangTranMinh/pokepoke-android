package com.khangtm.pokepoke.feature.credit.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreditDeepLinkHandlerTest {

    private fun handle(vararg segments: String) = CreditDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `me credit opens the Credit page above the Me tab`() {
        assertEquals(NavRequest.ResetTo(listOf(ProfileNavKey, CreditNavKey)), handle("me", "credit"))
    }

    @Test
    fun `other paths are not handled`() {
        assertNull(handle("me"))
        assertNull(handle("credit"))
        assertNull(handle("me", "credit", "1"))
    }
}
