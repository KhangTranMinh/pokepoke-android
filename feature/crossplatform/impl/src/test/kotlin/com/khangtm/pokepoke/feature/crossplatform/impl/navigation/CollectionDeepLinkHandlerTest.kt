package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CollectionDeepLinkHandlerTest {

    private fun handle(vararg segments: String) =
        CollectionDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `collection opens the cards above Explore`() {
        assertEquals(NavRequest.ResetTo(listOf(ExploreNavKey, CollectionNavKey)), handle("collection"))
    }

    @Test
    fun `other links are not handled`() {
        assertNull(handle("collections"))
        assertNull(handle("collection", "7"))
        assertNull(handle("rewards"))
    }
}
