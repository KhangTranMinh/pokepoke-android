package com.khangtm.pokepoke.debugtool.network

import java.io.IOException
import javax.inject.Inject
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Request
import okhttp3.Response
import okio.Buffer

/**
 * Records every call into [NetworkLogStore]. Bodies are kept only when they are text and at most [MAX_BODY_BYTES].
 * Sensitive headers and the tokens in JSON bodies are masked before an entry reaches the store.
 */
internal class DebugNetworkInterceptor @Inject constructor(
    private val store: NetworkLogStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val id = store.newId()
        val startedAt = System.currentTimeMillis()
        val requestBody = readRequestBody(request)
        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            store.add(entry(id, request, requestBody, null, startedAt, error = e.toString()))
            throw e
        }
        store.add(entry(id, request, requestBody, response, startedAt, error = null))
        return response
    }

    private fun entry(
        id: Long,
        request: Request,
        requestBody: String?,
        response: Response?,
        startedAt: Long,
        error: String?,
    ) = NetworkLogEntry(
        id = id,
        method = request.method,
        url = request.url.toString(),
        path = request.url.encodedPath + request.url.encodedQuery?.let { "?$it" }.orEmpty(),
        requestHeaders = request.headers.redacted(),
        // The whole body of this one request is the FCM token.
        requestBody = requestBody?.let { if (request.url.encodedPath.endsWith(PUSH_TOKEN_PATH)) MASK else it.redactTokens() },
        responseCode = response?.code,
        responseHeaders = response?.headers?.redacted().orEmpty(),
        responseBody = response?.let(::readResponseBody)?.redactTokens(),
        error = error,
        durationMs = System.currentTimeMillis() - startedAt,
        timestampMs = startedAt,
    )

    private fun readRequestBody(request: Request): String? {
        val body = request.body ?: return null
        if (body.isOneShot() || body.isDuplex() || !body.contentType().isText()) return null
        val length = body.contentLength()
        if (length > MAX_BODY_BYTES) return null
        val buffer = Buffer()
        body.writeTo(buffer)
        return buffer.readUtf8()
    }

    private fun readResponseBody(response: Response): String? {
        val body = response.body
        if (!body.contentType().isText()) return null
        return response.peekBody(MAX_BODY_BYTES).string()
    }

    companion object {
        const val MAX_BODY_BYTES = 250L * 1024
        const val MASK = "••••"
        private const val PUSH_TOKEN_PATH = "/push-token"
        private val SENSITIVE_HEADERS = setOf("authorization", "proxy-authorization", "cookie", "set-cookie")

        /**
         * The opening `"key": "` (group 1) and the string value of a token key. A regex, not a JSON parser, so that
         * the rest of the body stays as it was and a cut off or invalid body is masked too: the value ends at the
         * first unescaped quote, or at the end of the text.
         */
        private val TOKEN_VALUE = Regex(
            """("(?:accessToken|refreshToken|idToken)"\s*:\s*")[^"\\]*+(?:\\[\s\S][^"\\]*+)*+\\?""",
        )

        private fun String.redactTokens(): String = TOKEN_VALUE.replace(this) { it.groupValues[1] + MASK }

        private fun Headers.redacted(): List<Pair<String, String>> =
            map { (name, value) -> name to if (name.lowercase() in SENSITIVE_HEADERS) MASK else value }

        private fun MediaType?.isText(): Boolean {
            if (this == null) return false
            return type == "text" || subtype.contains("json") || subtype.contains("xml") ||
                subtype == "x-www-form-urlencoded"
        }
    }
}
