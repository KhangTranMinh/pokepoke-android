package com.khangtm.pokepoke.feature.payment.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.payment.impl.data.remote.TransactionApi
import com.khangtm.pokepoke.feature.payment.impl.data.remote.TransactionDto
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentTransaction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionKind
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionPage
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.TransactionRepository
import java.time.Instant
import javax.inject.Inject

internal class TransactionRepositoryImpl @Inject constructor(
    private val api: TransactionApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : TransactionRepository {

    override suspend fun getTransactions(type: TransactionType, cursor: String?): DataResult<TransactionPage> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val page = api.transactions(type.name.lowercase(), cursor, PAGE_SIZE)
            TransactionPage(page.items.map { it.toTransaction() }, page.nextCursor)
        }

    /** A kind, status or failure code from a newer server keeps the line. */
    private fun TransactionDto.toTransaction() = PaymentTransaction(
        id = id,
        kind = TransactionKind.entries.firstOrNull { it.name.lowercase() == kind } ?: TransactionKind.OTHER,
        productId = productId,
        amountVnd = amountVnd,
        status = TransactionStatus.entries.firstOrNull { it.name.lowercase() == status } ?: TransactionStatus.UNKNOWN,
        failure = failureCode?.let { code ->
            PaymentFailure.entries.firstOrNull { it.name.lowercase() == code } ?: PaymentFailure.OTHER
        },
        cardLast4 = cardLast4,
        credits = credits,
        periodStart = periodStart?.let(Instant::parse),
        periodEnd = periodEnd?.let(Instant::parse),
        createdAt = Instant.parse(createdAt),
    )

    internal companion object {
        const val PAGE_SIZE = 20
    }
}
