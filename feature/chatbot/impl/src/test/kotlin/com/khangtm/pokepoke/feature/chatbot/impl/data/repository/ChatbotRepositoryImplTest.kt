package com.khangtm.pokepoke.feature.chatbot.impl.data.repository

import com.khangtm.pokepoke.business.pokemon.api.EvolutionCondition
import com.khangtm.pokepoke.business.pokemon.api.EvolutionStage
import com.khangtm.pokepoke.business.pokemon.api.EvolutionTrigger
import com.khangtm.pokepoke.business.pokemon.api.PokemonStat
import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.api.PokemonType
import com.khangtm.pokepoke.business.pokemon.api.StatType
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotCompareSide
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotPokemon
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.ChatbotApi
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotIntro
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotReply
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

private fun summary(id: Int, name: String) =
    PokemonSummary(id, name, "https://img.example/$id.png", "https://img.example/$id-t.png")

private fun stage(pokemon: PokemonSummary, vararg next: EvolutionStage) = EvolutionStage(pokemon, null, next.toList())

class ChatbotRepositoryImplTest {

    private val server = MockWebServer().apply { start() }

    @After
    fun tearDown() {
        server.close()
    }

    private val repository = ChatbotRepositoryImpl(
        createTestApiServiceFactory(server.url("/").toString()).create<ChatbotApi>(),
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

    private suspend fun send(context: String = ""): ChatbotReply =
        (repository.send(MESSAGE_ID, "Pikachu tiến hóa thành gì", context) as DataResult.Success).value

    @Test
    fun `decodes the intro of api md`() = runTest {
        respond(example("backend_chatbot_intro.json"))

        val intro = repository.getIntro()

        assertEquals("/v1/chatbot/intro", server.takeRequest().target)
        assertEquals(
            DataResult.Success(
                ChatbotIntro(
                    bubbles = listOf(ChatbotBubble.Text("Chào bạn! Mình là trợ lý Pokémon.")),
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
    fun `posts the question and decodes the answer of api md, with its evolution chain`() = runTest {
        respond(example("backend_chatbot_reply.json"))

        val answer = send(context = "eyJwIjoyNX0")

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/chatbot", request.target)
        val body = Json.parseToJsonElement(request.body!!.utf8()).jsonObject.mapValues { it.value.jsonPrimitive.content }
        assertEquals(
            mapOf("messageId" to MESSAGE_ID, "text" to "Pikachu tiến hóa thành gì", "context" to "eyJwIjoyNX0"),
            body,
        )
        assertEquals(
            ChatbotReply(
                bubbles = listOf(
                    ChatbotBubble.Text("Chuỗi tiến hóa của Pikachu:"),
                    ChatbotBubble.EvolutionChain(
                        stage(PokemonSummary(172, "pichu", "...", "...")),
                        "Pichu → Pikachu → Raichu",
                    ),
                ),
                suggestions = listOf("Chỉ số Pikachu", "So sánh Pikachu và Raichu"),
                actions = emptyList(),
                context = "eyJwIjoyNX0",
                creditBalance = 19,
            ),
            answer,
        )
    }

    private suspend fun sample(type: String): ChatbotBubble {
        reply(bubbles = "[${example("backend_chatbot_bubble_$type.json")}]")
        return send().bubbles.single()
    }

    private val pikachu = ChatbotPokemon(summary(25, "pikachu"), listOf(PokemonType.ELECTRIC))
    private val raichu = ChatbotPokemon(summary(26, "raichu"), listOf(PokemonType.ELECTRIC))

    private fun stats(vararg values: Int) = StatType.entries.filter { it != StatType.UNKNOWN }
        .zip(values.toList()) { type, value -> PokemonStat(type, value) }

    @Test
    fun `decodes an image`() = runTest {
        assertEquals(ChatbotBubble.Image(25, "https://img.example/25.png", "Pikachu"), sample("image"))
    }

    @Test
    fun `decodes a pokemon card`() = runTest {
        assertEquals(ChatbotBubble.PokemonCard(pikachu, "Pikachu (Electric)"), sample("pokemon_card"))
    }

    @Test
    fun `decodes a pokemon list in order`() = runTest {
        val pichu = ChatbotPokemon(summary(172, "pichu"), listOf(PokemonType.ELECTRIC))

        assertEquals(
            ChatbotBubble.PokemonList(listOf(pikachu, raichu, pichu), "Pikachu, Raichu, Pichu"),
            sample("pokemon_list"),
        )
    }

    @Test
    fun `decodes stats`() = runTest {
        assertEquals(
            ChatbotBubble.Stats(pikachu, stats(35, 55, 40, 50, 50, 90), 320, "Chỉ số Pikachu: tổng 320"),
            sample("stats"),
        )
    }

    @Test
    fun `decodes an evolution chain with its conditions`() = runTest {
        val raichuStage = EvolutionStage(
            summary(26, "raichu"),
            EvolutionCondition(EvolutionTrigger.USE_ITEM, null, "thunder-stone"),
            emptyList(),
        )
        val pikachuStage = EvolutionStage(
            summary(25, "pikachu"),
            EvolutionCondition(EvolutionTrigger.LEVEL_UP, null, null),
            listOf(raichuStage),
        )

        assertEquals(
            ChatbotBubble.EvolutionChain(stage(summary(172, "pichu"), pikachuStage), "Pichu → Pikachu → Raichu"),
            sample("evolution_chain"),
        )
    }

    @Test
    fun `decodes a comparison`() = runTest {
        assertEquals(
            ChatbotBubble.Compare(
                ChatbotCompareSide(pikachu, stats(35, 55, 40, 50, 50, 90), 320, 4, 60),
                ChatbotCompareSide(raichu, stats(60, 90, 55, 90, 80, 110), 485, 8, 300),
                "Pikachu 320, Raichu 485",
            ),
            sample("compare"),
        )
    }

    @Test
    fun `a rich bubble with a missing field or nothing in it shows its fallback text`() = runTest {
        val types = listOf("image", "pokemon_card", "pokemon_list", "stats", "evolution_chain", "compare")
        val broken = types.map { """{"type":"$it","fallbackText":"$it"}""" } + listOf(
            """{"type":"pokemon_list","items":[],"fallbackText":"empty list"}""",
            """{"type":"stats","pokemon":{"id":1},"stats":[],"total":0,"fallbackText":"half a pokemon"}""",
        )

        reply(bubbles = broken.joinToString(prefix = "[", postfix = "]"))

        assertEquals(
            (types + "empty list" + "half a pokemon").map { ChatbotBubble.Unknown(it) },
            send().bubbles,
        )
    }

    @Test
    fun `an unknown pokemon type or evolution trigger does not break the bubble`() = runTest {
        reply(
            bubbles = """[{"type":"evolution_chain","chain":{"pokemon":{"id":1,"name":"a","imageUrl":"","thumbnailUrl":"",
                "types":["shadow"]},"condition":{"trigger":"spin"},"evolvesTo":[]}}]""",
        )

        val chain = send().bubbles.single() as ChatbotBubble.EvolutionChain

        assertEquals(EvolutionCondition(EvolutionTrigger.OTHER, null, null), chain.root.condition)
        assertEquals("", chain.description)
    }

    @Test
    fun `the first question carries an empty context`() = runTest {
        reply()

        send()

        assertTrue(""""context":""""" in server.takeRequest().body!!.utf8())
    }

    @Test
    fun `out of credit is a normal answer with actions`() = runTest {
        respond(example("backend_chatbot_insufficient_credit.json"))

        val answer = send()

        assertEquals(listOf<ChatbotBubble>(ChatbotBubble.Text("Bạn đã hết credit")), answer.bubbles)
        assertEquals(listOf(ChatbotAction.OPEN_QUIZ, ChatbotAction.OPEN_TOPUP), answer.actions)
        assertEquals(0, answer.creditBalance)
    }

    @Test
    fun `an unknown action is ignored`() = runTest {
        reply(actions = """["open_moon","open_quiz"]""")

        assertEquals(listOf(ChatbotAction.OPEN_QUIZ), send().actions)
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
                ChatbotBubble.Unknown("a new type"),
                ChatbotBubble.Unknown("text without its field"),
                ChatbotBubble.Unknown("wrong shape"),
                ChatbotBubble.Unknown("type is not a string"),
                ChatbotBubble.Unknown("no type"),
                ChatbotBubble.Text("still here"),
            ),
            send().bubbles,
        )
    }

    @Test
    fun `a bubble with nothing to show is left out`() = runTest {
        reply(bubbles = """["text",null,{"type":"hologram"},{"type":"text"},{"type":"x","fallbackText":" "}]""")

        assertEquals(emptyList<ChatbotBubble>(), send().bubbles)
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
