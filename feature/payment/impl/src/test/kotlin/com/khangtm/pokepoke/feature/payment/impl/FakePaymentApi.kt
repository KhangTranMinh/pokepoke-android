package com.khangtm.pokepoke.feature.payment.impl

import com.khangtm.pokepoke.feature.payment.impl.data.remote.BenefitDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.CreditPackDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentBody
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentCheckoutDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentResponseDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PlanDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentApi
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentCatalogDto
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** The server in memory: [status] is what the payment answers now; records every request. */
internal class FakePaymentApi : PaymentApi {
    val created = mutableListOf<PaymentBody>()
    val asked = mutableListOf<String>()

    var status = "pending"
    var plans = listOf(PlanDto("monthly", JsonPrimitive(99_000)), PlanDto("yearly", JsonPrimitive(990_000)))
    var benefits = emptyList<BenefitDto>()
    /** The product `GET payment` answers about. */
    var productId = "credit_300"

    /** The product `POST order` answers with, when not the one asked for. */
    var answeredProductId: String? = null

    /** Thrown by the next calls while set. */
    var failWith: Exception? = null

    /** When set, `GET payment` waits for it. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun catalog(): PaymentCatalogDto {
        failWith?.let { throw it }
        return PaymentCatalogDto(
            listOf(CreditPackDto("credit_100", 100, 10_000), CreditPackDto("credit_300", 300, 25_000)),
            plans,
            benefits,
        )
    }

    override suspend fun createPayment(body: PaymentBody): PaymentCheckoutDto {
        created += body
        failWith?.let { throw it }
        val id = "pay-" + created.map { it.requestId }.distinct().size
        return PaymentCheckoutDto(payment(id, answeredProductId ?: body.productId), "https://pay.example/$id")
    }

    override suspend fun payment(id: String): PaymentResponseDto {
        asked += id
        gate?.await()
        failWith?.let { throw it }
        return PaymentResponseDto(payment(id, productId))
    }

    private fun payment(id: String, productId: String) =
        PaymentDto(id, productId, status, creditBalance = 420.takeIf { status == "succeeded" })

    companion object {
        val offline: Exception get() = IOException("offline")

        /** [errorCode] is the whole body: the harness reads it back as the code. */
        fun http(code: Int, errorCode: String = ""): Exception =
            HttpException(Response.error<Any>(code, errorCode.toResponseBody()))
    }
}
