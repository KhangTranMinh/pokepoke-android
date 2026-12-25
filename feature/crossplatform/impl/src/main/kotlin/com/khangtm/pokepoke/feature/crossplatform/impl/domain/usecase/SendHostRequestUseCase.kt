package com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.repository.HostRequestRepository
import javax.inject.Inject

internal sealed interface HostRequestOutcome {
    data class Answered(val status: Int, val body: String?) : HostRequestOutcome

    /** The method and path pair is not one an embedded page may call. Nothing was sent. */
    data object Refused : HostRequestOutcome
}

/** A request of an embedded page, sent with the session of the app. */
internal interface SendHostRequestUseCase {
    suspend operator fun invoke(method: String, path: String, body: String?): AppResult<HostRequestOutcome>
}

internal class SendHostRequestUseCaseImpl @Inject constructor(
    private val repository: HostRequestRepository,
) : SendHostRequestUseCase {

    override suspend fun invoke(method: String, path: String, body: String?): AppResult<HostRequestOutcome> {
        if (ALLOWED.none { (allowedMethod, allowedPath) -> method == allowedMethod && allowedPath.matches(path) }) {
            return AppResult.Success(HostRequestOutcome.Refused)
        }
        return repository.send(method, path, body).toAppResult()
            .map { HostRequestOutcome.Answered(it.status, it.body) }
    }

    private companion object {
        /** A reward id: ASCII digits, no sign, no leading zero, fits a `Long`. */
        private const val ID = "[1-9][0-9]{0,17}"

        /**
         * Backend `docs/api.md` §18, plus the balance and the flags. The whole path must match, so a query, `..`,
         * `%2F`, a leading `/` or an absolute URL never does.
         */
        private val ALLOWED: List<Pair<String, Regex>> = listOf(
            "GET" to Regex("v1/rewards"),
            "GET" to Regex("v1/me/cart"),
            "PUT" to Regex("v1/me/cart/items/$ID"),
            "DELETE" to Regex("v1/me/cart/items/$ID"),
            "POST" to Regex("v1/me/checkout"),
            "GET" to Regex("v1/me/rewards"),
            "GET" to Regex("v1/me/credit"),
            "GET" to Regex("v1/features"),
        )
    }
}
