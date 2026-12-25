package com.khangtm.pokepoke.feature.featureflag.impl.domain.model

import com.khangtm.pokepoke.feature.featureflag.impl.domain.userId

/** The last load of this process that succeeded: for which user ([userId] null = signed out) and when. */
internal data class FeatureRefresh(val userId: String?, val atMillis: Long)
