package com.khangtm.pokepoke.feature.featureflag.impl.data.remote

import retrofit2.http.GET

/** Backend `docs/api.md` §13.1. Works with or without a session: the flags are per user or per installation. */
internal interface FeatureApi {
    @GET("v1/features")
    suspend fun get(): FeaturesDto
}
