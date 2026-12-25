package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformConfig
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CrossPlatformDeepLinkHandlerTest {

    private fun handle(enabled: Boolean, vararg segments: String) =
        CrossPlatformDeepLinkHandler(CrossPlatformConfig(enabled)).handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `debug cross-platform opens the trial above Home`() {
        assertEquals(
            NavRequest.ResetTo(listOf(HomeNavKey, CrossPlatformDemoNavKey)),
            handle(true, "debug", "cross-platform"),
        )
    }

    @Test
    fun `other links are not handled`() {
        assertNull(handle(true, "debug"))
        assertNull(handle(true, "cross-platform"))
        assertNull(handle(true, "debug", "cross-platform", "x"))
    }

    @Test
    fun `it does nothing where the trial is off`() {
        assertNull(handle(false, "debug", "cross-platform"))
    }
}
