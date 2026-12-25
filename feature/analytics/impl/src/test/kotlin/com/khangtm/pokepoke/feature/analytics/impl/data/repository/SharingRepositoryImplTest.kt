package com.khangtm.pokepoke.feature.analytics.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.analytics.impl.data.local.UsageSessionIdProviderImpl
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SharingRepositoryImplTest {

    private val repository = SharingRepositoryImpl(FakeKeyValueStoreFactory())
    private val session = UsageSession()
    private val provider = UsageSessionIdProviderImpl(repository, session)

    @Test
    fun `sharing is on until the user turns it off`() = runTest {
        assertEquals(DataResult.Success(true), repository.isEnabled())

        repository.setEnabled(false)

        assertEquals(DataResult.Success(false), repository.isEnabled())
        assertEquals(DataResult.Success(false), repository.observeEnabled().first())
    }

    @Test
    fun `the header value is the session id while sharing is on`() = runTest {
        val first = (provider.get() as DataResult.Success).value
        assertEquals(session.id(), first)

        session.renew()
        assertNotEquals(first, (provider.get() as DataResult.Success).value)

        repository.setEnabled(false)
        assertNull((provider.get() as DataResult.Success).value)
    }
}
