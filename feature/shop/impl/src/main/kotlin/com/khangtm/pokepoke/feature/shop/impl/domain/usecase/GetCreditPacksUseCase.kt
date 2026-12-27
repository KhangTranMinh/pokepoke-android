package com.khangtm.pokepoke.feature.shop.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.shop.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.ShopRepository
import javax.inject.Inject

/** The credit packs on sale; empty while the server has `topup` off. */
internal interface GetCreditPacksUseCase {
    suspend operator fun invoke(): AppResult<List<CreditPack>>
}

internal class GetCreditPacksUseCaseImpl @Inject constructor(
    private val repository: ShopRepository,
) : GetCreditPacksUseCase {
    override suspend fun invoke(): AppResult<List<CreditPack>> = repository.getCreditPacks().toAppResult()
}
