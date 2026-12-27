package com.khangtm.pokepoke.feature.quiz.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/** "Who's that Pokémon?". Needs a signed-in user and the `quiz` flag. */
data object QuizNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen, NoInterruption {
    override val feature = AppFeature.QUIZ
}
