package com.khangtm.pokepoke.feature.quiz.impl

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.AnswerOutcome
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.Quiz
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizBatch
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizDaily
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizEmptyReason
import com.khangtm.pokepoke.feature.quiz.impl.domain.model.QuizOption

internal val pikachu = PokemonSummary(25, "pikachu", "https://example.invalid/25.png", "https://example.invalid/t25.png")

internal fun quiz(id: Long, attemptsLeft: Int = 1, wrong: Set<Int> = emptySet()) = Quiz(
    id = id,
    imageUrl = "https://example.invalid/quiz/$id.png",
    options = listOf(QuizOption(1, "raichu"), QuizOption(2, "pikachu"), QuizOption(3, "eevee"), QuizOption(4, "jolteon")),
    attemptsLeft = attemptsLeft,
    wrongOptionIds = wrong,
)

internal fun daily(used: Int = 0, limit: Int = 10, resetsAt: Long = 100_000) = QuizDaily(limit, used, resetsAt)

internal fun batch(vararg ids: Long, daily: QuizDaily = daily(), reason: QuizEmptyReason? = null) =
    QuizBatch(ids.map { quiz(it) }, daily, reason)

internal fun finished(correct: Boolean = true, balance: Int = 30, daily: QuizDaily = daily(used = 1)) =
    AnswerOutcome.Finished(
        isCorrect = correct,
        correctOptionId = 2,
        pokemon = pikachu,
        creditEarned = if (correct) 10 else 0,
        creditBalance = balance,
        daily = daily,
    )
