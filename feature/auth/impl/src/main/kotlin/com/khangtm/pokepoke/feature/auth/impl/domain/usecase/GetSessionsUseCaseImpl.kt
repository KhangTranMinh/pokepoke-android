package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.DeviceSession
import com.khangtm.pokepoke.feature.auth.api.GetSessionsUseCase
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject

/** This device first, then the most recently used (the server's order is not promised). */
internal class GetSessionsUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
) : GetSessionsUseCase {
    override suspend fun invoke(): AppResult<List<DeviceSession>> =
        repository.getSessions().toAppResult().map { sessions ->
            sessions.sortedWith(compareByDescending<DeviceSession> { it.isCurrent }.thenByDescending { it.lastUsedAtEpochMillis })
        }
}
