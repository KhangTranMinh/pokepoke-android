package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ObserveAuthStateUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
) : ObserveAuthStateUseCase {
    override fun invoke(): Flow<AppResult<AuthState>> =
        repository.observeSession().toAppResult().map { result ->
            result.map { session -> session?.let(AuthState::LoggedIn) ?: AuthState.LoggedOut }
        }
}
