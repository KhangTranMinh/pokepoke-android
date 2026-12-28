package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkDispatcher
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenInAppMessageLinkUseCaseTest {

    private val opened = mutableListOf<String>()
    private val open = OpenInAppMessageLinkUseCaseImpl(
        DeepLinkConfig(schemes = setOf("pokepoke-dev"), hosts = setOf("dev.pokepoke.com")),
        object : DeepLinkDispatcher {
            override fun dispatch(uri: String): Boolean = opened.add(uri)
        },
    )

    @Test
    fun `the paths of the backend get the scheme of the app`() {
        listOf("quiz", "rewards/cart", "pokemon/25", "me/credit").forEach(open::invoke)

        assertEquals(
            listOf("quiz", "rewards/cart", "pokemon/25", "me/credit").map { "pokepoke-dev://$it" },
            opened,
        )
    }

    @Test
    fun `anything else is not opened`() {
        listOf("https://evil.example", "pokemon/0", "pokemon/abc", "quiz?x=1", "login", "").forEach(open::invoke)

        assertEquals(emptyList<String>(), opened)
    }
}
