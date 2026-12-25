package com.khangtm.pokepoke.feature.quiz.impl.navigation

import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import com.khangtm.pokepoke.feature.quiz.impl.R
import com.khangtm.pokepoke.ui.translation.R as TranslationR

/** The quiz in the Explore tab; hidden while the flag of [QuizNavKey] is off. */
internal val QuizExploreCard = ExploreCard(
    id = "quiz",
    order = 100,
    title = TranslationR.string.quiz_card_title,
    description = TranslationR.string.quiz_card_description,
    actionLabel = TranslationR.string.quiz_card_action,
    illustration = R.drawable.quiz_illustration,
    target = QuizNavKey,
)
