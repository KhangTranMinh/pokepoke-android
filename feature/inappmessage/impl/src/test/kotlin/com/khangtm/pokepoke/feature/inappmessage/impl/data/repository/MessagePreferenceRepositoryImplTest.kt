package com.khangtm.pokepoke.feature.inappmessage.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MessagePreferenceRepositoryImplTest {

    private val server = MockWebServer()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun repository() = MessagePreferenceRepositoryImpl(
        createTestApiServiceFactory(server.url("/").toString(), emptySet()).create(),
        HttpErrorCodeParser.None,
    )

    private fun enqueue(code: Int, body: String = "") =
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())

    @Test
    fun `reads and saves the choice`() = runBlocking {
        enqueue(200, """{"promotions":true}""")
        enqueue(200, """{"promotions":false}""")

        assertEquals(DataResult.Success(true), repository().getPromotions())
        assertEquals(DataResult.Success(false), repository().setPromotions(false))

        assertEquals("GET /v1/me/message-preferences", server.takeRequest().let { "${it.method} ${it.url.encodedPath}" })
        val put = server.takeRequest()
        assertEquals("PUT", put.method)
        assertEquals("""{"promotions":false}""", put.body?.utf8())
    }

    @Test
    fun `a server error is a failure`() = runBlocking {
        enqueue(500)

        assertTrue(repository().setPromotions(true) is DataResult.Failure)
    }
}
