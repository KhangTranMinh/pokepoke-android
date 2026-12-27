package com.khangtm.pokepoke.feature.shop.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.ShopRepository
import javax.inject.Inject

/** Forgets the pending payment when the session ends. */
internal class ShopSessionCleaner @Inject constructor(
    private val repository: ShopRepository,
) : SessionCleaner {
    override suspend fun clear(): AppResult<Unit> = repository.clear().toAppResult()
}
