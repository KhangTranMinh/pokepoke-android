package com.khangtm.pokepoke.feature.shop.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.ShopRepository
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.SubscriptionRepository
import javax.inject.Inject

/** Forgets the pending payment and the plan when the session ends. */
internal class ShopSessionCleaner @Inject constructor(
    private val repository: ShopRepository,
    private val subscriptions: SubscriptionRepository,
) : SessionCleaner {
    override suspend fun clear(): AppResult<Unit> {
        val plan = subscriptions.clear().toAppResult()
        val payment = repository.clear().toAppResult()
        return if (payment is AppResult.Failure) payment else plan
    }
}
