package com.khangtm.pokepoke.feature.heartbeat.impl.data.local

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import java.util.UUID
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InstallationIdProviderImplTest {

    private val storeFactory = FakeKeyValueStoreFactory()

    /** The names are spelled out: an existing install keeps its id only while they stay what T29 wrote. */
    private val store = storeFactory.create("heartbeat")

    private fun provider() = InstallationIdProviderImpl(storeFactory)

    @Test
    fun `an id written by an earlier version of the app is kept`() = runTest {
        store.putString("installation_id", "0b7f3c1e-1111-4222-8333-444455556666")

        assertEquals(DataResult.Success("0b7f3c1e-1111-4222-8333-444455556666"), provider().get())
        assertEquals("0b7f3c1e-1111-4222-8333-444455556666", store.observeString("installation_id").first())
    }

    @Test
    fun `a new install gets one UUID v4, also for callers at the same time, and the next process reads it`() = runTest {
        val provider = provider()

        val ids = List(5) { async { provider.get() } }.awaitAll().toSet()

        val id = (ids.single() as DataResult.Success).value
        assertEquals(4, UUID.fromString(id).version())
        assertEquals(DataResult.Success(id), provider().get())
    }

    @Test
    fun `a storage error is a failure and the next call reads again`() = runTest {
        val provider = provider()
        store.failWith = IllegalStateException("disk")

        assertTrue((provider.get() as DataResult.Failure).error is DataError.Local.Read)
        store.failWith = null

        assertTrue(provider.get() is DataResult.Success)
    }

    @Test
    fun `answers from memory after the first read`() = runTest {
        val provider = provider()
        val first = provider.get()
        store.failWith = IllegalStateException("disk")

        assertEquals(first, provider.get())
    }
}
