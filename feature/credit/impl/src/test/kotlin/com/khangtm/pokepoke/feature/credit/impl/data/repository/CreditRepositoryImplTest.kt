package com.khangtm.pokepoke.feature.credit.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.impl.data.remote.CreditApi
import com.khangtm.pokepoke.feature.credit.impl.data.remote.CreditDto
import com.khangtm.pokepoke.feature.credit.impl.data.remote.CreditEntriesDto
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditReason
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreditRepositoryImplTest {

    private val storeFactory = FakeKeyValueStoreFactory()
    private val store = storeFactory.create(CreditRepositoryImpl.STORE_NAME)
    private val server = MockWebServer().apply { start() }

    @After
    fun tearDown() {
        server.close()
    }

    private fun repository(api: CreditApi) = CreditRepositoryImpl(storeFactory, api, HttpErrorCodeParser.None)

    private fun httpRepository() = repository(createTestApiServiceFactory(server.url("/").toString()).create<CreditApi>())

    /** Every balance request waits until the test answers it. */
    private class HeldApi : CreditApi {
        val calls = mutableListOf<CompletableDeferred<CreditDto>>()
        override suspend fun balance(): CreditDto = CompletableDeferred<CreditDto>().also { calls += it }.await()
        override suspend fun entries(cursor: String?, limit: Int): CreditEntriesDto = error("not used")
    }

    private fun respond(body: String, code: Int = 200) {
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())
    }

    private suspend fun CreditRepositoryImpl.balance(userId: String = "u1") = observeBalance(userId).first()

    private fun success(balance: Int, isStale: Boolean = false) = DataResult.Success(CreditBalance(balance, isStale))

    @Test
    fun `loads v1 me credit and saves the number of the server`() = runTest {
        respond("""{"balance":20,"updatedAt":"2026-12-28T08:00:00Z"}""")
        val repository = httpRepository()

        assertEquals(DataResult.Success(Unit), repository.refreshBalance { "u1" })

        assertEquals("/v1/me/credit", server.takeRequest().url.encodedPath)
        assertEquals(success(20), repository.balance())
    }

    @Test
    fun `decodes the examples of api md`() = runTest {
        respond(example("backend_credit.json"))
        respond(example("backend_credit_entries.json"))
        val repository = httpRepository()

        repository.refreshBalance { "u1" }
        val page = (repository.getEntries(null) as DataResult.Success).value

        assertEquals(success(20), repository.balance())
        fun entry(id: Long, amount: Int, after: Int, reason: CreditReason, at: String) =
            CreditEntry(id, amount, after, reason, Instant.parse(at).toEpochMilli())
        assertEquals(
            listOf(
                entry(42, 50, 70, CreditReason.ADMIN_ADJUST, "2026-12-28T09:00:00Z"),
                entry(17, 20, 20, CreditReason.WELCOME, "2026-12-28T08:00:00Z"),
            ),
            page.entries,
        )
        assertNull(page.nextCursor)
    }

    private fun example(name: String) = requireNotNull(javaClass.classLoader?.getResource(name)).readText()

    @Test
    fun `the saved balance is never shown to another user`() = runTest {
        val repository = httpRepository()
        repository.updateBalance(70) { "u1" }

        assertEquals(DataResult.Success(null), repository.balance("u2"))
    }

    @Test
    fun `a failed load keeps the saved number and marks it stale, the next success clears the mark`() = runTest {
        val repository = httpRepository()
        repository.updateBalance(70) { "u1" }
        respond("""{"error":{"code":"internal_error","message":"x","requestId":"r"}}""", code = 500)

        val result = repository.refreshBalance { "u1" }

        assertEquals(DataResult.Failure(DataError.Network.Http(500)), result)
        assertEquals(success(70, isStale = true), repository.balance())

        respond("""{"balance":75}""")
        repository.refreshBalance { "u1" }
        assertEquals(success(75), repository.balance())
    }

    @Test
    fun `offline keeps the saved number and marks it stale`() = runTest {
        val repository = httpRepository()
        repository.updateBalance(70) { "u1" }
        server.close()

        val result = repository.refreshBalance { "u1" }

        assertEquals(DataResult.Failure(DataError.Network.NoConnection), result)
        assertEquals(success(70, isStale = true), repository.balance())
    }

    @Test
    fun `signed out nothing is requested or saved`() = runTest {
        val repository = httpRepository()

        assertEquals(DataResult.Success(Unit), repository.refreshBalance { null })
        assertEquals(DataResult.Success(Unit), repository.updateBalance(5) { null })

        assertEquals(0, server.requestCount)
        assertEquals(emptyMap<String, Any>(), store.observeAll().first())
    }

    @Test
    fun `an answer that arrives after logout is dropped`() = runTest {
        val api = HeldApi()
        val repository = repository(api)
        val refresh = async { repository.refreshBalance { "u1" } }
        runCurrent()

        repository.clear()
        api.calls.single().complete(CreditDto(20))

        assertEquals(DataResult.Success(Unit), refresh.await())
        assertEquals(emptyMap<String, Any>(), store.observeAll().first())
    }

    @Test
    fun `a failure that arrives after logout does not mark the next user's balance`() = runTest {
        val api = HeldApi()
        val repository = repository(api)
        val refresh = async { repository.refreshBalance { "u1" } }
        runCurrent()

        repository.clear()
        repository.updateBalance(9) { "u2" }
        api.calls.single().completeExceptionally(IOException("late"))
        refresh.await()

        assertEquals(success(9), repository.balance("u2"))
    }

    @Test
    fun `an older load does not overwrite a newer balance`() = runTest {
        val api = HeldApi()
        val repository = repository(api)
        val refresh = async { repository.refreshBalance { "u1" } }
        runCurrent()

        repository.updateBalance(30) { "u1" }
        api.calls.single().complete(CreditDto(20))
        refresh.await()

        assertEquals(success(30), repository.balance())
    }

    @Test
    fun `of two loads only the answer of the newer one is kept`() = runTest {
        val api = HeldApi()
        val repository = repository(api)
        val first = async { repository.refreshBalance { "u1" } }
        runCurrent()
        val second = async { repository.refreshBalance { "u1" } }
        runCurrent()

        api.calls[1].complete(CreditDto(25))
        api.calls[0].complete(CreditDto(20))
        first.await()
        second.await()

        assertEquals(success(25), repository.balance())
    }

    @Test
    fun `clear removes the saved balance`() = runTest {
        val repository = httpRepository()
        repository.updateBalance(70) { "u1" }

        assertEquals(DataResult.Success(Unit), repository.clear())

        assertEquals(DataResult.Success(null), repository.balance())
    }

    @Test
    fun `storage errors are local errors`() = runTest {
        val repository = httpRepository()
        store.failWith = IOException("disk")

        assertTrue((repository.updateBalance(1) { "u1" } as DataResult.Failure).error is DataError.Local.Write)
        assertTrue((repository.clear() as DataResult.Failure).error is DataError.Local.Write)
        assertTrue((repository.balance() as DataResult.Failure).error is DataError.Local.Read)
        respond("""{"balance":20}""")
        assertTrue((repository.refreshBalance { "u1" } as DataResult.Failure).error is DataError.Local.Write)
    }

    @Test
    fun `entries are mapped and an unknown reason is OTHER`() = runTest {
        respond(
            """{"items":[
                {"id":42,"amount":50,"balanceAfter":70,"reason":"admin_adjust","createdAt":"2026-12-28T09:00:00Z"},
                {"id":41,"amount":-1,"balanceAfter":20,"reason":"teleport","createdAt":"2026-12-28T08:30:00.500Z"},
                {"id":40,"amount":1,"balanceAfter":21,"reason":"other","createdAt":"2026-12-28T08:00:00Z"}
            ],"nextCursor":null}""",
        )

        val page = (httpRepository().getEntries(null) as DataResult.Success).value

        val request = server.takeRequest()
        assertEquals("/v1/me/credit/entries", request.url.encodedPath)
        assertEquals("20", request.url.queryParameter("limit"))
        assertNull(request.url.queryParameter("cursor"))
        assertEquals(
            CreditEntry(42, 50, 70, CreditReason.ADMIN_ADJUST, Instant.parse("2026-12-28T09:00:00Z").toEpochMilli()),
            page.entries[0],
        )
        assertEquals(listOf(CreditReason.ADMIN_ADJUST, CreditReason.OTHER, CreditReason.OTHER), page.entries.map { it.reason })
        assertNull(page.nextCursor)
    }

    @Test
    fun `every reason of the api is known`() = runTest {
        val reasons = listOf(
            "welcome", "admin_adjust", "quiz_correct", "quiz_retry_correct", "chatbot_question", "reward_redeem",
            "topup", "refund",
        )
        val items = reasons.withIndex().joinToString(",") { (index, reason) ->
            """{"id":$index,"amount":1,"balanceAfter":1,"reason":"$reason","createdAt":"2026-12-28T08:00:00Z"}"""
        }
        respond("""{"items":[$items],"nextCursor":null}""")

        val page = (httpRepository().getEntries(null) as DataResult.Success).value

        assertEquals(CreditReason.entries - CreditReason.OTHER, page.entries.map { it.reason })
    }

    @Test
    fun `the cursor goes back to the server unchanged`() = runTest {
        val cursor = "eyJpZCI6MTd9+/=&x %2F"
        respond("""{"items":[],"nextCursor":"$cursor"}""")
        respond("""{"items":[],"nextCursor":null}""")
        val repository = httpRepository()

        val first = (repository.getEntries(null) as DataResult.Success).value
        repository.getEntries(first.nextCursor)

        server.takeRequest()
        assertEquals(cursor, server.takeRequest().url.queryParameter("cursor"))
    }

    @Test
    fun `a bad response is a parse error and a bad date an unexpected one`() = runTest {
        respond("""{"nope":1}""")
        respond("""{"items":[{"id":1,"amount":1,"balanceAfter":1,"reason":"welcome","createdAt":"yesterday"}]}""")
        val repository = httpRepository()

        assertTrue((repository.getEntries(null) as DataResult.Failure).error is DataError.Network.Parse)
        assertTrue(repository.getEntries(null) is DataResult.Failure)
    }
}
