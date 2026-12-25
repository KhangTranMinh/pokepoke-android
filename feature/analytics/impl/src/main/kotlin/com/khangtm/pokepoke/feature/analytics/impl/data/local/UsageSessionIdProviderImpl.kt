package com.khangtm.pokepoke.feature.analytics.impl.data.local

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.feature.analytics.api.UsageSessionIdProvider
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageSession
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.SharingRepository
import javax.inject.Inject

internal class UsageSessionIdProviderImpl @Inject constructor(
    private val sharing: SharingRepository,
    private val session: UsageSession,
) : UsageSessionIdProvider {
    override suspend fun get(): DataResult<String?> = sharing.isEnabled().map { enabled -> if (enabled) session.id() else null }
}
