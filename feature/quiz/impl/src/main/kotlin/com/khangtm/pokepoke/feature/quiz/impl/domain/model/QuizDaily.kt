package com.khangtm.pokepoke.feature.quiz.impl.domain.model

/** The server's counters; the app never computes them. */
internal data class QuizDaily(val limit: Int, val used: Int, val resetsAtEpochMillis: Long)
