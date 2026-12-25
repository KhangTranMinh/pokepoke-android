package com.khangtm.pokepoke.feature.quiz.impl.data.repository

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.AnswerBody
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.QuizAnswerDto
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.QuizApi
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.QuizDailyDto
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.QuizDto
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.QuizErrorDto
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.Quiz
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizBatch
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizDaily
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizEmptyReason
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizOption
import com.khangtm.pokepoke.feature.quiz.impl.domain.repository.QuizRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response

internal class QuizRepositoryImpl @Inject constructor(
    private val api: QuizApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : QuizRepository {

    override suspend fun getBatch(): DataResult<QuizBatch> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val dto = api.random(BATCH_SIZE)
            QuizBatch(
                items = dto.items.map { it.toQuiz() },
                daily = dto.daily.toDaily(),
                emptyReason = when (dto.emptyReason) {
                    "daily_limit" -> QuizEmptyReason.DAILY_LIMIT
                    "no_quiz" -> QuizEmptyReason.NO_QUIZ
                    else -> null
                },
            )
        }

    override suspend fun answer(quizId: Long, optionId: Int): DataResult<AnswerOutcome> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val response = api.answer(quizId, AnswerBody(optionId))
            val body = response.body()
            if (response.isSuccessful && body != null) body.toOutcome() else refusal(response)
        }

    /** The answers that end this quiz (§16.2); anything else is an error the same option can be sent after. */
    private fun refusal(response: Response<QuizAnswerDto>): AnswerOutcome {
        val error = errorOf(response)
        return when {
            response.code() == HTTP_NOT_FOUND -> AnswerOutcome.Unavailable
            response.code() == HTTP_BAD_REQUEST && error?.code in BAD_REQUEST_CODES -> AnswerOutcome.Unavailable
            response.code() == HTTP_CONFLICT && error?.code == "quiz_already_answered" -> AnswerOutcome.Unavailable
            response.code() == HTTP_CONFLICT && error?.code == "quiz_daily_limit" ->
                AnswerOutcome.DailyLimit(error.resetsAt?.let { Instant.parse(it).toEpochMilli() })
            else -> throw HttpException(response)
        }
    }

    /** Reads a copy of the body, so the error code parser can still read it afterwards. */
    private fun errorOf(response: Response<*>): QuizErrorDto.Error? {
        val source = response.errorBody()?.source()?.peek() ?: return null
        return try {
            json.decodeFromString<QuizErrorDto>(source.readUtf8()).error
        } catch (e: SerializationException) {
            null // Not the backend's error body (a proxy page): decided by the status alone.
        }
    }

    private fun QuizDto.toQuiz() = Quiz(
        id = id,
        imageUrl = imageUrl,
        // The server's order, never sorted: the order must say nothing about the answer.
        options = options.map { QuizOption(it.id, it.name) },
        attemptsLeft = attemptsLeft,
        wrongOptionIds = wrongOptionIds.toSet(),
    )

    private fun QuizDailyDto.toDaily() = QuizDaily(limit, used, Instant.parse(resetsAt).toEpochMilli())

    private fun QuizAnswerDto.toOutcome(): AnswerOutcome {
        val daily = daily.toDaily()
        return when (result) {
            "wrong_retry" -> AnswerOutcome.Retry(attemptsLeft, creditBalance, daily)
            "correct", "wrong" -> AnswerOutcome.Finished(
                isCorrect = result == "correct",
                correctOptionId = requireNotNull(correctOptionId) { "correctOptionId" },
                pokemon = requireNotNull(pokemon) { "pokemon" }
                    .let { PokemonSummary(it.id, it.name, it.imageUrl, it.thumbnailUrl) },
                creditEarned = creditEarned,
                creditBalance = creditBalance,
                daily = daily,
            )
            // A result this version does not know: the quiz cannot go on.
            else -> AnswerOutcome.Unavailable
        }
    }

    internal companion object {
        const val BATCH_SIZE = 10
        private const val HTTP_BAD_REQUEST = 400
        private const val HTTP_NOT_FOUND = 404
        private const val HTTP_CONFLICT = 409
        private val BAD_REQUEST_CODES = setOf("invalid_body", "invalid_parameter")
        private val json = Json { ignoreUnknownKeys = true }
    }
}
