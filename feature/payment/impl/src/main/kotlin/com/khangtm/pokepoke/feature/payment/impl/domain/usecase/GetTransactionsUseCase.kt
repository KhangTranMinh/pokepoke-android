package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionPage
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.TransactionRepository
import javax.inject.Inject

/** One page of the history; [cursor] is what the previous page gave. */
internal fun interface GetTransactionsUseCase {
    suspend operator fun invoke(cursor: String?): AppResult<TransactionPage>
}

internal class GetTransactionsUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : GetTransactionsUseCase {
    override suspend fun invoke(cursor: String?): AppResult<TransactionPage> =
        repository.getTransactions(cursor).toAppResult()
}
