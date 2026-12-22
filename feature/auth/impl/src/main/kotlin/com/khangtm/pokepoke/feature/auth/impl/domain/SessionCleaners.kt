package com.khangtm.pokepoke.feature.auth.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner

/** Runs every cleaner and returns the first error, [sessionResult] included. */
internal suspend fun Set<SessionCleaner>.clearAll(sessionResult: AppResult<Unit>): AppResult<Unit> {
    val results = listOf(sessionResult) + map { it.clear() }
    return results.filterIsInstance<AppResult.Failure>().firstOrNull() ?: AppResult.Success(Unit)
}
