package com.khangtm.pokepoke.feature.payment.impl.domain

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.payment.impl.PaymentHarness
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PaymentSessionCleanerTest {

    @Test
    fun `the pending payment is removed when the session ends`() = runTest {
        val payments = PaymentHarness()
        payments.start("r1", "credit_300")

        PaymentSessionCleaner(payments.repository, payments.subscriptions).clear()

        assertEquals(DataResult.Success(null), payments.repository.getPending("u1"))
    }
}
