package com.khangtm.pokepoke.feature.appearance.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceApi
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceDto
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.SelectionDto
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response

/** Answers that arrive late: after a newer one, or after the sign-out. */
class AppearanceAnswerOrderTest {

    private val answers = ArrayDeque<CompletableDeferred<AppearanceDto>>()

    private val api = object : AppearanceApi {
        override suspend fun appearance(): AppearanceDto =
            CompletableDeferred<AppearanceDto>().also(answers::addLast).await()

        override suspend fun save(selected: JsonObject): Response<AppearanceDto> = error("not saved here")
    }
    private val repository =
        AppearanceRepositoryImpl(FakeKeyValueStoreFactory(), api, HttpErrorCodeParser.None)

    private fun answer(frameId: String) = SelectionDto(frameId = frameId).let { AppearanceDto(it, it) }

    private suspend fun savedFrame() =
        (repository.observe("u1").first() as DataResult.Success).value?.appearance?.effective?.frameId

    @Test
    fun `an older answer does not replace a newer one`() = runTest {
        val older = async { repository.refresh("u1") { "u1" } }
        val newer = async { repository.refresh("u1") { "u1" } }
        runCurrent()

        answers[1].complete(answer("gold"))
        newer.await()
        answers[0].complete(answer("basic"))
        older.await()

        assertEquals("gold", savedFrame())
    }

    @Test
    fun `an answer asked before the sign-out is not saved after it`() = runTest {
        val asked = async { repository.refresh("u1") { "u1" } }
        runCurrent()

        repository.clear()
        answers[0].complete(answer("gold"))
        asked.await()

        assertNull(savedFrame())
    }
}
