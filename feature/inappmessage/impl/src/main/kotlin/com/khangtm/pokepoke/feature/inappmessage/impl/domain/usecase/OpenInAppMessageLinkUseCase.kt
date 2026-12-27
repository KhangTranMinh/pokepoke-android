package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkDispatcher
import com.khangtm.pokepoke.feature.main.api.ServerLinks
import javax.inject.Inject

/**
 * Opens the link of a message as a deeplink of this app (same login and flag rules). Only the paths of backend
 * `docs/api.md` §22; anything else does nothing.
 */
internal fun interface OpenInAppMessageLinkUseCase {
    operator fun invoke(link: String): AppResult<Unit>
}

internal class OpenInAppMessageLinkUseCaseImpl @Inject constructor(
    private val config: DeepLinkConfig,
    private val dispatcher: DeepLinkDispatcher,
) : OpenInAppMessageLinkUseCase {
    override fun invoke(link: String): AppResult<Unit> {
        config.schemes.firstOrNull()?.let { ServerLinks.uri(it, link) }?.let(dispatcher::dispatch)
        return AppResult.Success(Unit)
    }
}
