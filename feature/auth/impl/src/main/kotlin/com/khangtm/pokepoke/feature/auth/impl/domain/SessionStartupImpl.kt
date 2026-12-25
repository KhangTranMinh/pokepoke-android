package com.khangtm.pokepoke.feature.auth.impl.domain

import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.feature.auth.api.SessionStartup
import com.khangtm.pokepoke.feature.auth.impl.domain.usecase.DiscardLegacySessionUseCase
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class SessionStartupImpl @Inject constructor(
    private val discardLegacySession: DiscardLegacySessionUseCase,
    @ApplicationScope private val scope: CoroutineScope,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SessionStartup {
    override fun start() {
        scope.launch(ioDispatcher) { discardLegacySession() }
    }
}
