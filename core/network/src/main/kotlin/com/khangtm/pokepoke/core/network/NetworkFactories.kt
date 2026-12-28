package com.khangtm.pokepoke.core.network

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

private const val CONNECT_TIMEOUT_SECONDS = 10L
private const val READ_TIMEOUT_SECONDS = 15L

/** The [Json] of the API: unknown keys ignored, nulls left out, bad values replaced by the default. */
fun createJson(): Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
}

/**
 * Order, outermost first: [interceptors], [observers], [mocks]. A mock is innermost, so it sees the request as it would be
 * sent and observers see its response. All are application interceptors.
 */
fun createOkHttpClient(
    interceptors: Set<Interceptor>,
    observers: Set<Interceptor> = emptySet(),
    mocks: Set<Interceptor> = emptySet(),
): OkHttpClient =
    OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .apply { (interceptors.toList() + observers + mocks).forEach { addInterceptor(it) } }
        .build()

internal fun createRetrofit(baseUrl: String, client: OkHttpClient, json: Json): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
