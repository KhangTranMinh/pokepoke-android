package com.khangtm.pokepoke.feature.credit.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/** One page of the history; [cursor] is what the previous page gave, unchanged. */
internal fun interface GetCreditEntriesUseCase {
    suspend operator fun invoke(cursor: String?): AppResult<CreditPage>
}

internal class GetCreditEntriesUseCaseImpl @Inject constructor(
    private val repository: CreditRepository,
) : GetCreditEntriesUseCase {
    override suspend fun invoke(cursor: String?): AppResult<CreditPage> = repository.getEntries(cursor).toAppResult()
}
