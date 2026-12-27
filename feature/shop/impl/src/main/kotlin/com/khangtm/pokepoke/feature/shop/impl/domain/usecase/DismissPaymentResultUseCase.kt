package com.khangtm.pokepoke.feature.shop.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.ShopRepository
import javax.inject.Inject

/** The user has seen how the payment ended. */
internal interface DismissPaymentResultUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class DismissPaymentResultUseCaseImpl @Inject constructor(
    private val repository: ShopRepository,
) : DismissPaymentResultUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.dismissResult().toAppResult()
}
