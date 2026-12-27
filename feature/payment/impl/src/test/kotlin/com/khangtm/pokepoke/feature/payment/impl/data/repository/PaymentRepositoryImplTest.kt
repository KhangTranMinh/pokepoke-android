package com.khangtm.pokepoke.feature.payment.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentCheckout
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** The wire of backend `docs/api.md` §19.1, §19.2 on a `MockWebServer`. */
class PaymentRepositoryImplTest {

    private val server = MockWebServer()
    private val stores = FakeKeyValueStoreFactory()
    private lateinit var repository: PaymentRepositoryImpl

    @Before
    fun start() {
        server.start()
        val factory = createTestApiServiceFactory(server.url("/").toString(), emptySet())
        repository = PaymentRepositoryImpl(stores, factory.create(), HttpErrorCodeParser.None)
    }

    @After
    fun stop() = server.close()

    private fun enqueue(body: String, code: Int = 200) =
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())

    private fun payment(status: String, extra: String = "") =
        """{"id":"p1","productId":"credit_300","amountVnd":25000,"status":"$status"$extra,
            "createdAt":"2027-01-20T08:00:00Z","expiresAt":"2027-01-20T08:15:00Z"}"""

    @Test
    fun `only the credit packs of the catalog are read`() = runBlocking {
        enqueue(
            """{"creditPacks":[{"id":"credit_100","credits":100,"priceVnd":10000}],
                "plans":[{"id":"monthly","period":"month","priceVnd":99000}],"benefits":[]}""",
        )

        assertEquals(DataResult.Success(listOf(CreditPack("credit_100", 100, 10_000))), repository.getCreditPacks())
        assertEquals("/v1/payments/products", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `a purchase sends the requestId and the product, never a price`() = runBlocking {
        enqueue("""{"payment":${payment("pending")},"checkoutUrl":"https://x/pay/abc"}""", 201)

        val result = repository.createPayment("11111111-1111-1111-1111-111111111111", "credit_300")

        assertEquals(
            DataResult.Success(
                PaymentCheckout(Payment("p1", "credit_300", PaymentStatus.PENDING, null, null), "https://x/pay/abc"),
            ),
            result,
        )
        val request = server.takeRequest()
        assertEquals("POST /v1/payments/orders HTTP/1.1", request.requestLine)
        assertEquals(
            """{"requestId":"11111111-1111-1111-1111-111111111111","productId":"credit_300"}""",
            request.body?.utf8(),
        )
    }

    @Test
    fun `statuses and failure codes, known and unknown`() = runBlocking {
        enqueue("""{"payment":${payment("succeeded", ",\"lastFailureCode\":null,\"creditBalance\":420")}}""")
        enqueue("""{"payment":${payment("pending", ",\"lastFailureCode\":\"otp_failed\"")}}""")
        enqueue("""{"payment":${payment("something_new", ",\"lastFailureCode\":\"new_code\"")}}""")

        val answers = (1..3).map { (repository.getPayment("p1") as DataResult.Success).value }

        assertEquals(
            listOf(PaymentStatus.SUCCEEDED, PaymentStatus.PENDING, PaymentStatus.PENDING),
            answers.map { it.status },
        )
        assertEquals(listOf(null, PaymentFailure.OTP_FAILED, PaymentFailure.OTHER), answers.map { it.failure })
        assertEquals(420, answers.first().creditBalance)
        assertEquals("/v1/payments/orders/p1", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `404 is NotFound, and a saved value that cannot be read counts as none`() = runBlocking {
        enqueue("{}", 404)
        assertEquals(DataResult.Failure(DataError.NotFound), repository.getPayment("p1"))

        stores.create(PaymentRepositoryImpl.STORE_NAME).putString(PaymentRepositoryImpl.KEY, "not json")

        assertEquals(DataResult.Success(null), repository.getPending("u1"))
    }
}
