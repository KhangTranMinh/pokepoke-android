package com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.repository.HostRequestRepository
import javax.inject.Inject

/** The embedded page asking: each one has its own list of what it may call. */
internal enum class HostPage { REWARDS, COLLECTION }

internal sealed interface HostRequestOutcome {
    data class Answered(val status: Int, val body: String?) : HostRequestOutcome

    /** The method and path pair is not one this page may call. Nothing was sent. */
    data object Refused : HostRequestOutcome
}

/** A request of an embedded page, sent with the session of the app. */
internal interface SendHostRequestUseCase {
    suspend operator fun invoke(page: HostPage, method: String, path: String, body: String?): AppResult<HostRequestOutcome>
}

internal class SendHostRequestUseCaseImpl @Inject constructor(
    private val repository: HostRequestRepository,
) : SendHostRequestUseCase {

    override suspend fun invoke(
        page: HostPage,
        method: String,
        path: String,
        body: String?,
    ): AppResult<HostRequestOutcome> {
        val allowed = ALLOWED.getValue(page)
        if (allowed.none { (allowedMethod, allowedPath) -> method == allowedMethod && allowedPath.matches(path) }) {
            return AppResult.Success(HostRequestOutcome.Refused)
        }
        return repository.send(method, path, body).toAppResult()
            .map { HostRequestOutcome.Answered(it.status, it.body) }
    }

    private companion object {
        /** A reward id: ASCII digits, no sign, no leading zero, fits a `Long`. */
        private const val ID = "[1-9][0-9]{0,17}"

        /**
         * What each page calls (backend `docs/api.md` §18.1-18.3 the shop, §18.4 the collection), nothing more. The
         * whole path must match, so a query, `..`, `%2F`, a leading `/` or an absolute URL never does.
         */
        private val ALLOWED: Map<HostPage, List<Pair<String, Regex>>> = mapOf(
            HostPage.REWARDS to listOf(
                "GET" to Regex("v1/rewards"),
                "GET" to Regex("v1/me/cart"),
                "PUT" to Regex("v1/me/cart/items/$ID"),
                "DELETE" to Regex("v1/me/cart/items/$ID"),
                "POST" to Regex("v1/me/checkout"),
            ),
            HostPage.COLLECTION to listOf("GET" to Regex("v1/me/rewards")),
        )
    }
}
