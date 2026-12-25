package com.khangtm.pokepoke.feature.appupdate.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.appupdate.impl.data.local.AppUpdateMemory
import com.khangtm.pokepoke.feature.appupdate.impl.data.remote.AppConfigApi
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.AppConfig
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppUpdateRepositoryImplTest {

    private val server = MockWebServer()
    private val stores = FakeKeyValueStoreFactory()
    private val memory = AppUpdateMemory()
    private lateinit var repository: AppUpdateRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = createTestApiServiceFactory(server.url("/").toString()).create<AppConfigApi>()
        repository = AppUpdateRepositoryImpl(stores, api, memory, HttpErrorCodeParser.None)
    }

    @After
    fun tearDown() = server.close()

    private fun respond(code: Int, body: String) = server.enqueue(MockResponse.Builder().code(code).body(body).build())

    private fun config() = runBlocking { repository.observeConfig().first() }

    @Test
    fun `refresh asks for the android config and publishes it`() = runBlocking {
        respond(200, """{"platform":"android","minVersion":"1.6.0","latestVersion":null,"updateUrl":null}""")

        assertEquals(DataResult.Success(Unit), repository.refreshConfig())

        assertEquals("/v1/app-config?platform=android", server.takeRequest().target)
        assertEquals(DataResult.Success(AppConfig("1.6.0", null, null)), config())
    }

    @Test
    fun `a failed refresh is a Failure and publishes nothing`() = runBlocking {
        respond(404, "{}")
        respond(500, "{}")
        respond(200, "<html>")

        assertEquals(DataResult.Failure(DataError.NotFound), repository.refreshConfig())
        assertEquals(DataResult.Failure(DataError.Network.Http(500)), repository.refreshConfig())
        val parse = repository.refreshConfig() as DataResult.Failure
        assertTrue(parse.error is DataError.Network.Parse)
        assertEquals(DataResult.Success(null), config())
    }

    @Test
    fun `no connection is a Failure`() = runBlocking {
        server.close()

        assertEquals(DataResult.Failure(DataError.Network.NoConnection), repository.refreshConfig())
    }

    @Test
    fun `the dismissed version is stored`() = runBlocking {
        assertEquals(DataResult.Success(null), repository.observeDismissedVersion().first())

        repository.dismissVersion("1.7.0")

        assertEquals(DataResult.Success("1.7.0"), repository.observeDismissedVersion().first())
    }

    @Test
    fun `storage errors are Local failures`() = runBlocking {
        stores.create(AppUpdateRepositoryImpl.STORE_NAME).failWith = RuntimeException("disk")

        assertTrue((repository.dismissVersion("1.7.0") as DataResult.Failure).error is DataError.Local.Write)
        val read = repository.observeDismissedVersion().first() as DataResult.Failure
        assertTrue(read.error is DataError.Local.Read)
    }
}
