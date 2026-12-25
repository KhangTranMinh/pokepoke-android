package com.khangtm.pokepoke.feature.quiz.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz.QuizRoute

internal val QuizEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<QuizNavKey> { QuizRoute() }
}
