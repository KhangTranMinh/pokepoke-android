package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentPlans
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/** The plans on sale and what they give. */
internal interface GetPlansUseCase {
    suspend operator fun invoke(): AppResult<PaymentPlans>
}

internal class GetPlansUseCaseImpl @Inject constructor(
    private val repository: SubscriptionRepository,
) : GetPlansUseCase {
    override suspend fun invoke(): AppResult<PaymentPlans> = repository.getPlans().toAppResult()
}
