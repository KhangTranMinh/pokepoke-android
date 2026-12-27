package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.inappmessage.api.GetPromotionsEnabledUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.MessagePreferenceRepository
import javax.inject.Inject

internal class GetPromotionsEnabledUseCaseImpl @Inject constructor(
    private val repository: MessagePreferenceRepository,
) : GetPromotionsEnabledUseCase {
    override suspend fun invoke(): AppResult<Boolean> = repository.getPromotions().toAppResult()
}
