package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostPage
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostRequestOutcome
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostNetworkException
import com.khangtm.pokepoke.rewards.HostResponse

/**
 * `HostApi` of the library: turns the results of the use case back into what the page expects (`docs/host-api.md` of
 * the cross-platform repository). Cancellation passes through untouched.
 */
internal class PageHostApi(private val sendHostRequest: SendHostRequestUseCase) : HostApi {

    override suspend fun send(method: String, path: String, body: String?): HostResponse =
        when (val result = sendHostRequest(HostPage.REWARDS, method, path, body)) {
            is AppResult.Success -> when (val outcome = result.value) {
                is HostRequestOutcome.Answered -> HostResponse(outcome.status, outcome.body)
                HostRequestOutcome.Refused -> throw IllegalArgumentException("Not allowed: $method $path")
            }
            is AppResult.Failure -> throw when (result.error) {
                AppError.NoConnection -> HostNetworkException()
                else -> IllegalStateException("Request failed: $method $path")
            }
        }
}
