package com.khangtm.pokepoke.feature.appearance.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.appearance.impl.domain.repository.AppearanceRepository
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import javax.inject.Inject

/** Forgets the saved copy when the session ends. */
internal class AppearanceSessionCleaner @Inject constructor(
    private val repository: AppearanceRepository,
) : SessionCleaner {
    override suspend fun clear(): AppResult<Unit> = repository.clear().toAppResult()
}
