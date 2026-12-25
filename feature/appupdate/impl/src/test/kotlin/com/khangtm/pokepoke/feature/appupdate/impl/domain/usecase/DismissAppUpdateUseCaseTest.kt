package com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.FakeAppUpdateRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DismissAppUpdateUseCaseTest {

    @Test
    fun `stores the dismissed version`() = runTest {
        val repository = FakeAppUpdateRepository()

        val result = DismissAppUpdateUseCaseImpl(repository)("1.7.0")

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(DataResult.Success("1.7.0"), repository.dismissed.value)
    }
}
