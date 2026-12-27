package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.crossplatform.impl.data.repository.HostRequestRepositoryImpl
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCaseImpl
import com.khangtm.pokepoke.collection_host.CollectionHostResponse
import com.khangtm.pokepoke.collection_host.CollectionNetworkException
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/** The collection page's `CollectionHostApi` down to the wire, on a `MockWebServer`. */
class PageCollectionHostApiTest {

    private val server = MockWebServer()
    private lateinit var hostApi: PageCollectionHostApi

    @Before
    fun start() {
        server.start()
        val factory = createTestApiServiceFactory(server.url("/").toString(), emptySet())
        hostApi = PageCollectionHostApi(
            SendHostRequestUseCaseImpl(HostRequestRepositoryImpl(factory.create(), HttpErrorCodeParser.None)),
        )
    }

    @After
    fun stop() = server.close()

    private fun send(method: String, path: String) = runBlocking { hostApi.send(method, path, null) }

    @Test
    fun `the cards of the server arrive unchanged, and so do HTTP errors`() {
        listOf(200, 401, 403, 500).forEach { code ->
            val body = """{"code":$code}"""
            server.enqueue(MockResponse.Builder().code(code).body(body).build())

            assertEquals(CollectionHostResponse(code, body), send("GET", "v1/me/rewards"))
            assertEquals("GET /v1/me/rewards HTTP/1.1", server.takeRequest().requestLine)
        }
    }

    @Test
    fun `anything else throws before any network call`() {
        listOf("GET" to "v1/rewards", "POST" to "v1/me/checkout", "GET" to "v1/me/sessions").forEach { (method, path) ->
            assertThrows(IllegalArgumentException::class.java) { send(method, path) }
        }
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `no network throws CollectionNetworkException`() {
        server.close()

        assertThrows(CollectionNetworkException::class.java) { send("GET", "v1/me/rewards") }
    }
}
