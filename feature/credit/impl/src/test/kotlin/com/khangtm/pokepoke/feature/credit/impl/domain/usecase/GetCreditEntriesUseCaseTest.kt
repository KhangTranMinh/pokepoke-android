package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCreditEntriesUseCaseTest {

    private val repository = FakeCreditRepository()
    private val getEntries = GetCreditEntriesUseCaseImpl(repository)

    @Test
    fun `passes the cursor and returns the page or the error`() = runTest {
        assertEquals(AppResult.Success(CreditPage(emptyList(), null)), getEntries("abc"))
        repository.page = DataResult.Failure(DataError.NotFound)
        assertEquals(AppResult.Failure(AppError.NotFound), getEntries(null))

        assertEquals(listOf("abc", null), repository.cursors)
    }
}
