package com.khangtm.pokepoke.feature.quiz.impl.data

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Backend `docs/api.md` §16. */
internal interface QuizApi {
    @GET("v1/quizzes/random")
    suspend fun random(@Query("limit") limit: Int): QuizBatchDto

    /** A [Response]: `409 quiz_daily_limit` carries `resetsAt` in its error body. */
    @POST("v1/quizzes/{id}/answer")
    suspend fun answer(@Path("id") id: Long, @Body body: AnswerBody): Response<QuizAnswerDto>
}

@Serializable
internal data class AnswerBody(val optionId: Int)

@Serializable
internal data class QuizBatchDto(val items: List<QuizDto>, val daily: QuizDailyDto, val emptyReason: String? = null)

@Serializable
internal data class QuizDto(
    val id: Long,
    val imageUrl: String,
    val options: List<QuizOptionDto>,
    val attemptsLeft: Int,
    val wrongOptionIds: List<Int>,
)

@Serializable
internal data class QuizOptionDto(val id: Int, val name: String)

@Serializable
internal data class QuizDailyDto(val limit: Int, val used: Int, val resetsAt: String)

@Serializable
internal data class QuizAnswerDto(
    val result: String,
    val attemptsLeft: Int,
    val correctOptionId: Int? = null,
    val pokemon: QuizPokemonDto? = null,
    val creditEarned: Int,
    val creditBalance: Int,
    val daily: QuizDailyDto,
)

/** `PokemonItem` of §3.1; the types are not shown here. */
@Serializable
internal data class QuizPokemonDto(val id: Int, val name: String, val imageUrl: String, val thumbnailUrl: String)

@Serializable
internal data class QuizErrorDto(val error: Error) {
    @Serializable
    data class Error(val code: String? = null, val resetsAt: String? = null)
}
