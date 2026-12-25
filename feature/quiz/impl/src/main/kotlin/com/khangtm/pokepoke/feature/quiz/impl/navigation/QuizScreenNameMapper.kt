package com.khangtm.pokepoke.feature.quiz.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val QuizScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        QuizNavKey -> ScreenView("quiz")
        else -> null
    }
}
