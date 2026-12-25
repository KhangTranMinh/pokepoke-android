package com.khangtm.pokepoke.feature.quiz.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.repository.QuizRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Sends one answer and saves the balance of the response, so the Me tab shows it too. */
internal fun interface AnswerQuizUseCase {
    suspend operator fun invoke(quizId: Long, optionId: Int): AppResult<AnswerOutcome>
}

internal class AnswerQuizUseCaseImpl @Inject constructor(
    private val repository: QuizRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val updateCreditBalance: UpdateCreditBalanceUseCase,
) : AnswerQuizUseCase {
    override suspend fun invoke(quizId: Long, optionId: Int): AppResult<AnswerOutcome> {
        val sender = currentUserId()
        val result = repository.answer(quizId, optionId)
        val scored = (result as? DataResult.Success)?.value as? AnswerOutcome.Scored
        // Another user by now: this balance is not theirs.
        if (scored != null && sender != null && sender == currentUserId()) updateCreditBalance(scored.creditBalance)
        return result.toAppResult()
    }

    private suspend fun currentUserId(): String? =
        ((observeAuthState().first() as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId
}
