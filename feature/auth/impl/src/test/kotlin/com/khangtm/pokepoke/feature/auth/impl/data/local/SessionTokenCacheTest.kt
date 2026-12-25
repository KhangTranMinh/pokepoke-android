package com.khangtm.pokepoke.feature.auth.impl.data.local

import com.khangtm.pokepoke.core.securestorage.api.FakeSecureStorageFactory
import com.khangtm.pokepoke.feature.auth.impl.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionTokenCacheTest {

    private val factory = FakeSecureStorageFactory()
    private val store = factory.create(AuthRepositoryImpl.STORE_NAME)
    private val cache = SessionTokenCache(factory)
    private val first = SessionTokens("a1", "r1")
    private val second = SessionTokens("a2", "r2")

    private fun seed() = runBlocking {
        store.put(AuthRepositoryImpl.KEY_ACCESS_TOKEN, "a1")
        store.put(AuthRepositoryImpl.KEY_REFRESH_TOKEN, "r1")
    }

    @Test
    fun `reads the stored tokens once and then answers from memory`() {
        seed()
        assertEquals(first, cache.current()?.tokens)

        store.failWith = IllegalStateException("must not be read again")
        assertEquals(first, cache.current()?.tokens)
    }

    @Test
    fun `no stored tokens or only a legacy token is null`() {
        runBlocking { store.put(AuthRepositoryImpl.KEY_LEGACY_TOKEN, "old") }

        assertNull(cache.current())
    }

    @Test
    fun `a storage error reads as signed out and is retried on the next call`() {
        seed()
        store.failWith = IllegalStateException("decrypt")
        assertNull(cache.current())

        store.failWith = null
        assertEquals(first, cache.current()?.tokens)
    }

    @Test
    fun `a new session changes the generation, a rotation does not`() {
        cache.set(first)
        val generation = cache.current()?.generation

        assertTrue(cache.rotate("r1", second))
        assertEquals(TokenSnapshot(second, checkNotNull(generation)), cache.current())

        cache.set(first)
        assertEquals(generation + 1, cache.current()?.generation)
    }

    @Test
    fun `rotate is ignored after a sign-out or another login`() {
        cache.set(null)
        assertFalse(cache.rotate("r1", second))
        assertNull(cache.current())

        cache.set(SessionTokens("b", "rb"))
        assertFalse(cache.rotate("r1", second))
        assertEquals("rb", cache.cachedRefreshToken())
    }

    @Test
    fun `clearing only succeeds once and only for the current token`() {
        cache.set(first)
        assertFalse(cache.clearIfAccessToken("other"))
        assertTrue(cache.clearIfAccessToken("a1"))
        assertFalse(cache.clearIfAccessToken("a1"))

        cache.set(second)
        assertFalse(cache.clearIfRefreshToken("r1"))
        assertTrue(cache.clearIfRefreshToken("r2"))
        assertNull(cache.current())
    }
}
