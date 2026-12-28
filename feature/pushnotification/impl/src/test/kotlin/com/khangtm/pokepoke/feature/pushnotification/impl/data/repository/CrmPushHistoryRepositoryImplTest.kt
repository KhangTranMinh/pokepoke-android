package com.khangtm.pokepoke.feature.pushnotification.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CrmPushHistoryRepositoryImplTest {

    private val stores = FakeKeyValueStoreFactory()

    private fun repository() = CrmPushHistoryRepositoryImpl(stores)

    private val yes = DataResult.Success(true)
    private val no = DataResult.Success(false)

    @Test
    fun `a message is new only once, also after a restart`() = runTest {
        assertEquals(yes, repository().markReceived("a"))
        assertEquals(no, repository().markReceived("a"))
        assertEquals(yes, repository().markOpened("a"))
        assertEquals(no, repository().markOpened("a"))
    }

    @Test
    fun `only the last ids are kept`() = runTest {
        val repository = repository()
        for (i in 0..CrmPushHistoryRepositoryImpl.LIMIT) repository.markReceived("id-$i")

        assertEquals(no, repository.markReceived("id-1"))
        assertEquals(yes, repository.markReceived("id-0"))
    }
}
