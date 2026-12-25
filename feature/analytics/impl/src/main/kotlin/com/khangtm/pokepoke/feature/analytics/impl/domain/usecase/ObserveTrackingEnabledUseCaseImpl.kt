package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.analytics.api.ObserveTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.SharingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObserveTrackingEnabledUseCaseImpl @Inject constructor(
    private val sharing: SharingRepository,
) : ObserveTrackingEnabledUseCase {
    override fun invoke(): Flow<AppResult<Boolean>> = sharing.observeEnabled().toAppResult()
}
