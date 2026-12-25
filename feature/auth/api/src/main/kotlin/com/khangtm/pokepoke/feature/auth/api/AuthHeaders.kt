package com.khangtm.pokepoke.feature.auth.api

/**
 * A request carrying this header gets no `Authorization`, and a `401` to it neither refreshes nor ends the session.
 * The auth interceptor removes it before the request is sent.
 */
const val SKIP_AUTH_HEADER = "X-Skip-Auth"
