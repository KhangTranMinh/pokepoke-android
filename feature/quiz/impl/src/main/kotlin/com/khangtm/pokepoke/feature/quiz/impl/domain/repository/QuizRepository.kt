package com.khangtm.pokepoke.feature.quiz.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizBatch

internal interface QuizRepository {
    suspend fun getBatch(): DataResult<QuizBatch>

    suspend fun answer(quizId: Long, optionId: Int): DataResult<AnswerOutcome>
}
