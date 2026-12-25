package com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.model.HostAnswer
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.repository.HostRequestRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SendHostRequestUseCaseTest {

    private val sent = mutableListOf<String>()
    private var answer: DataResult<HostAnswer> = DataResult.Success(HostAnswer(200, "{}"))

    private val repository = object : HostRequestRepository {
        override suspend fun send(method: String, path: String, body: String?): DataResult<HostAnswer> {
            sent += "$method $path"
            return answer
        }
    }

    private val useCase = SendHostRequestUseCaseImpl(repository)

    @Test
    fun `every pair of the reward shop and the balance and the flags is sent`() = runTest {
        val allowed = listOf(
            "GET" to "v1/rewards",
            "GET" to "v1/me/cart",
            "PUT" to "v1/me/cart/items/7",
            "DELETE" to "v1/me/cart/items/999999999999999999",
            "POST" to "v1/me/checkout",
            "GET" to "v1/me/rewards",
            "GET" to "v1/me/credit",
            "GET" to "v1/features",
        )

        allowed.forEach { (method, path) ->
            assertEquals(
                "$method $path",
                AppResult.Success(HostRequestOutcome.Answered(200, "{}")),
                useCase(method, path, null),
            )
        }
        assertEquals(allowed.map { (method, path) -> "$method $path" }, sent)
    }

    @Test
    fun `anything else is refused and nothing is sent`() = runTest {
        val paths = listOf(
            "", "v1", "v1/me", "v1/me/sessions", "v1/auth/logout", "v1/auth/refresh", "v1/me/credit/entries",
            "v1/events", "v1/heartbeat",
            "/v1/rewards", "v1/rewards/", "v1//rewards", "V1/rewards", "v1/Rewards", " v1/rewards", "v1/rewards ",
            "v1/rewards\n", "v1\\rewards",
            "v1/rewards?x=1", "v1/rewards?", "v1/me/credit?limit=1", "v1/rewards#a", "v1/rewards;a=1",
            "v1/rewards/../me/sessions", "v1/me/cart/../sessions", "v1/me/cart/items/..", "v1/me/cart/items/.",
            "v1/me/cart/items/7/..", "v1/me/cart/items/7/", "v1/me/cart/items/",
            "v1/me/cart/items/%2E%2E", "v1/me/cart/items/%2e%2e", "v1/me/cart/items/7%2F..", "v1%2Frewards",
            "v1/me%2Fcredit", "v1/rewards%3Fx=1", "v1/re%77ards",
            "v1/me/cart/items/0", "v1/me/cart/items/07", "v1/me/cart/items/-1", "v1/me/cart/items/+1",
            "v1/me/cart/items/abc", "v1/me/cart/items/7a", "v1/me/cart/items/1234567890123456789",
            "v1/me/cart/items/\u0661",
            "https://evil.example/v1/rewards", "http://evil.example/v1/features", "//evil.example/v1/rewards",
            "evil.example/v1/rewards", "v1/rewards@evil.example",
        )
        val pairs = paths.flatMap { path -> listOf("GET", "PUT", "DELETE", "POST").map { it to path } } + listOf(
            "get" to "v1/rewards",
            "" to "v1/rewards",
            "PATCH" to "v1/rewards",
            "HEAD" to "v1/features",
            "POST" to "v1/rewards",
            "DELETE" to "v1/me/cart",
            "GET" to "v1/me/cart/items/7",
            "POST" to "v1/me/cart/items/7",
            "GET" to "v1/me/checkout",
            "PUT" to "v1/me/credit",
            "DELETE" to "v1/me/rewards",
        )

        pairs.forEach { (method, path) ->
            assertEquals("$method $path", AppResult.Success(HostRequestOutcome.Refused), useCase(method, path, "{}"))
        }
        assertEquals(emptyList<String>(), sent)
    }

    @Test
    fun `a failure of the repository becomes an app error`() = runTest {
        answer = DataResult.Failure(DataError.Network.Timeout)

        assertEquals(AppResult.Failure(AppError.NoConnection), useCase("GET", "v1/rewards", null))
    }
}
