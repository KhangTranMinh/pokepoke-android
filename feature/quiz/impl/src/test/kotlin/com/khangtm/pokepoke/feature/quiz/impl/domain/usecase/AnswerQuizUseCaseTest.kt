package com.khangtm.pokepoke.feature.quiz.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.quiz.impl.batch
import com.khangtm.pokepoke.feature.quiz.impl.daily
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.repository.QuizRepository
import com.khangtm.pokepoke.feature.quiz.impl.finished
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AnswerQuizUseCaseTest {

    private val auth = FakeAuthSession().apply { signIn("u1") }
    private val saved = mutableListOf<Int>()
    private var answer: DataResult<AnswerOutcome> = DataResult.Success(finished(balance = 30))
    private var whileSending: () -> Unit = {}

    private val repository = object : QuizRepository {
        override suspend fun getBatch() = DataResult.Success(batch(1))
        override suspend fun answer(quizId: Long, optionId: Int): DataResult<AnswerOutcome> {
            whileSending()
            return answer
        }
    }

    private val useCase = AnswerQuizUseCaseImpl(
        repository,
        auth.observeAuthState,
        UpdateCreditBalanceUseCase {
            saved += it
            AppResult.Success(Unit)
        },
    )

    private fun FakeAuthSession.signIn(userId: String) {
        state.value = AppResult.Success(AuthState.LoggedIn(Session(userId, "ash@example.com", "Ash", 0L)))
    }

    @Test
    fun `saves the balance of a scored answer`() = runTest {
        assertEquals(AppResult.Success(finished(balance = 30)), useCase(1, 2))
        answer = DataResult.Success(AnswerOutcome.Retry(1, 20, daily()))
        useCase(1, 1)

        assertEquals(listOf(30, 20), saved)
    }

    @Test
    fun `an answer without a balance saves nothing`() = runTest {
        answer = DataResult.Success(AnswerOutcome.Unavailable)
        useCase(1, 2)
        answer = DataResult.Failure(DataError.Network.NoConnection)

        assertEquals(AppResult.Failure(AppError.NoConnection), useCase(1, 2))
        assertEquals(emptyList<Int>(), saved)
    }

    @Test
    fun `the answer of another user is not saved as this one's balance`() = runTest {
        whileSending = { auth.signIn("u2") }

        useCase(1, 2)

        assertEquals(emptyList<Int>(), saved)
    }
}
