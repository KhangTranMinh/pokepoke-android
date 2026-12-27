package com.khangtm.pokepoke.feature.appearance.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceApi
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceDto
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.SelectionDto
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceChange
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response

/** Answers that arrive late, and callers that ask at the same time. */
@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceAnswerOrderTest {

    private val answers = mutableListOf<CompletableDeferred<AppearanceDto>>()

    private val api = object : AppearanceApi {
        override suspend fun appearance(): AppearanceDto =
            CompletableDeferred<AppearanceDto>().also(answers::add).await()

        override suspend fun save(selected: JsonObject): Response<AppearanceDto> = Response.success(answer("gold"))
    }
    private val repository =
        AppearanceRepositoryImpl(FakeKeyValueStoreFactory(), api, HttpErrorCodeParser.None)

    private fun answer(frameId: String) = SelectionDto(frameId = frameId).let { AppearanceDto(it, it) }

    private suspend fun savedFrame() =
        (repository.observe("u1").first() as DataResult.Success).value?.appearance?.effective?.frameId

    @Test
    fun `an answer asked before a change was saved does not replace it`() = runTest {
        val older = async { repository.refresh("u1", afterChange = false) { "u1" } }
        runCurrent()
        val save = async { repository.save("u1", AppearanceChange.Frame("gold")) { "u1" } }
        runCurrent()

        answers[1].complete(answer("basic"))
        save.await()
        answers[0].complete(answer("basic"))
        older.await()

        assertEquals("gold", savedFrame())
    }

    @Test
    fun `callers that ask at the same time share one request`() = runTest {
        val first = async { repository.refresh("u1", afterChange = false) { "u1" } }
        val second = async { repository.refresh("u1", afterChange = false) { "u1" } }
        runCurrent()

        answers.single().complete(answer("gold"))

        assertEquals(DataResult.Success(Unit), first.await())
        assertEquals(DataResult.Success(Unit), second.await())
        assertEquals(1, answers.size)
    }

    @Test
    fun `after a change, a request already on its way is not an answer`() = runTest {
        val before = async { repository.refresh("u1", afterChange = false) { "u1" } }
        runCurrent()
        val after = async { repository.refresh("u1", afterChange = true) { "u1" } }
        runCurrent()

        answers[0].complete(answer("basic"))
        before.await()
        runCurrent()
        answers[1].complete(answer("gold"))
        after.await()

        assertEquals("gold", savedFrame())
    }

    @Test
    fun `a later caller asks again`() = runTest {
        repeat(2) { index ->
            val asked = async { repository.refresh("u1", afterChange = false) { "u1" } }
            runCurrent()
            answers[index].complete(answer("gold"))
            asked.await()
        }

        assertEquals(2, answers.size)
    }

    @Test
    fun `an answer asked before the sign-out is not saved after it`() = runTest {
        val asked = async { repository.refresh("u1", afterChange = false) { "u1" } }
        runCurrent()

        repository.clear()
        answers.single().complete(answer("gold"))
        asked.await()

        assertNull(savedFrame())
    }
}
