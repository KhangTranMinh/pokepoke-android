package com.khangtm.pokepoke.debugtool.mock

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Answers the routes of [MOCK_ROUTES] while the Mock API switch is on, after a short delay and with the header
 * [MOCK_HEADER]. Every other request, and every request while the switch is off, goes to the network.
 */
internal class MockBackendInterceptor(
    private val settings: MockSettings,
    private val delayMillis: Long,
    private val routes: List<MockRoute>,
    private val readAsset: (String) -> ByteArray,
) : Interceptor {

    @Inject
    constructor(@ApplicationContext context: Context, settings: MockSettings) : this(
        settings,
        DELAY_MILLIS,
        MOCK_ROUTES,
        { asset -> context.assets.open("$ASSET_FOLDER/$asset").use { it.readBytes() } },
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.pathSegments
        val route = routes.firstOrNull { it.matches(request.method, path) } ?: return chain.proceed(request)
        // OkHttp calls interceptors on a thread that may block. Settings that cannot be read count as "off".
        val config = runBlocking { settings.config.catch { emit(MockConfig()) }.first() }
        if (!config.enabled) return chain.proceed(request)

        val scenario = route.scenario(config.scenarios[route.id])
        val body = readAsset(scenario.asset)
        Thread.sleep(delayMillis)
        if (chain.call().isCanceled()) throw IOException("Canceled")
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(scenario.status)
            .message("Mock ${scenario.id}")
            .header("Content-Type", JSON)
            .header(MOCK_HEADER, "1")
            .body(body.toResponseBody(JSON.toMediaType()))
            .build()
    }

    companion object {
        const val MOCK_HEADER = "X-Mock"
        const val ASSET_FOLDER = "mock"
        private const val JSON = "application/json"
        private const val DELAY_MILLIS = 400L
    }
}
