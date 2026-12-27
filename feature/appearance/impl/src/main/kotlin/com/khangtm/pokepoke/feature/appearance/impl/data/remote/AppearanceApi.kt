package com.khangtm.pokepoke.feature.appearance.impl.data.remote

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

/** Backend `docs/api.md` §20. */
internal interface AppearanceApi {
    @GET("v1/me/appearance")
    suspend fun appearance(): AppearanceDto

    /**
     * All four fields of `selected`, `null` included: a [JsonObject], because the converter leaves out the null
     * properties of a class. A [Response], because `plan_required` carries the plan in its body.
     */
    @PUT("v1/me/appearance")
    suspend fun save(@Body selected: JsonObject): Response<AppearanceDto>
}
