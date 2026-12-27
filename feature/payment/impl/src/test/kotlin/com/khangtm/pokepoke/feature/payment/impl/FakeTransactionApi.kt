package com.khangtm.pokepoke.feature.payment.impl

import com.khangtm.pokepoke.feature.payment.impl.data.remote.TransactionApi
import com.khangtm.pokepoke.feature.payment.impl.data.remote.TransactionDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.TransactionPageDto
import kotlinx.coroutines.CompletableDeferred

/** The history on the server, one page per cursor (null = the first); records every cursor asked. */
internal class FakeTransactionApi : TransactionApi {
    val calls = mutableListOf<String?>()
    val types = mutableListOf<String>()
    val pages = mutableMapOf<String?, TransactionPageDto>(null to TransactionPageDto(emptyList()))

    /** Thrown by the next calls while set. */
    var failWith: Exception? = null

    /** When set, every call waits for it, and then answers what was true when it was made. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun transactions(type: String, cursor: String?, limit: Int): TransactionPageDto {
        calls += cursor
        types += type
        failWith?.let { throw it }
        val page = pages.getValue(cursor)
        gate?.await()
        return page
    }

    fun page(cursor: String?, vararg ids: String, next: String? = null) {
        pages[cursor] = TransactionPageDto(ids.map { line(it) }, next)
    }

    companion object {
        fun line(id: String, kind: String = "topup", status: String = "succeeded") = TransactionDto(
            id = id,
            kind = kind,
            productId = "credit_300",
            amountVnd = 25_000,
            status = status,
            credits = 300,
            createdAt = "2027-02-20T08:01:05Z",
        )
    }
}
