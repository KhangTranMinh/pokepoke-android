package com.khangtm.pokepoke.core.network

import javax.inject.Qualifier

/** Base URL of the API, provided by `:app` from `BuildConfig.BASE_URL` (per flavor, set in `configs/env/config.toml`); never hardcoded. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl

/**
 * Extra OkHttp interceptors that may change the traffic (e.g. headers, auth). Their order among themselves is not defined, so
 * they must not depend on each other. `:core:network` declares an empty `@Multibinds Set<Interceptor>`.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppInterceptors

/**
 * Interceptors that only watch traffic (never change it), always added after every [AppInterceptors] one, so they see each
 * request as it is sent, including a resend. `:core:network` declares an empty `@Multibinds Set<Interceptor>`.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NetworkObservers

/**
 * Interceptors that answer a request themselves instead of the server (mock API of the debug tool), added after every
 * [NetworkObservers] one. They are innermost, so headers, auth and the network log behave as with a real server, and
 * they must call `proceed` for every request they do not answer. `:core:network` declares an empty
 * `@Multibinds Set<Interceptor>`; builds without `:debugtool` (prod) contribute nothing.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NetworkMocks
