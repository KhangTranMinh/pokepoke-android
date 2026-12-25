package com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.FakeAppUpdateRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshAppConfigUseCaseTest {

    @Test
    fun `passes on the result of the repository`() = runTest {
        val repository = FakeAppUpdateRepository()
        val useCase = RefreshAppConfigUseCaseImpl(repository)
        assertEquals(AppResult.Success(Unit), useCase())

        repository.refreshResult = DataResult.Failure(DataError.Network.NoConnection)
        assertEquals(AppResult.Failure(AppError.NoConnection), useCase())
    }
}
