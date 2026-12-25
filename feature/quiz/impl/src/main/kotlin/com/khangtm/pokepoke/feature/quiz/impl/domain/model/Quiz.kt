package com.khangtm.pokepoke.feature.quiz.impl.domain.model

/** [imageUrl] is the silhouette; the answer is not known before the server says it. */
internal data class Quiz(
    val id: Long,
    val imageUrl: String,
    val options: List<QuizOption>,
    val attemptsLeft: Int,
    val wrongOptionIds: Set<Int>,
)

/** [name] is the API key of the Pokémon (`mr-mime`). */
internal data class QuizOption(val id: Int, val name: String)
