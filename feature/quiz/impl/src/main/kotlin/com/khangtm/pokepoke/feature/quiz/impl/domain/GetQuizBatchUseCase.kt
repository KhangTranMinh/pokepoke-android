package com.khangtm.pokepoke.feature.quiz.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/** The next quizzes: unfinished ones first, never more than the day still allows. */
internal fun interface GetQuizBatchUseCase {
    suspend operator fun invoke(): AppResult<QuizBatch>
}

internal class GetQuizBatchUseCaseImpl @Inject constructor(
    private val repository: QuizRepository,
) : GetQuizBatchUseCase {
    override suspend fun invoke(): AppResult<QuizBatch> = repository.getBatch().toAppResult()
}
