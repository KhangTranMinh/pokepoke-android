package com.khangtm.pokepoke.feature.credit.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/** The credit history of the account, pushed from the Me tab. Needs a signed-in user and the `credit_balance` flag. */
data object CreditHistoryNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen {
    override val feature = AppFeature.CREDIT_BALANCE
}
