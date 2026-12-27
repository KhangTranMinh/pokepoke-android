package com.khangtm.pokepoke.feature.shop.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.shop.impl.data.remote.TransactionApi
import com.khangtm.pokepoke.feature.shop.impl.data.remote.TransactionDto
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.shop.impl.domain.model.ShopTransaction
import com.khangtm.pokepoke.feature.shop.impl.domain.model.TransactionKind
import com.khangtm.pokepoke.feature.shop.impl.domain.model.TransactionPage
import com.khangtm.pokepoke.feature.shop.impl.domain.model.TransactionStatus
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.TransactionRepository
import java.time.Instant
import javax.inject.Inject

internal class TransactionRepositoryImpl @Inject constructor(
    private val api: TransactionApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : TransactionRepository {

    override suspend fun getTransactions(cursor: String?): DataResult<TransactionPage> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val page = api.transactions(cursor, PAGE_SIZE)
            TransactionPage(page.items.map { it.toTransaction() }, page.nextCursor)
        }

    /** A kind, status or failure code from a newer server keeps the line. */
    private fun TransactionDto.toTransaction() = ShopTransaction(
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
