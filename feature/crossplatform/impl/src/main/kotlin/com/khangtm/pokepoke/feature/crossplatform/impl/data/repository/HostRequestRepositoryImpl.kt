package com.khangtm.pokepoke.feature.crossplatform.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.crossplatform.impl.data.remote.HostRequestApi
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.model.HostAnswer
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.repository.HostRequestRepository
import javax.inject.Inject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Goes through the shared OkHttp client, so Bearer, refresh, `426`, `403` and the mock API work as for any call. */
internal class HostRequestRepositoryImpl @Inject constructor(
    private val api: HostRequestApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : HostRequestRepository {

    override suspend fun send(method: String, path: String, body: String?): DataResult<HostAnswer> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val response = when (method) {
                "GET" -> api.get(path)
                "POST" -> api.post(path, body.toJsonBody())
                "PUT" -> api.put(path, body.toJsonBody())
                "DELETE" -> api.delete(path)
                else -> error("Method not supported: $method")
            }
            // Retrofit has read the whole body already.
            val text = (response.body() ?: response.errorBody())?.string()
            HostAnswer(response.code(), text?.takeIf { it.isNotEmpty() })
        }

    /** `POST` and `PUT` need a body in OkHttp; a page without one (add to cart) sends an empty one. */
    private fun String?.toJsonBody(): RequestBody = orEmpty().toRequestBody(JSON)

    private companion object {
        private val JSON = "application/json; charset=utf-8".toMediaType()
    }
}
