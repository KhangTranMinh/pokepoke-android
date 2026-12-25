package com.khangtm.pokepoke.feature.featureflag.impl.network

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.RefreshFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.DisableFeatureUseCase
import dagger.Lazy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test


class FeatureDisabledInterceptorTest {

    private val server = MockWebServer().apply { start() }
    private val disabled = mutableListOf<AppFeature?>()
    private var reloads = 0
    private val client = OkHttpClient.Builder()
        .addInterceptor(
            FeatureDisabledInterceptor(
                Lazy { DisableFeatureUseCase { disabled += it; AppResult.Success(Unit) } },
                Lazy { RefreshFeaturesUseCase { reloads++; AppResult.Success(Unit) } },
                CoroutineScope(Dispatchers.Unconfined),
            ),
        )
        .build()

    @After
    fun tearDown() {
        server.close()
    }

    /** The body the caller reads after the interceptor. */
    private fun call(code: Int, body: String): String {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
        return client.newCall(Request.Builder().url(server.url("/v1/quizzes/random")).build()).execute().use {
            assertEquals(code, it.code)
            it.body.string()
        }
    }

    private fun error(code: String, feature: String? = null) =
        """{"error":{"code":"$code","message":"x","requestId":"r"${feature?.let { ",\"feature\":\"$it\"" }.orEmpty()}}}"""

    @Test
    fun `403 feature_disabled turns the flag off, loads again and leaves the response as it is`() {
        val body = error("feature_disabled", "quiz")

        assertEquals(body, call(403, body))

        assertEquals(listOf<AppFeature?>(AppFeature.QUIZ), disabled)
        assertEquals(1, reloads)
    }

    @Test
    fun `an unknown or missing feature only loads again`() {
        call(403, error("feature_disabled", "teleport"))
        call(403, error("feature_disabled"))

        assertEquals(listOf<AppFeature?>(null, null), disabled)
        assertEquals(2, reloads)
    }

    @Test
    fun `other answers are ignored`() {
        call(403, error("reauth_failed"))
        call(403, error("plan_required", "quiz"))
        call(403, "<html>forbidden</html>")
        call(403, "{}")
        call(500, error("feature_disabled", "quiz"))
        call(200, "{}")

        assertEquals(emptyList<AppFeature?>(), disabled)
        assertEquals(0, reloads)
    }
}
