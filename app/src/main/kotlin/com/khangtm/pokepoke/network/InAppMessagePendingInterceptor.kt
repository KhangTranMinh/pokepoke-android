package com.khangtm.pokepoke.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * A rule of this backend (`docs/api.md` §21.1): a response may carry `X-InApp-Pending: 1`, "a message is waiting for
 * you". The response passes through untouched; [onPending] only takes note.
 */
internal class InAppMessagePendingInterceptor(private val onPending: () -> Unit) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.header(HEADER) == "1") onPending()
        return response
    }

    companion object {
        const val HEADER = "X-InApp-Pending"
    }
}
