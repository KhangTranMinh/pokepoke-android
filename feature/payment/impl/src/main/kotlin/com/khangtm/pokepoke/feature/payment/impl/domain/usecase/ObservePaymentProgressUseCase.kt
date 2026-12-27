package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.PaymentRepository
import com.khangtm.pokepoke.feature.payment.impl.domain.userId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** The payments of whoever is signed in now; nothing when signed out. */
internal interface ObservePaymentProgressUseCase {
    operator fun invoke(): Flow<AppResult<PaymentProgress>>
}

internal class ObservePaymentProgressUseCaseImpl @Inject constructor(
    private val repository: PaymentRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ObservePaymentProgressUseCase {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun invoke(): Flow<AppResult<PaymentProgress>> =
        observeAuthState().map { it.userId() }.distinctUntilChanged().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(AppResult.Success(PaymentProgress()))
            } else {
                repository.observeProgress(userId).toAppResult()
            }
        }
}
