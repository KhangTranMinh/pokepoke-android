package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.inappmessage.api.SetPromotionsEnabledUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.MessagePreferenceRepository
import javax.inject.Inject

internal class SetPromotionsEnabledUseCaseImpl @Inject constructor(
    private val repository: MessagePreferenceRepository,
) : SetPromotionsEnabledUseCase {
    override suspend fun invoke(enabled: Boolean): AppResult<Boolean> = repository.setPromotions(enabled).toAppResult()
}
