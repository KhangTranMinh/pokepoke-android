package com.khangtm.pokepoke.feature.featureflag.impl.network

import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.RefreshFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.DisableFeatureUseCase
import dagger.Lazy
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.Response

@Serializable
internal data class FeatureDisabledEnvelope(val error: FeatureDisabledBody? = null)

@Serializable
internal data class FeatureDisabledBody(val code: String? = null, val feature: String? = null)

/**
 * On `403 feature_disabled` (backend `docs/api.md` §13.3): the flag is saved as off before the caller gets the answer,
 * then all flags are loaded again in the background. The response goes on unchanged.
 *
 * The use cases are [Lazy]: they need the API, which needs the OkHttp client that holds this interceptor.
 */
internal class FeatureDisabledInterceptor @Inject constructor(
    private val disableFeature: Lazy<DisableFeatureUseCase>,
    private val refreshFeatures: Lazy<RefreshFeaturesUseCase>,
    @param:ApplicationScope private val scope: CoroutineScope,
) : Interceptor {

    private val json = Json { ignoreUnknownKeys = true }

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code != FORBIDDEN) return response
        val error = errorOf(response)?.takeIf { it.code == FEATURE_DISABLED } ?: return response
        val feature = AppFeature.entries.firstOrNull { it.key == error.feature }
        // OkHttp calls interceptors on a thread that may block. A write error only leaves the reload to fix the flag.
        runBlocking { disableFeature.get()(feature) }
        scope.launch { refreshFeatures.get()() }
        return response
    }

    /** Null for a body of someone else (a proxy, another format). Only peeks: the body stays readable. */
    private fun errorOf(response: Response): FeatureDisabledBody? = try {
        json.decodeFromString<FeatureDisabledEnvelope>(response.peekBody(MAX_BODY_BYTES).string()).error
    } catch (e: IOException) {
        null
    } catch (e: SerializationException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }

    private companion object {
        const val FORBIDDEN = 403
        const val FEATURE_DISABLED = "feature_disabled"
        const val MAX_BODY_BYTES = 16L * 1024
    }
}
