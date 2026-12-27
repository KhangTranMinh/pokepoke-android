package com.khangtm.pokepoke.feature.featureflag.impl.data.repository

import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.impl.data.remote.FeatureApi
import com.khangtm.pokepoke.feature.featureflag.impl.data.remote.FeaturesDto
import com.khangtm.pokepoke.feature.featureflag.impl.domain.model.FeatureRefresh
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test


@OptIn(ExperimentalCoroutinesApi::class)
class FeatureFlagRepositoryImplTest {

    private val storeFactory = FakeKeyValueStoreFactory()
    private val store = storeFactory.create(FeatureFlagRepositoryImpl.STORE_NAME)
    private val dispatcher = StandardTestDispatcher()
    private val scope = TestScope(dispatcher)
    private val server = MockWebServer().apply { start() }

    @After
    fun tearDown() {
        server.close()
    }

    private fun repository(api: FeatureApi) = FeatureFlagRepositoryImpl(
        storeFactory, api, HttpErrorCodeParser.None, Clock { 42L }, scope, dispatcher,
    )

    private fun httpRepository() = repository(createTestApiServiceFactory(server.url("/").toString()).create<FeatureApi>())

    /** Every load waits until the test answers it. */
    private class HeldApi : FeatureApi {
        val calls = mutableListOf<CompletableDeferred<FeaturesDto>>()
        override suspend fun get(): FeaturesDto = CompletableDeferred<FeaturesDto>().also { calls += it }.await()
    }

    private fun dto(vararg on: String) = FeaturesDto(on.associateWith { true })

