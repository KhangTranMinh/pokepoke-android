package com.khangtm.pokepoke.feature.appearance.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.appearance.api.AppearanceSelection
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceChange
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceDetails
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.FrameOption
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.SaveOutcome
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** The wire of backend `docs/api.md` §20 on a `MockWebServer`. */
class AppearanceRepositoryImplTest {

    private val server = MockWebServer()
    private val stores = FakeKeyValueStoreFactory()
    private lateinit var repository: AppearanceRepositoryImpl
    private var signedIn: String? = "u1"

    @Before
    fun start() {
        server.start()
        repository = newRepository()
    }

    @After
    fun stop() = server.close()

    private fun newRepository() = AppearanceRepositoryImpl(
        stores,
        createTestApiServiceFactory(server.url("/").toString(), emptySet()).create(),
        HttpErrorCodeParser { body -> Regex("\"code\":\"([a-z_]+)\"").find(body)?.groupValues?.get(1) },
    )

    private fun enqueue(body: String, code: Int = 200) =
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())

    private fun answer(selectedFrame: String = "\"gold\"", effectiveFrame: String = "null", theme: String = "null") =
        """{"selected":{"avatarPokemonId":25,"frameId":$selectedFrame,"themeId":$theme,"iconId":"ball"},
            "effective":{"avatarPokemonId":25,"frameId":$effectiveFrame,"themeId":null,"iconId":null},
            "avatarImageUrl":"https://img/25.png",
            "options":{"frames":[{"id":"basic","requiredPlan":"monthly"},{"id":"gold","requiredPlan":"yearly"},
              {"id":"diamond","requiredPlan":"lifetime"}],"themes":[],"icons":[]}}"""

    private suspend fun refresh(userId: String = "u1") = repository.refresh(userId, afterChange = false) { signedIn }

    private suspend fun saved(userId: String = "u1"): AppearanceDetails? =
        (repository.observe(userId).first() as DataResult.Success).value

    @Test
    fun `what is picked and what is effective are kept apart`() = runBlocking {
        enqueue(answer())

        assertEquals(DataResult.Success(Unit), refresh())

        val details = saved()!!
        assertEquals("gold", details.appearance.selected.frameId)
        assertNull(details.appearance.effective.frameId)
        assertEquals("https://img/25.png", details.appearance.avatarImageUrl)
        assertEquals(
            listOf(FrameOption("basic", PlanTier.MONTHLY), FrameOption("gold", PlanTier.YEARLY), FrameOption("diamond", null)),
            details.frames,
        )
    }

    @Test
    fun `offline the saved copy is still there, for its owner only`() = runBlocking {
        enqueue(answer())
        refresh()
        server.close()

        val reopened = newRepository()

        assertEquals(DataResult.Failure(DataError.Network.NoConnection), reopened.refresh("u1", afterChange = false) { signedIn })
        val selected = (reopened.observe("u1").first() as DataResult.Success).value!!.appearance.selected
        assertEquals(AppearanceSelection(25, "gold", null, "ball"), selected)
        assertNull((reopened.observe("u2").first() as DataResult.Success).value)
    }

    @Test
    fun `saving sends all four fields, unknown ids included and nulls written`() = runBlocking {
        enqueue(answer(selectedFrame = "\"diamond\"", theme = "\"shadow\""))
        enqueue(answer(selectedFrame = "\"diamond\"", theme = "\"shadow\""))

        val result = repository.save("u1", AppearanceChange.Avatar(null)) { signedIn }

        assertEquals(DataResult.Success(SaveOutcome.Saved), result)
        server.takeRequest()
        val put = server.takeRequest()
        assertEquals("PUT /v1/me/appearance HTTP/1.1", put.requestLine)
        assertEquals(
            """{"avatarPokemonId":null,"frameId":"diamond","themeId":"shadow","iconId":"ball"}""",
            put.body?.utf8(),
        )
    }

    @Test
    fun `plan_required names the plan and keeps what the server has`() = runBlocking {
        enqueue(answer(selectedFrame = "null"))
        enqueue("""{"error":{"code":"plan_required","message":"x","requiredPlan":"yearly"}}""", 403)

        val result = repository.save("u1", AppearanceChange.Frame("gold")) { signedIn }

        assertEquals(DataResult.Success(SaveOutcome.PlanRequired(PlanTier.YEARLY)), result)
        assertNull(saved()!!.appearance.selected.frameId)
    }

    @Test
    fun `another refusal keeps its code`() = runBlocking {
        enqueue(answer())
        enqueue("""{"error":{"code":"feature_disabled","feature":"appearance"}}""", 403)

        val result = repository.save("u1", AppearanceChange.Frame(null)) { signedIn }

        assertEquals(DataResult.Failure(DataError.Network.Http(403, "feature_disabled")), result)
    }

    @Test
    fun `an answer for a user who has left is not saved`() = runBlocking {
        enqueue(answer())
        signedIn = "u2"

        refresh("u1")

        assertNull(saved("u1"))
    }

    @Test
    fun `saving a theme keeps the avatar, the frame and the icon`() = runBlocking {
        enqueue(answer())
        enqueue(answer())

        repository.save("u1", AppearanceChange.Theme("water")) { signedIn }

        server.takeRequest()
        assertEquals(
            """{"avatarPokemonId":25,"frameId":"gold","themeId":"water","iconId":"ball"}""",
            server.takeRequest().body?.utf8(),
        )
    }
}
