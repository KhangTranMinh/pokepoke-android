package com.khangtm.pokepoke.feature.chat.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.feature.chat.impl.data.remote.ChatApi
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatIntro
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatReply
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MESSAGE_ID = "b7c1d9a2-54b7-4b7e-9a53-1f0f7a1d2c33"

class ChatRepositoryImplTest {

    private val server = MockWebServer().apply { start() }

    @After
    fun tearDown() {
        server.close()
    }

    private val repository = ChatRepositoryImpl(
        createTestApiServiceFactory(server.url("/").toString()).create<ChatApi>(),
        HttpErrorCodeParser { body -> if ("feature_disabled" in body) "feature_disabled" else null },
    )

    private fun respond(body: String, code: Int = 200) {
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())
    }

    private fun example(name: String): String = checkNotNull(javaClass.getResource("/$name")).readText()

    private fun reply(bubbles: String = "[]", actions: String = "[]", intent: String = "x") = respond(
        """{"intent":"$intent","bubbles":$bubbles,"suggestions":[],"actions":$actions,""" +
            """"context":"","creditCost":0,"creditBalance":3}""",
    )

    private suspend fun send(context: String = ""): ChatReply =
        (repository.send(MESSAGE_ID, "Pikachu tiến hóa thành gì", context) as DataResult.Success).value

    @Test
    fun `decodes the intro of api md`() = runTest {
        respond(example("backend_chat_intro.json"))

        val intro = repository.getIntro()

        assertEquals("/v1/chat/intro", server.takeRequest().target)
        assertEquals(
            DataResult.Success(
                ChatIntro(
                    bubbles = listOf(ChatBubble.Text("Chào bạn! Mình là trợ lý Pokémon.")),
                    suggestions = listOf(
                        "Pikachu hệ gì?", "So sánh Pikachu và Raichu", "Pokémon hệ lửa", "Pokémon ngẫu nhiên",
                    ),
                    creditCost = 1,
                    creditBalance = 20,
                ),
            ),
            intro,
        )
    }

    @Test
    fun `posts the question and decodes the answer of api md, a type of T44 shows its fallback text`() = runTest {
        respond(example("backend_chat_reply.json"))

        val answer = send(context = "eyJwIjoyNX0")

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/chat", request.target)
        val body = Json.parseToJsonElement(request.body!!.utf8()).jsonObject.mapValues { it.value.jsonPrimitive.content }
        assertEquals(
            mapOf("messageId" to MESSAGE_ID, "text" to "Pikachu tiến hóa thành gì", "context" to "eyJwIjoyNX0"),
            body,
        )
        assertEquals(
            ChatReply(
                bubbles = listOf(
                    ChatBubble.Text("Chuỗi tiến hóa của Pikachu:"),
                    ChatBubble.Unknown("Pichu → Pikachu → Raichu"),
                ),
                suggestions = listOf("Chỉ số Pikachu", "So sánh Pikachu và Raichu"),
                actions = emptyList(),
                context = "eyJwIjoyNX0",
                creditBalance = 19,
            ),
            answer,
        )
    }

    @Test
    fun `the first question carries an empty context`() = runTest {
        reply()

        send()

        assertTrue(""""context":""""" in server.takeRequest().body!!.utf8())
    }

    @Test
    fun `out of credit is a normal answer with actions`() = runTest {
        respond(example("backend_chat_insufficient_credit.json"))

        val answer = send()

        assertEquals(listOf<ChatBubble>(ChatBubble.Text("Bạn đã hết credit")), answer.bubbles)
        assertEquals(listOf(ChatAction.OPEN_QUIZ, ChatAction.OPEN_TOPUP), answer.actions)
        assertEquals(0, answer.creditBalance)
    }

    @Test
    fun `an unknown action is ignored`() = runTest {
        reply(actions = """["open_moon","open_quiz"]""")

        assertEquals(listOf(ChatAction.OPEN_QUIZ), send().actions)
    }

    @Test
    fun `a broken or unknown bubble shows its fallback text and the rest of the answer stays`() = runTest {
        reply(
            bubbles = """[
                {"type":"hologram","fallbackText":"a new type"},
                {"type":"text","fallbackText":"text without its field"},
                {"type":"text","text":{"not":"a string"},"fallbackText":"wrong shape"},
                {"type":7,"fallbackText":"type is not a string"},
                {"fallbackText":"no type"},
                {"type":"text","text":"still here"}
            ]""",
        )

        assertEquals(
            listOf(
                ChatBubble.Unknown("a new type"),
                ChatBubble.Unknown("text without its field"),
                ChatBubble.Unknown("wrong shape"),
                ChatBubble.Unknown("type is not a string"),
                ChatBubble.Unknown("no type"),
                ChatBubble.Text("still here"),
            ),
            send().bubbles,
        )
    }

    @Test
    fun `a bubble with nothing to show is left out`() = runTest {
        reply(bubbles = """["text",null,{"type":"hologram"},{"type":"text"},{"type":"x","fallbackText":" "}]""")

        assertEquals(emptyList<ChatBubble>(), send().bubbles)
    }

    @Test
    fun `errors keep the status and the error code, a broken response is a parse error`() = runTest {
        respond("""{"error":{"code":"feature_disabled","message":"x","requestId":"r"}}""", 403)
        respond("""{"bubbles":[]}""")

        val refused = repository.send(MESSAGE_ID, "x", "")
        val broken = repository.getIntro()

        assertEquals(DataResult.Failure(DataError.Network.Http(403, "feature_disabled")), refused)
        assertTrue((broken as DataResult.Failure).error is DataError.Network.Parse)
    }

    @Test
    fun `no server is no connection`() = runTest {
        server.close()

        assertEquals(DataResult.Failure(DataError.Network.NoConnection), repository.getIntro())
    }
}
