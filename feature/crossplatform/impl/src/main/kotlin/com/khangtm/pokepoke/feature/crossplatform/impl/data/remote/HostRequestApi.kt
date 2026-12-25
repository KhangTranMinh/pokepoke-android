package com.khangtm.pokepoke.feature.crossplatform.impl.data.remote

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Url

/**
 * The path comes from the embedded page: only what `SendHostRequestUseCase` accepted gets here. `Response` keeps HTTP
 * errors as answers.
 */
internal interface HostRequestApi {
    @GET
    suspend fun get(@Url path: String): Response<ResponseBody>

    @POST
    suspend fun post(@Url path: String, @Body body: RequestBody): Response<ResponseBody>

    @PUT
    suspend fun put(@Url path: String, @Body body: RequestBody): Response<ResponseBody>

    @DELETE
    suspend fun delete(@Url path: String): Response<ResponseBody>
}
