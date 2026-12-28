package com.khangtm.pokepoke.feature.payment.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionPage
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType

internal fun interface TransactionRepository {
    suspend fun getTransactions(type: TransactionType, cursor: String?): DataResult<TransactionPage>
}
