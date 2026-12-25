package com.khangtm.pokepoke.feature.quiz.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey

private val QuizPattern = DeepLinkPattern("quiz")

/** `pokepoke://quiz` opens the quiz above the Explore tab; login and the flag are up to the interceptors. */
internal val QuizDeepLinkHandler = DeepLinkHandler { link ->
    QuizPattern.match(link)?.let { NavRequest.ResetTo(listOf(ExploreNavKey, QuizNavKey)) }
}
