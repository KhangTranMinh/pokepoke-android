package com.khangtm.pokepoke.feature.featureflag.impl.data.remote

import kotlinx.serialization.Serializable

/** No default: a `200` without `features` is a parse error and keeps the saved copy. */
@Serializable
internal data class FeaturesDto(val features: Map<String, Boolean>)
