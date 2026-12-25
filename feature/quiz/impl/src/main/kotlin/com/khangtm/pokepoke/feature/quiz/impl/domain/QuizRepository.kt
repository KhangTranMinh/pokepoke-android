package com.khangtm.pokepoke.feature.quiz.impl.domain

import com.khangtm.pokepoke.core.common.DataResult

internal interface QuizRepository {
    suspend fun getBatch(): DataResult<QuizBatch>

    suspend fun answer(quizId: Long, optionId: Int): DataResult<AnswerOutcome>
}
