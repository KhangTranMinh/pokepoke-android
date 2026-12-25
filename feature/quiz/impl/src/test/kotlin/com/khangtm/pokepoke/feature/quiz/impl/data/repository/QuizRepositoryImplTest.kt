package com.khangtm.pokepoke.feature.quiz.impl.data.repository

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.QuizApi
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizDaily
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizEmptyReason
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizOption
import java.time.Instant
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class QuizRepositoryImplTest {

    private val server = MockWebServer().apply { start() }

    @After
    fun tearDown() {
        server.close()
    }

    private val repository = QuizRepositoryImpl(
        createTestApiServiceFactory(server.url("/").toString()).create<QuizApi>(),
        HttpErrorCodeParser { body -> if ("rate_limited" in body) "rate_limited" else null },
    )

    private fun respond(body: String, code: Int = 200) {
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())
    }

    private fun refuse(status: Int, code: String, extra: String = "") =
        respond("""{"error":{"code":"$code","message":"x","requestId":"r"$extra}}""", status)

    private fun example(name: String): String = checkNotNull(javaClass.getResource("/$name")).readText()

    private fun millis(instant: String) = Instant.parse(instant).toEpochMilli()

    private fun success(outcome: AnswerOutcome) = DataResult.Success(outcome)

    @Test
    fun `asks for ten quizzes and decodes the example of api md in the order of the server`() = runTest {
        respond(example("backend_quizzes_random.json"))

        val batch = (repository.getBatch() as DataResult.Success).value

        assertEquals("/v1/quizzes/random?limit=10", server.takeRequest().target)
        val quiz = batch.items.single()
        assertEquals(101L, quiz.id)
        assertEquals("https://dev.pokepoke-khang.duckdns.org/images/quiz/3f9c0a7be21d4c55.png", quiz.imageUrl)
        assertEquals(
            listOf(QuizOption(1, "raichu"), QuizOption(2, "pikachu"), QuizOption(3, "eevee"), QuizOption(4, "jolteon")),
            quiz.options,
        )
        assertEquals(1, quiz.attemptsLeft)
        assertEquals(emptySet<Int>(), quiz.wrongOptionIds)
        assertEquals(QuizDaily(10, 3, millis("2026-12-28T17:00:00Z")), batch.daily)
        assertEquals(null, batch.emptyReason)
    }

    @Test
    fun `reads why there is no quiz, an unknown reason is no reason`() = runTest {
        val daily = """"daily":{"limit":10,"used":10,"resetsAt":"2026-12-28T17:00:00Z"}"""
        listOf("\"daily_limit\"", "\"no_quiz\"", "\"something\"").forEach { respond("""{"items":[],$daily,"emptyReason":$it}""") }

        val reasons = List(3) { (repository.getBatch() as DataResult.Success).value.emptyReason }

        assertEquals(listOf(QuizEmptyReason.DAILY_LIMIT, QuizEmptyReason.NO_QUIZ, null), reasons)
    }

    @Test
    fun `posts the option and decodes the answer of api md`() = runTest {
        respond(example("backend_quiz_answer.json"))

        val outcome = repository.answer(101, 2)

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/quizzes/101/answer", request.target)
        assertEquals("""{"optionId":2}""", request.body?.utf8())
        assertEquals(
            success(
                AnswerOutcome.Finished(
                    isCorrect = true,
                    correctOptionId = 2,
                    pokemon = PokemonSummary(
                        25,
                        "pikachu",
                        "https://dev.pokepoke-khang.duckdns.org/images/artwork/25.png",
                        "https://dev.pokepoke-khang.duckdns.org/images/thumb/25.png",
                    ),
                    creditEarned = 10,
                    creditBalance = 30,
                    daily = QuizDaily(10, 4, millis("2026-12-28T17:00:00Z")),
                ),
            ),
            outcome,
        )
    }

    @Test
    fun `wrong with a try left has no answer, wrong has`() = runTest {
        val daily = """"daily":{"limit":10,"used":4,"resetsAt":"2026-12-28T17:00:00Z"}"""
        respond(
            """{"result":"wrong_retry","attemptsLeft":1,"correctOptionId":null,"pokemon":null,"creditEarned":0,"creditBalance":20,$daily}""",
        )
        respond(example("backend_quiz_answer.json").replace("\"correct\",", "\"wrong\","))

        val first = repository.answer(101, 1)
        val second = (repository.answer(101, 3) as DataResult.Success).value

        assertEquals(success(AnswerOutcome.Retry(1, 20, QuizDaily(10, 4, millis("2026-12-28T17:00:00Z")))), first)
        assertEquals(false, (second as AnswerOutcome.Finished).isCorrect)
    }

    @Test
    fun `a quiz that cannot be answered any more is unavailable`() = runTest {
        refuse(409, "quiz_already_answered")
        refuse(404, "not_found")
        refuse(400, "invalid_parameter")
        refuse(400, "invalid_body", ""","fields":["optionId"]""")
        respond(example("backend_quiz_answer.json").replace("\"correct\",", "\"future\","))

        repeat(5) { assertEquals(success(AnswerOutcome.Unavailable), repository.answer(101, 1)) }
    }

    @Test
    fun `the daily limit carries resetsAt`() = runTest {
        refuse(409, "quiz_daily_limit", ""","resetsAt":"2026-12-28T17:00:00Z"""")
        refuse(409, "quiz_daily_limit")

        assertEquals(success(AnswerOutcome.DailyLimit(millis("2026-12-28T17:00:00Z"))), repository.answer(101, 1))
        assertEquals(success(AnswerOutcome.DailyLimit(null)), repository.answer(101, 1))
    }

    @Test
    fun `other errors are failures, so the same option can be sent again`() = runTest {
        refuse(500, "internal_error")
        refuse(429, "rate_limited")
        refuse(400, "something_else")
        respond("<html>bad gateway</html>", 502)
        respond("not json")

        fun http(code: Int, errorCode: String? = null) = DataResult.Failure(DataError.Network.Http(code, errorCode))
        assertEquals(http(500), repository.answer(101, 1))
        assertEquals(http(429, "rate_limited"), repository.answer(101, 1))
        assertEquals(http(400), repository.answer(101, 1))
        assertEquals(http(502), repository.answer(101, 1))
        assertEquals(true, (repository.answer(101, 1) as DataResult.Failure).error is DataError.Network.Parse)
        server.close()
        assertEquals(DataResult.Failure(DataError.Network.NoConnection), repository.answer(101, 1))
    }
}
