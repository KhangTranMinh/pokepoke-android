package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz

internal sealed interface QuizUiAction {
    data object Back : QuizUiAction

    data class Choose(val optionId: Int) : QuizUiAction

    /** Sends the failed option again. */
    data object RetrySend : QuizUiAction

    data object Next : QuizUiAction

    data object ViewPokemon : QuizUiAction

    /** Loads again, after a failed load or from the daily limit. */
    data object Reload : QuizUiAction
}
