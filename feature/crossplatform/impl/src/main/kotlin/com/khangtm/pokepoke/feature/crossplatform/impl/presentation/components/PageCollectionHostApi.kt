package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostPage
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostRequestOutcome
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.collection_host.CollectionHostApi
import com.khangtm.pokepoke.collection_host.CollectionHostResponse
import com.khangtm.pokepoke.collection_host.CollectionNetworkException

/** `CollectionHostApi` of the Flutter library, the same way as [PageHostApi] for the other one. */
internal class PageCollectionHostApi(private val sendHostRequest: SendHostRequestUseCase) : CollectionHostApi {

    override suspend fun send(method: String, path: String, body: String?): CollectionHostResponse =
        when (val result = sendHostRequest(HostPage.COLLECTION, method, path, body)) {
            is AppResult.Success -> when (val outcome = result.value) {
                is HostRequestOutcome.Answered -> CollectionHostResponse(outcome.status, outcome.body)
                HostRequestOutcome.Refused -> throw IllegalArgumentException("Not allowed: $method $path")
            }
            is AppResult.Failure -> throw when (result.error) {
                AppError.NoConnection -> CollectionNetworkException()
                else -> IllegalStateException("Request failed: $method $path")
            }
        }
}
