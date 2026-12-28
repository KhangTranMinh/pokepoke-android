package com.khangtm.pokepoke.feature.credit.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/**
 * The Credit page: balance, top-up and the way to the history. Pushed from the Me tab, the chatbot and the reward shop, and by the
 * deeplink `me/credit`. Needs a signed-in user and the `credit_balance` or the `topup` flag; each part has its own.
 */
data object CreditNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen, NoInterruption {
    override val feature: AppFeature get() = AppFeature.CREDIT_BALANCE
    override val alternativeFeatures: Set<AppFeature> get() = setOf(AppFeature.TOPUP)
}
