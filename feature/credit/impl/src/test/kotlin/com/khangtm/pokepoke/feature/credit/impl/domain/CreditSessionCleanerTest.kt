package com.khangtm.pokepoke.feature.credit.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.FakeCreditRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CreditSessionCleanerTest {

    @Test
    fun `removes the saved balance`() = runTest {
        val repository = FakeCreditRepository()

        assertEquals(AppResult.Success(Unit), CreditSessionCleaner(repository).clear())
        assertEquals(1, repository.clearCount)
    }
}
