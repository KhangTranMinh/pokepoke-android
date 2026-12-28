package com.khangtm.pokepoke.feature.crossplatform.impl.di

import javax.inject.Qualifier

/**
 * `Boolean`: the two pages draw the badge that tells a tester what they are written in (`docs/host-api.md` of the
 * cross-platform repository). `:app` provides it from the flavor; off in prod.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ShowPageBadge
