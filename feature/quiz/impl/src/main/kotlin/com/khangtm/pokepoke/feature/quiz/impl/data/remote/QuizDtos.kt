package com.khangtm.pokepoke.feature.quiz.impl.data.remote

import kotlinx.serialization.Serializable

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
