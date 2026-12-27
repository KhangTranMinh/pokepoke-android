package com.khangtm.pokepoke.core.deeplink

import com.khangtm.pokepoke.core.navigation.Navigator

/** Parses a link with [config] and runs the request of the first of [handlers] that takes it on [navigator]. */
fun DeepLinkDispatcher(config: DeepLinkConfig, handlers: Set<DeepLinkHandler>, navigator: Navigator): DeepLinkDispatcher =
    DeepLinkDispatcherImpl(config, handlers, navigator)

internal class DeepLinkDispatcherImpl(
    config: DeepLinkConfig,
    private val handlers: Set<DeepLinkHandler>,
    private val navigator: Navigator,
) : DeepLinkDispatcher {

    private val parser = DeepLinkParser(config)

    override fun dispatch(uri: String): Boolean {
        val link = parser.parse(uri) ?: return false
        val request = handlers.firstNotNullOfOrNull { it.handle(link) } ?: return false
        navigator.execute(request)
        return true
    }
}
