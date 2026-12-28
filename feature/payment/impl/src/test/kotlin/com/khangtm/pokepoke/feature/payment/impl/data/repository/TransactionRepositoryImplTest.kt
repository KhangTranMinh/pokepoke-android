package com.khangtm.pokepoke.feature.payment.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.feature.payment.impl.FakeTransactionApi
import com.khangtm.pokepoke.feature.payment.impl.data.remote.TransactionPageDto
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionKind
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionPage
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionRepositoryImplTest {

    private val api = FakeTransactionApi()
    private val repository = TransactionRepositoryImpl(api, HttpErrorCodeParser { null })

    private suspend fun read(json: String): TransactionPage {
        api.pages[null] = Json { ignoreUnknownKeys = true }.decodeFromString<TransactionPageDto>(json)
        return (repository.getTransactions(TransactionType.TOPUP, null) as DataResult.Success).value
    }

    private fun item(id: String, rest: String) =
        """{"id":"$id","productId":"credit_300","createdAt":"2027-02-20T08:01:05Z",$rest}"""

    @Test
    fun `a failed top up keeps the credits of its pack but changed no credit`() = runTest {
        val rest = """"kind":"topup","amountVnd":25000,"status":"failed","failureCode":"insufficient_funds",
            "cardLast4":"0806","credits":300,"periodStart":null,"periodEnd":null"""

        val line = read("""{"items":[${item("a", rest)}],"nextCursor":"c2"}""").items.single()

        assertEquals(TransactionStatus.FAILED, line.status)
        assertEquals(PaymentFailure.INSUFFICIENT_FUNDS, line.failure)
        assertEquals(300, line.credits)
        assertNull(line.creditChange)
    }

    @Test
    fun `a refund has a negative amount and takes credit back`() = runTest {
        val rest = """"kind":"refund","amountVnd":-25000,"status":"succeeded","credits":-300"""

        val line = read("""{"items":[${item("a", rest)}],"nextCursor":null}""").items.single()

        assertEquals(TransactionKind.REFUND, line.kind)
        assertEquals(-25_000, line.amountVnd)
        assertEquals(-300, line.creditChange)
    }

    @Test
    fun `unknown kinds, statuses, failure codes and fields keep the page whole`() = runTest {
        val odd = """"kind":"gift","amountVnd":1,"status":"pending_review","failureCode":"new_code","extra":1"""
        val plan = """"kind":"subscription_renewal","amountVnd":99000,"status":"succeeded","credits":null,
            "periodStart":"2027-02-20T08:01:00Z","periodEnd":"2027-03-20T08:01:00Z""""

        val page = read("""{"items":[${item("a", odd)},${item("b", plan)}],"nextCursor":"c2"}""")

        assertEquals(listOf(TransactionKind.OTHER, TransactionKind.SUBSCRIPTION_RENEWAL), page.items.map { it.kind })
        assertEquals(TransactionStatus.UNKNOWN, page.items.first().status)
        assertEquals(PaymentFailure.OTHER, page.items.first().failure)
        assertNull(page.items.first().creditChange)
        assertEquals("c2", page.nextCursor)
    }

    @Test
    fun `the cursor is sent back as it was, and a lost connection is a failure`() = runTest {
        api.page("opaque+/=", "a")

        repository.getTransactions(TransactionType.SUBSCRIPTION, "opaque+/=")
        api.failWith = IOException()
        val failed = repository.getTransactions(TransactionType.TOPUP, null)

        assertEquals(listOf("opaque+/=", null), api.calls)
        assertEquals(listOf("subscription", "topup"), api.types)
        assertTrue(failed is DataResult.Failure)
    }
}
