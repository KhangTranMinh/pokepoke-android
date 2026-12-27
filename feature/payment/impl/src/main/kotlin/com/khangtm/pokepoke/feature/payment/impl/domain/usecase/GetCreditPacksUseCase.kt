package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.PaymentRepository
import javax.inject.Inject

/** The credit packs on sale; empty while the server has `topup` off. */
internal interface GetCreditPacksUseCase {
    suspend operator fun invoke(): AppResult<List<CreditPack>>
}

internal class GetCreditPacksUseCaseImpl @Inject constructor(
    private val repository: PaymentRepository,
) : GetCreditPacksUseCase {
    override suspend fun invoke(): AppResult<List<CreditPack>> = repository.getCreditPacks().toAppResult()
}
