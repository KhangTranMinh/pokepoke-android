package com.khangtm.pokepoke.core.network

import com.khangtm.pokepoke.core.network.ApiServiceFactory
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit

/** Creates Retrofit services that talk to [baseUrl] with [client] and [json]. */
fun ApiServiceFactory(baseUrl: String, client: OkHttpClient, json: Json): ApiServiceFactory =
    ApiServiceFactoryImpl(createRetrofit(baseUrl, client, json))

internal class ApiServiceFactoryImpl(
    private val retrofit: Retrofit,
) : ApiServiceFactory {
    override fun <T : Any> create(service: Class<T>): T = retrofit.create(service)
}
