package com.khangtm.pokepoke.e2e

import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.rules.ExternalResource

/**
 * MockWebServer that plays the Pokepoke backend with the real backend JSON samples of
 * `:business:pokemon:impl` (`business/pokemon/impl/src/test/resources`). Unknown paths are 404. Must run before the Hilt rule: the Hilt test module
 * reads [baseUrl] when the singleton component is built.
 */
class BackendServerRule : ExternalResource() {

    private lateinit var server: MockWebServer

    /**
     * Paths (with query) the app asked for, in the order they were handled. A request is listed (here and in [calls])
     * only after its response is made, so whoever sees it also sees what it did on the "server" ([favouriteIds]).
     */
    val requests: MutableList<String> = CopyOnWriteArrayList()

    /** Same requests with the method in front (`PUT /v1/me/favourites/25`). */
    val calls: MutableList<String> = CopyOnWriteArrayList()

    /**
     * The signed-in user's favourites on the "server", newest first (T25d): `GET v1/me/favourites` reads it, `PUT` /
     * `DELETE v1/me/favourites/{id}` change it. Only ids with a sample in [FAVOURITE_ITEMS] can be listed.
     */
    val favouriteIds: MutableList<Int> = CopyOnWriteArrayList()

    /** The next request with the seeded access token is `401 token_expired` (T30), once. */
    @Volatile
    var expireAccessTokenOnce: Boolean = false

    /** `GET v1/app-config` answers with this `minVersion`; null = 404, like a server without the endpoint. */
    @Volatile
    var minVersion: String? = null

    /** Every Pokémon request is `426 update_required` (T35). */
    @Volatile
    var requireUpdate: Boolean = false

    /** The flags of `GET v1/features`; null = 404, like a server without the endpoint (every feature stays off). */
    @Volatile
    var features: Map<String, Boolean>? = null

    /** Features whose API answers `403 feature_disabled` (only `v1/quizzes/...` has one here). */
    @Volatile
    var disabledApi: String? = null

    /** `401` with this error code to the next `GET v1/me/cart`, once. */
    @Volatile
    var cartUnauthorizedOnce: String? = null

    /** Given instead of the samples to every `GET v1/rewards` / `GET v1/me/cart` while set. */
    @Volatile
    var shopAnswer: MockResponse? = null

    @Volatile
    var cartAnswer: MockResponse? = null

    /** `401` with this error code to the next `GET v1/me/rewards`, once. */
    @Volatile
    var collectionUnauthorizedOnce: String? = null

    /** `status` of the payment, as `GET v1/payments/orders/{id}` answers now. */
    @Volatile
    var paymentStatus: String = "pending"

    /** The plan of the signed-in user (api.md §19.3): none until [paymentStatus] of a plan is `succeeded`. */
    @Volatile
    var planStatus: String? = null

    /** What the payment is about. */
    @Volatile
    private var paymentProductId: String = "credit_300"

    /** The avatar and frame of the signed-in user (api.md §20); the server has no plan, so no frame is effective. */
    @Volatile
    var avatarPokemonId: Int? = null

    /** The theme of the signed-in user, effective as it is: picked on another device. */
    @Volatile
    var themeId: String? = "fire"

    /** The items of `GET v1/me/inapp-messages`, as JSON objects. */
    @Volatile
    var inAppMessages: List<String> = emptyList()

    /** `"PUT <token body>"` or `"DELETE"` of every call about the push token. */
    val pushTokenCalls = CopyOnWriteArrayList<String>()

    @Volatile
    var promotions: Boolean = true

    /** Set = every other signed-in response says that a message is waiting. */
    @Volatile
    var inAppMessagePending: Boolean = false

    /** `"<id> <body>"` of every `POST v1/me/inapp-messages/{id}/actions`. */
    val inAppMessageActions = CopyOnWriteArrayList<String>()

    /** `v1/me/appearance` is a server error while set. */
    @Volatile
    var appearanceDown: Boolean = false

    /** Every body of `PUT v1/me/appearance`, as sent. */
    val appearanceBodies = CopyOnWriteArrayList<String>()

    /** Every body of `POST v1/payments/orders`, as sent. */
    val paymentBodies = CopyOnWriteArrayList<String>()

    /** Every body of `POST v1/me/checkout`, as sent. */
    val checkoutBodies: MutableList<String> = CopyOnWriteArrayList()

    /** Every body of `POST v1/chatbot`. */
    val chatbotBodies: MutableList<JsonObject> = CopyOnWriteArrayList()

    /** Answers `POST v1/chatbot` with these bubble samples of `:feature:chatbot:impl` instead of the reply of api.md. */
    @Volatile
    var chatbotBubbles: List<String> = emptyList()

