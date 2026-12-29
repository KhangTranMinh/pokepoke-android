package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.PaymentRepository
import javax.inject.Inject

/** The user has seen that [paymentId] succeeded. */
internal interface DismissPaymentResultUseCase {
    suspend operator fun invoke(paymentId: String): AppResult<Unit>
}

internal class DismissPaymentResultUseCaseImpl @Inject constructor(
    private val repository: PaymentRepository,
) : DismissPaymentResultUseCase {
    override suspend fun invoke(paymentId: String): AppResult<Unit> = repository.dismissResult(paymentId).toAppResult()
}
