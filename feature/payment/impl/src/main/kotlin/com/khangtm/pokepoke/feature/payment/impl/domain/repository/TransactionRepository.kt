package com.khangtm.pokepoke.feature.payment.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionPage

internal fun interface TransactionRepository {
    suspend fun getTransactions(cursor: String?): DataResult<TransactionPage>
}