    private fun respond(body: String, code: Int = 200) {
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())
    }

    private suspend fun savedValues() = store.observeAll().first()

    @Test
    fun `loads v1 features and saves every known flag, a missing key as off and an unknown one not at all`() = scope.runTest {
        respond("""{"features":{"quiz":true,"chatbot":false,"teleport":true}}""")
        val repository = httpRepository()

        assertEquals(DataResult.Success(Unit), repository.refresh("u1"))

        assertEquals("/v1/features", server.takeRequest().url.encodedPath)
        assertEquals(AppFeature.entries.associate { it.key to (it == AppFeature.QUIZ) }, savedValues())
        assertEquals(DataResult.Success(FeatureRefresh("u1", 42L)), repository.getLastRefresh())
        assertEquals(DataResult.Success(true), repository.observeSaved(AppFeature.QUIZ).first())
    }

    @Test
    fun `decodes the example of api md, which lists every flag of this version and one no longer used`() = scope.runTest {
        respond(example("backend_features.json"))

        assertEquals(DataResult.Success(Unit), httpRepository().refresh(null))

        val on = setOf(AppFeature.CREDIT_BALANCE, AppFeature.EVENT_TRACKING)
        assertEquals(AppFeature.entries.associate { it.key to (it in on) }, savedValues())
        val keys = Json.parseToJsonElement(example("backend_features.json")).jsonObject.getValue("features").jsonObject.keys
        // The server still lists the flag of the removed demo screen: it is read past and never saved.
        assertEquals(AppFeature.entries.map { it.key }.toSet() + "cross_platform_demo", keys)
    }

    private fun example(name: String) = requireNotNull(javaClass.classLoader?.getResource(name)).readText()

    @Test
    fun `a failed load keeps the saved copy and records nothing`() = scope.runTest {
        store.putBoolean("quiz", true)
        val repository = httpRepository()
        respond("{}", code = 503)
        assertEquals(DataResult.Failure(DataError.Network.Http(503)), repository.refresh(null))
        respond("""{"other":1}""")
        assertTrue((repository.refresh(null) as DataResult.Failure).error is DataError.Network.Parse)
        server.close()
        assertEquals(DataResult.Failure(DataError.Network.NoConnection), repository.refresh(null))

        assertEquals(mapOf<String, Any>("quiz" to true), savedValues())
        assertEquals(DataResult.Success(null), repository.getLastRefresh())
    }

    @Test
    fun `a load that finished counts for its user, also a failed one, and is not a last success`() = scope.runTest {
        val repository = httpRepository()
        assertEquals(DataResult.Success(false), repository.hasFinishedLoad("u1"))
        respond("{}", code = 503)

        repository.refresh("u1")

        assertEquals(DataResult.Success(true), repository.hasFinishedLoad("u1"))
        assertEquals(DataResult.Success(false), repository.hasFinishedLoad("u2"))
        assertEquals(DataResult.Success(null), repository.getLastRefresh())
    }

    @Test
    fun `without a saved copy there is no value`() = scope.runTest {
        val repository = httpRepository()

        assertEquals(DataResult.Success(null), repository.observeSaved(AppFeature.QUIZ).first())
        assertEquals(DataResult.Success(null), repository.observeOverride(AppFeature.QUIZ).first())
    }

    @Test
    fun `reads the forced values from their own store`() = scope.runTest {
        storeFactory.create(FeatureFlagRepositoryImpl.OVERRIDES_STORE_NAME).putBoolean("quiz", true)

        assertEquals(DataResult.Success(true), httpRepository().observeOverride(AppFeature.QUIZ).first())
    }

    @Test
    fun `callers for the same user share one load, which a cancelled caller does not stop`() = scope.runTest {
        val api = HeldApi()
        val repository = repository(api)

        val first = async { repository.refresh("u1") }
        val second = async { repository.refresh("u1") }
        runCurrent()
        first.cancel()
        assertEquals(1, api.calls.size)
        api.calls[0].complete(dto("quiz"))

        assertEquals(DataResult.Success(Unit), second.await())
        assertEquals(true, savedValues()["quiz"])

        val third = async { repository.refresh("u1") }
        runCurrent()
        assertEquals(2, api.calls.size)
        api.calls[1].complete(dto())
        third.await()
    }

    @Test
    fun `an answer for the previous user that arrives late is dropped`() = scope.runTest {
        val api = HeldApi()
        val repository = repository(api)

        val old = async { repository.refresh(null) }
        runCurrent()
        val new = async { repository.refresh("u1") }
        runCurrent()
        api.calls[1].complete(dto("quiz"))
        new.await()
        api.calls[0].complete(dto("chatbot"))
        old.await()

        assertEquals(DataResult.Success(true), repository.hasFinishedLoad("u1"))
        assertEquals(true, savedValues()["quiz"])
        assertEquals(false, savedValues()["chatbot"])
        assertEquals(DataResult.Success(FeatureRefresh("u1", 42L)), repository.getLastRefresh())
    }

    @Test
    fun `a dropped load of the previous user does not count`() = scope.runTest {
        val api = HeldApi()
        val repository = repository(api)
        val old = async { repository.refresh("u1") }
        runCurrent()
        val new = async { repository.refresh("u2") }
        runCurrent()

        api.calls[0].complete(dto())
        old.await()

        assertEquals(DataResult.Success(false), repository.hasFinishedLoad("u1"))
        assertEquals(DataResult.Success(false), repository.hasFinishedLoad("u2"))
        api.calls[1].complete(dto())
        new.await()
        assertEquals(DataResult.Success(true), repository.hasFinishedLoad("u2"))
    }

    @Test
    fun `disable saves off, drops a running load and the next load is a new one`() = scope.runTest {
        val api = HeldApi()
        val repository = repository(api)
        val running = async { repository.refresh("u1") }
        runCurrent()

        assertEquals(DataResult.Success(Unit), repository.disable(AppFeature.QUIZ))
        val reload = async { repository.refresh("u1") }
        runCurrent()
        api.calls[0].complete(dto("quiz"))
        running.await()
        assertEquals(false, savedValues()["quiz"])

        api.calls[1].complete(dto("chatbot"))
        reload.await()
        assertEquals(true, savedValues()["chatbot"])
    }

    @Test
    fun `disable of an unknown feature writes nothing`() = scope.runTest {
        assertEquals(DataResult.Success(Unit), httpRepository().disable(null))

        assertEquals(emptyMap<String, Any>(), savedValues())
    }

    @Test
    fun `storage errors are failure results`() = scope.runTest {
        store.failWith = IllegalStateException("disk")
        respond("""{"features":{}}""")
        val repository = httpRepository()

        assertTrue((repository.refresh(null) as DataResult.Failure).error is DataError.Local.Write)
        assertTrue((repository.disable(AppFeature.QUIZ) as DataResult.Failure).error is DataError.Local.Write)
        assertTrue(repository.observeSaved(AppFeature.QUIZ).first() is DataResult.Failure)
    }

    @Test
    fun `the paused notice is kept in memory`() = scope.runTest {
        val repository = httpRepository()

        repository.setPausedNotice(true)

        assertEquals(DataResult.Success(true), repository.observePausedNotice().first())
    }
}
