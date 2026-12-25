package com.khangtm.pokepoke.feature.quiz.impl.domain.model

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary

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
