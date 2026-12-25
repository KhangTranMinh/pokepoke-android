package com.khangtm.pokepoke.feature.quiz.impl.domain.model

internal enum class QuizEmptyReason { DAILY_LIMIT, NO_QUIZ }

internal data class QuizBatch(val items: List<Quiz>, val daily: QuizDaily, val emptyReason: QuizEmptyReason?)
