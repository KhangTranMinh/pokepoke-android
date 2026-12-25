package com.khangtm.pokepoke.feature.featureflag.impl.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Backend `docs/api.md` §13.1. Works with or without a session: the flags are per user or per installation. */
internal interface FeatureApi {
    @GET("v1/features")
    suspend fun get(): FeaturesDto
}

/** No default: a `200` without `features` is a parse error and keeps the saved copy. */
@Serializable
internal data class FeaturesDto(val features: Map<String, Boolean>)
