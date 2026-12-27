package com.khangtm.pokepoke.feature.inapp.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkDispatcher
import javax.inject.Inject

/**
 * Opens the link of a message as a deeplink of this app (same login and flag rules). Only the paths of backend
 * `docs/api.md` §22; anything else does nothing.
 */
internal fun interface OpenInAppLinkUseCase {
    operator fun invoke(link: String): AppResult<Unit>
}

internal class OpenInAppLinkUseCaseImpl @Inject constructor(
    private val config: DeepLinkConfig,
    private val dispatcher: DeepLinkDispatcher,
) : OpenInAppLinkUseCase {
    override fun invoke(link: String): AppResult<Unit> {
        val scheme = config.schemes.firstOrNull()
        if (scheme != null && (link in PATHS || POKEMON.matches(link))) dispatcher.dispatch("$scheme://$link")
        return AppResult.Success(Unit)
    }

    private companion object {
        val PATHS = setOf(
            "home", "explore", "quiz", "chat", "rewards", "rewards/cart", "collection", "store", "store/subscription",
            "me", "me/credit", "favourite",
        )
        val POKEMON = Regex("pokemon/[1-9][0-9]{0,5}")
    }
}
