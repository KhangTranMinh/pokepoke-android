package com.khangtm.pokepoke.feature.crossplatform.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/**
 * The card collection, the Flutter page: pushed from the Explore tab and by the deeplink `collection`. Needs a
 * signed-in user and the `collection` flag.
 */
data object CollectionNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen {
    override val feature: AppFeature get() = AppFeature.COLLECTION
}
