package com.khangtm.pokepoke.feature.appupdate.impl.network

import com.khangtm.pokepoke.feature.appupdate.impl.data.local.AppUpdateMemory
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.Response

@Serializable
internal data class UpdateRequiredEnvelope(val error: UpdateRequiredBody? = null)

@Serializable
internal data class UpdateRequiredBody(
    val code: String? = null,
    val minVersion: String? = null,
    val updateUrl: String? = null,
)

/**
 * Notes every `426 update_required` answer (backend `docs/api.md` §12.2) so the app can block itself. The response
 * goes on unchanged: the caller fails as for any HTTP error, nothing is retried and the session is kept.
 */
internal class UpdateRequiredInterceptor @Inject constructor(
    private val memory: AppUpdateMemory,
) : Interceptor {

    private val json = Json { ignoreUnknownKeys = true }

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code == UPGRADE_REQUIRED) rejectionOf(response)?.let { memory.rejection.value = it }
        return response
    }

    /** Null for a `426` of someone else (a proxy, another format). Only peeks: the body stays readable. */
    private fun rejectionOf(response: Response): UpdateRejection? = try {
        json.decodeFromString<UpdateRequiredEnvelope>(response.peekBody(MAX_BODY_BYTES).string()).error
            ?.takeIf { it.code == UPDATE_REQUIRED }
            ?.let { UpdateRejection(it.minVersion, it.updateUrl) }
    } catch (e: IOException) {
        null
    } catch (e: SerializationException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }

    private companion object {
        const val UPGRADE_REQUIRED = 426
        const val UPDATE_REQUIRED = "update_required"
        const val MAX_BODY_BYTES = 16L * 1024
    }
}
