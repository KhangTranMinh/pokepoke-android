package com.khangtm.pokepoke.feature.credit.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.credit.impl.domain.repository.CreditRepository
import javax.inject.Inject

/** Removes the saved balance when the session ends. */
internal class CreditSessionCleaner @Inject constructor(
    private val repository: CreditRepository,
) : SessionCleaner {
    override suspend fun clear(): AppResult<Unit> = repository.clear().toAppResult()
}
