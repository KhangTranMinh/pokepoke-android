package com.khangtm.pokepoke.feature.chatbot.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/** The chatbot, opened by the floating button or the `chatbot` deeplink. Needs a signed-in user and the `chatbot` flag. */
data object ChatbotNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen {
    override val feature = AppFeature.CHATBOT
}
