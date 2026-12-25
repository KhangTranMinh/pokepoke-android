package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.RefreshAccountUseCase
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject

internal class RefreshAccountUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
) : RefreshAccountUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.refreshAccount().toAppResult()
}
