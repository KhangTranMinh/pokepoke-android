package com.khangtm.pokepoke.feature.quiz.impl.domain

import com.khangtm.pokepoke.business.domain.pokemon.PokemonSummary

/** [imageUrl] is the silhouette; the answer is not known before the server says it. */
internal data class Quiz(
    val id: Long,
    val imageUrl: String,
    val options: List<QuizOption>,
    val attemptsLeft: Int,
    val wrongOptionIds: Set<Int>,
)

/** [name] is the API key of the Pokémon (`mr-mime`). */
internal data class QuizOption(val id: Int, val name: String)

/** The server's counters; the app never computes them. */
internal data class QuizDaily(val limit: Int, val used: Int, val resetsAtEpochMillis: Long)

internal enum class QuizEmptyReason { DAILY_LIMIT, NO_QUIZ }

internal data class QuizBatch(val items: List<Quiz>, val daily: QuizDaily, val emptyReason: QuizEmptyReason?)

/** What the server said about one answer. Errors after which the same option may be sent again are failures. */
internal sealed interface AnswerOutcome {
    /** The answers the server scored carry the current balance. */
    sealed interface Scored : AnswerOutcome {
        val creditBalance: Int
        val daily: QuizDaily
    }

    /** Wrong, with attempts left: the answer stays hidden. */
    data class Retry(val attemptsLeft: Int, override val creditBalance: Int, override val daily: QuizDaily) : Scored

    data class Finished(
        val isCorrect: Boolean,
        val correctOptionId: Int,
        val pokemon: PokemonSummary,
        val creditEarned: Int,
        override val creditBalance: Int,
        override val daily: QuizDaily,
    ) : Scored

    /** Already answered, switched off or refused as a bad request: drop this quiz. */
    data object Unavailable : AnswerOutcome

    /** No attempt left today; [resetsAtEpochMillis] is null when the server did not say. */
    data class DailyLimit(val resetsAtEpochMillis: Long?) : AnswerOutcome
}