    /** The next `POST v1/chatbot` is a `500`, once. */
    @Volatile
    var failChatbotOnce: Boolean = false

    /** `GET v1/me/credit` of the signed-in user. */
    @Volatile
    var creditBalance: Int = 20

    /** `X-Installation-Id` of every request. */
    val installationIds: MutableList<String?> = CopyOnWriteArrayList()

    /** Every `POST v1/events`: whether it carried a Bearer, and its events. */
    val eventBatches: MutableList<Pair<Boolean, List<JsonObject>>> = CopyOnWriteArrayList()

    /** `method path` to `X-Session-Id` of every request. */
    val sessionIds: MutableList<Pair<String, String?>> = CopyOnWriteArrayList()

    /** `X-App-Platform X-App-Version` of every request. */
    val appHeaders: MutableList<String> = CopyOnWriteArrayList()

    override fun before() {
        expireAccessTokenOnce = false
        minVersion = null
        requireUpdate = false
        features = null
        cartUnauthorizedOnce = null
        collectionUnauthorizedOnce = null
        paymentStatus = "pending"
        paymentBodies.clear()
        planStatus = null
        avatarPokemonId = null
        themeId = "fire"
        appearanceDown = false
        inAppMessages = emptyList()
        inAppMessagePending = false
        inAppMessageActions.clear()
        pushTokenCalls.clear()
        promotions = true
        appearanceBodies.clear()
        paymentProductId = "credit_300"
        shopAnswer = null
        cartAnswer = null
        checkoutBodies.clear()
        disabledApi = null
        creditBalance = 20
        chatbotBodies.clear()
        chatbotBubbles = emptyList()
        failChatbotOnce = false
        eventBatches.clear()
        sessionIds.clear()
        installationIds.clear()
        appHeaders.clear()
        requests.clear()
        calls.clear()
        favouriteIds.clear()
        server = MockWebServer().apply {
            dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    appHeaders += "${request.headers["X-App-Platform"]} ${request.headers["X-App-Version"]}"
                    installationIds += request.headers["X-Installation-Id"]
                    sessionIds += "${request.method} ${request.url.encodedPath}" to request.headers["X-Session-Id"]
                    val response = respond(request)
                    requests += request.target
                    calls += "${request.method} ${request.target}"
                    return response
                }
            }
            start()
        }
        current = server
    }

    override fun after() {
        server.close()
    }

    private fun respond(request: RecordedRequest): MockResponse {
        val url = request.url
        val path = url.encodedPath
        if (path.startsWith("/v1/me/inapp-messages")) return respondInAppMessage(request)
        if (path.endsWith("/push-token")) {
            pushTokenCalls += "${request.method} ${request.body?.utf8().orEmpty()}".trim()
            return MockResponse.Builder().code(204).build()
        }
        if (path == "/v1/me/message-preferences") {
            if (request.method == "PUT") promotions = "true" in request.body!!.utf8()
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"promotions":$promotions}""").build()
        }
        if (path == "/v1/me" || path.startsWith("/v1/me/")) {
            val response = respondMe(request)
            return if (inAppMessagePending) response.newBuilder().addHeader("X-InApp-Pending", "1").build() else response
        }
        if (path.startsWith("/v1/payments/")) return respondPayments(request)
        if (path == "/v1/app-config") {
            val min = minVersion ?: return MockResponse.Builder().code(404).body("{}").build()
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"platform":"android","minVersion":"$min","latestVersion":null,"updateUrl":null}""").build()
        }
        if (path == "/v1/events") {
            val events = Json.parseToJsonElement(request.body!!.utf8()).jsonObject.getValue("events").jsonArray
            eventBatches += (request.headers["Authorization"] != null) to events.map { it.jsonObject }
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"accepted":${events.size},"duplicates":0,"rejected":[]}""").build()
        }
        if (path == "/v1/features") {
            val flags = features ?: return MockResponse.Builder().code(404).body("{}").build()
            val body = flags.entries.joinToString(",", """{"features":{""", "}}") { """"${it.key}":${it.value}""" }
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body(body).build()
        }
        val disabled = disabledApi
        if (disabled != null && path.startsWith("/v1/quizzes/")) {
            return MockResponse.Builder().code(403).addHeader("Content-Type", "application/json")
                .body("""{"error":{"code":"feature_disabled","message":"x","requestId":"r","feature":"$disabled"}}""").build()
        }
        if (path.startsWith("/v1/quizzes/")) return respondQuiz(request)
        if (path == "/v1/chatbot" || path == "/v1/chatbot/intro") return respondChatbot(request)
        if (path == "/v1/rewards") return respondRewards(request)
        if (requireUpdate && path.startsWith("/v1/pokemon")) {
            return MockResponse.Builder().code(426).addHeader("Content-Type", "application/json")
                .body("""{"error":{"code":"update_required","message":"x","requestId":"r","minVersion":"999.0.0"}}""").build()
        }
        when (path) {
            "/v1/auth/google" -> return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body(LOGIN_RESULT).build()
            "/v1/auth/refresh" -> return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"session":${session("e2e-access-2", "e2e-refresh-2")}}""").build()
            "/v1/auth/logout" -> return MockResponse.Builder().code(204).build()
        }
        val body = when {
            path == "/v1/pokemon" ->
                // Only the first page has items; later pages are empty so "reach end" does not duplicate them.
                if (url.queryParameter("offset") == "0") sample("backend_list.json") else EMPTY_PAGE
            else -> ROUTES[path]?.let(::sample)
        } ?: return MockResponse.Builder().code(404).body("{}").build()
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body(body).build()
    }

    /** api.md §21.1, §21.2. */
    private fun respondInAppMessage(request: RecordedRequest): MockResponse {
        if (request.method == "POST") {
            val id = request.url.pathSegments.dropLast(1).last()
            inAppMessageActions += "$id ${request.body!!.utf8()}"
            return MockResponse.Builder().code(204).build()
        }
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body("""{"items":[${inAppMessages.joinToString(",")}]}""").build()
    }

    /** The quiz of api.md §16, from the samples of `:feature:quiz:impl`; a correct answer changes the balance. */
    private fun respondQuiz(request: RecordedRequest): MockResponse {
        if (request.headers["Authorization"]?.startsWith("Bearer ") != true) {
            return MockResponse.Builder().code(401).body("""{"error":{"code":"unauthorized","message":"x","requestId":"r"}}""").build()
        }
        val answer = request.url.encodedPath.endsWith("/answer")
        if (answer) creditBalance = 30
        val name = if (answer) "backend_quiz_answer.json" else "backend_quizzes_random.json"
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body(File("../feature/quiz/impl/src/test/resources/$name").readText()).build()
    }

    /** The chatbot of api.md §17, from the samples of `:feature:chatbot:impl`; an answer changes the balance. */
    private fun respondChatbot(request: RecordedRequest): MockResponse {
        if (request.headers["Authorization"]?.startsWith("Bearer ") != true) {
            return MockResponse.Builder().code(401).body("""{"error":{"code":"unauthorized","message":"x","requestId":"r"}}""").build()
        }
        val question = request.url.encodedPath == "/v1/chatbot"
        if (question) {
            chatbotBodies += Json.parseToJsonElement(request.body!!.utf8()).jsonObject
            if (failChatbotOnce) {
                failChatbotOnce = false
                return MockResponse.Builder().code(500).body("{}").build()
            }
            creditBalance = 19
        }
        val name = if (question) "backend_chatbot_reply.json" else "backend_chatbot_intro.json"
        val body = if (question && chatbotBubbles.isNotEmpty()) {
            val bubbles = chatbotBubbles.joinToString(",") { chatbotSample("backend_chatbot_bubble_$it.json") }
            """{"intent":"x","bubbles":[$bubbles],"suggestions":[],"actions":[],"context":"",""" +
                """"creditCost":1,"creditBalance":19}"""
        } else {
            chatbotSample(name)
        }
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body(body).build()
    }

    /** The reward shop of api.md §18, from the samples of `:feature:crossplatform:impl`; a checkout spends credit. */
    private fun respondRewards(request: RecordedRequest): MockResponse {
        if (request.headers["Authorization"]?.startsWith("Bearer ") != true) {
            return MockResponse.Builder().code(401).body("""{"error":{"code":"unauthorized","message":"x","requestId":"r"}}""").build()
        }
        val path = request.url.encodedPath
        val name = when {
            path == "/v1/rewards" -> {
                shopAnswer?.let { return it }
                "backend_rewards.json"
            }
            path == "/v1/me/checkout" -> {
                checkoutBodies += request.body!!.utf8()
                creditBalance = 45
                "backend_checkout.json"
            }
            else -> {
                cartUnauthorizedOnce?.let { code ->
                    cartUnauthorizedOnce = null
                    return MockResponse.Builder().code(401).body("""{"error":{"code":"$code","message":"x","requestId":"r"}}""").build()
                }
                cartAnswer?.let { return it }
                "backend_cart.json"
            }
        }
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body(File("../feature/crossplatform/impl/src/test/resources/$name").readText()).build()
    }

    /** The card collection of api.md §18.4; the Bearer is checked by the caller. */
    private fun respondCollection(): MockResponse {
        collectionUnauthorizedOnce?.let { code ->
            collectionUnauthorizedOnce = null
            return MockResponse.Builder().code(401).body("""{"error":{"code":"$code","message":"x","requestId":"r"}}""").build()
        }
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body(File("../feature/crossplatform/impl/src/test/resources/backend_collection.json").readText()).build()
    }

    private fun chatbotSample(name: String): String = File("../feature/chatbot/impl/src/test/resources/$name").readText()

    /** `v1/me` endpoints need the Bearer token, like the real backend (api.md §1): without one it is `401 unauthorized`. */
    /** Products and payments, api.md §19.1, §19.2. */
    private fun respondPayments(request: RecordedRequest): MockResponse {
        if (request.headers["Authorization"]?.startsWith("Bearer ") != true) {
            return MockResponse.Builder().code(401).body("""{"error":{"code":"unauthorized","message":"x","requestId":"r"}}""").build()
        }
        fun json(body: String, code: Int = 200) =
            MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build()
        if (request.url.encodedPath == "/v1/payments/orders") {
            val body = request.body?.utf8().orEmpty()
            paymentBodies += body
            paymentProductId = Json.parseToJsonElement(body).jsonObject.getValue("productId").jsonPrimitive.content
        }
        val balance = if (paymentStatus == "succeeded") ""","creditBalance":$creditBalance""" else ""
        val payment =
            """{"id":"pay-1","productId":"$paymentProductId","amountVnd":25000,"status":"$paymentStatus"$balance}"""
        val path = request.url.encodedPath
        if (path.startsWith("/v1/payments/subscription")) return respondSubscription(request)
        if (path == "/v1/payments/transactions") return json(TRANSACTIONS)
        return when (path) {
            "/v1/payments/products" -> json(
                """{"creditPacks":[{"id":"credit_300","credits":300,"priceVnd":25000}],""" +
                    """"plans":[{"id":"monthly","period":"month","priceVnd":99000}],""" +
                    """"benefits":[{"key":"quiz_retries","platforms":["android","ios"],""" +
                    """"values":{"free":0,"monthly":1,"yearly":2}}]}""",
            )
            "/v1/payments/orders" -> json("""{"payment":$payment,"checkoutUrl":"https://pay.example/1"}""", code = 201)
            else -> json("""{"payment":$payment}""")
        }
    }

    private fun respondAppearance(request: RecordedRequest): MockResponse {
        if (appearanceDown) return MockResponse.Builder().code(500).body("{}").build()
        if (request.method == "PUT") {
            val body = request.body!!.utf8()
            appearanceBodies += body
            val sent = Json.parseToJsonElement(body).jsonObject
            avatarPokemonId = sent.getValue("avatarPokemonId").jsonPrimitive.intOrNull
            themeId = sent.getValue("themeId").jsonPrimitive.contentOrNull
        }
        // The theme and the icon were picked elsewhere: the app must send them back.
        val picked = """{"avatarPokemonId":$avatarPokemonId,"frameId":null,"themeId":${themeId?.let { "\"$it\"" }},"iconId":"ball"}"""
        val image = avatarPokemonId?.let { "\"https://img.example/$it.png\"" } ?: "null"
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body(
                """{"selected":$picked,"effective":$picked,"avatarImageUrl":$image,"options":{"frames":""" +
                    """[{"id":"basic","requiredPlan":"monthly"},{"id":"gold","requiredPlan":"yearly"}],""" +
                    """"themes":[{"id":"fire","requiredPlan":"monthly"},{"id":"water","requiredPlan":"monthly"}]}}""",
            )
            .build()
    }

    private fun respondSubscription(request: RecordedRequest): MockResponse {
        if (request.url.encodedPath.endsWith("/cancel")) planStatus = "canceled"
        val plan = planStatus?.let {
            """{"planId":"monthly","status":"$it","currentPeriodStart":"2027-01-20T08:01:00Z",""" +
                """"currentPeriodEnd":"2099-02-20T08:01:00Z","graceEndsAt":null,"nextPlanId":null,""" +
                """"cardLast4":"0103","testMode":false}"""
        } ?: "null"
        return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
            .body("""{"subscription":$plan,"entitlements":{}}""").build()
    }

    private fun respondMe(request: RecordedRequest): MockResponse {
        if (request.headers["Authorization"]?.startsWith("Bearer ") != true) {
            return MockResponse.Builder().code(401).body("""{"error":{"code":"unauthorized","message":"x","requestId":"r"}}""").build()
        }
        if (expireAccessTokenOnce) {
            expireAccessTokenOnce = false
            return MockResponse.Builder().code(401).body("""{"error":{"code":"token_expired","message":"x","requestId":"r"}}""").build()
        }
        val path = request.url.encodedPath
        if (path.startsWith("/v1/me/cart") || path == "/v1/me/checkout") return respondRewards(request)
        if (path == "/v1/me/rewards") return respondCollection()
        if (path == "/v1/me/appearance") return respondAppearance(request)
        if (path == "/v1/me") {
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"id":"0190d0f2-aaaa","email":"ash@example.com","displayName":"Ash","emailVerified":true}""").build()
        }
        if (path == "/v1/me/credit") {
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body("""{"balance":$creditBalance,"updatedAt":"2026-12-28T08:00:00Z"}""").build()
        }
        if (path == "/v1/me/credit/entries") {
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json")
                .body(
                    """{"items":[{"id":17,"amount":20,"balanceAfter":20,"reason":"welcome",""" +
                        """"createdAt":"2026-12-28T08:00:00Z"}],"nextCursor":null}""",
                ).build()
        }
        if (path == "/v1/me/favourites") {
            val items = favouriteIds.joinToString(",") { id ->
                """{"pokemon":${FAVOURITE_ITEMS.getValue(id)},"addedAt":"2026-12-0${favouriteIds.size - favouriteIds.indexOf(id)}T08:00:00Z"}"""
            }
            return MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body("""{"items":[$items]}""").build()
        }
        val id = path.removePrefix("/v1/me/favourites/").toIntOrNull() ?: return MockResponse.Builder().code(404).body("{}").build()
        when (request.method) {
            "PUT" -> if (id !in favouriteIds) favouriteIds.add(0, id)
            "DELETE" -> favouriteIds.remove(id)
        }
        return MockResponse.Builder().code(204).build()
    }

    companion object {
        /** `PokemonItem`s of the backend (api.md §2; the same as in the samples of `:business:pokemon:impl`). */
        private val FAVOURITE_ITEMS = mapOf(
            1 to """{"id":1,"name":"bulbasaur","imageUrl":"https://dev.pokepoke-khang.duckdns.org/images/artwork/1.png","thumbnailUrl":"https://dev.pokepoke-khang.duckdns.org/images/thumb/1.png","types":["grass","poison"]}""",
            25 to """{"id":25,"name":"pikachu","imageUrl":"https://dev.pokepoke-khang.duckdns.org/images/artwork/25.png","thumbnailUrl":"https://dev.pokepoke-khang.duckdns.org/images/thumb/25.png","types":["electric"]}""",
        )

        /** `Session` as in the backend `docs/api.md` §2. */
        /** One top-up, the only page. */
        private val TRANSACTIONS = """{"items":[{"id":"t1","kind":"topup","productId":"credit_300","amountVnd":25000,
            "status":"succeeded","failureCode":null,"cardLast4":"0806","credits":300,"periodStart":null,
            "periodEnd":null,"createdAt":"2027-02-20T08:01:05Z"}],"nextCursor":null}"""

        private fun session(accessToken: String, refreshToken: String) =
            """{"accessToken":"$accessToken","accessTokenExpiresAt":"2026-12-22T08:15:00Z",""" +
                """"refreshToken":"$refreshToken","refreshTokenExpiresAt":"2027-02-20T08:00:00Z"}"""

        /** `LoginResult` as in the backend `docs/api.md` §2. */
        private val LOGIN_RESULT = """
            {"status":"authenticated",
             "session":${session("e2e-access-1", "e2e-refresh-1")},
             "user":{"id":"0190d0f2-aaaa","email":"ash@example.com","emailVerified":true,"displayName":"Ash",
                     "hasPassword":false,"linkedProviders":["google"],"twoFactorEnabled":false,"createdAt":"2026-12-01T08:00:00Z"}}
        """.trimIndent()

        private val EMPTY_PAGE = """{"offset":20,"limit":20,"total":1351,"items":[]}"""

        /** Any search query gets the `pikahcu` sample (the real response of the backend). */
        private val ROUTES = mapOf(
            "/v1/pokemon/1" to "backend_detail_1.json",
            "/v1/pokemon/25" to "backend_detail_25.json",
            "/v1/pokemon/search" to "backend_search_pikahcu.json",
        )

        @Volatile
        private var current: MockWebServer? = null

        val baseUrl: String
            get() = checkNotNull(current) { "BackendServerRule must be a rule of the test" }.url("/").toString()

        /** Gradle runs unit tests with the module directory as the working directory. */
        private fun sample(name: String): String =
            File("../business/pokemon/impl/src/test/resources/$name").readText()
    }
}
