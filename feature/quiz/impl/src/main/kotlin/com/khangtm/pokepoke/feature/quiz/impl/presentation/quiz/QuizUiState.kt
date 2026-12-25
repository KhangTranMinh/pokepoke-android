package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.Quiz
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizDaily
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components.DailyLimit
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.components.Question

/** [balance] is null while unknown or while the `credit_balance` flag is off. */
internal data class QuizUiState(
    val content: QuizContent = QuizContent.Loading,
    val balance: Int? = null,
)

internal sealed interface QuizContent {
    data object Loading : QuizContent

    /** The batch could not be loaded. */
    data class Error(val error: AppError) : QuizContent

    /**
     * One quiz. [quiz] carries the attempts left and the options already wrong as the server last said.
     * [nextImageUrl] is the silhouette after this one, fetched ahead.
     */
    data class Question(
        val quiz: Quiz,
        val daily: QuizDaily,
        val answer: AnswerState = AnswerState.Choosing,
        val nextImageUrl: String? = null,
    ) : QuizContent

    /** [secondsLeft] is 0 once the reset time passed and the server still says no. */
    data class DailyLimit(val secondsLeft: Long) : QuizContent

    data object NoQuiz : QuizContent
}

internal sealed interface AnswerState {
    data object Choosing : AnswerState

    data class Sending(val optionId: Int) : AnswerState

    /** The server may have recorded this answer: only the same option may be sent again. */
    data class SendFailed(val optionId: Int, val error: AppError) : AnswerState

    data class Revealed(
        val chosenOptionId: Int,
        val isCorrect: Boolean,
        val correctOptionId: Int,
        val pokemon: PokemonSummary,
        val creditEarned: Int,
    ) : AnswerState
}
