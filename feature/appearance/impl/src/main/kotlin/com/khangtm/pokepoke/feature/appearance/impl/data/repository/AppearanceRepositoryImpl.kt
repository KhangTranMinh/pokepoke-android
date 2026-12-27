package com.khangtm.pokepoke.feature.appearance.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.appearance.api.Appearance
import com.khangtm.pokepoke.feature.appearance.api.AppearanceSelection
import com.khangtm.pokepoke.feature.appearance.impl.data.local.SavedAppearance
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceApi
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceDto
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceErrorDto
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.SelectionDto
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceChange
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceDetails
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.FrameOption
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.SaveOutcome
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.ThemeOption
import com.khangtm.pokepoke.feature.appearance.impl.domain.repository.AppearanceRepository
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.HttpException

/** Must be a singleton: the order of the writes lives in memory. */
internal class AppearanceRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: AppearanceApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : AppearanceRepository {

    private val store = storeFactory.create(STORE_NAME)
    private val json = Json { ignoreUnknownKeys = true }

    /** Orders the answers: a request made before a newer answer was saved must not replace it. */
    private val issued = AtomicLong()
    private var kept = 0L
    private val writeLock = Mutex()

    private class Refresh(val userId: String, val number: Long, val result: DataResult<Unit>)

    private val refreshLock = Mutex()
    private val finished = AtomicLong()
    private var lastRefresh: Refresh? = null

    /** One change at a time: the next one starts from what this one saved. */
    private val saveLock = Mutex()

    override fun observe(userId: String): Flow<DataResult<AppearanceDetails?>> =
        store.observeString(KEY)
            .map { saved -> saved?.let(::read)?.takeIf { it.userId == userId }?.answer?.toDetails() }
            .asDataResult { DataError.Local.Read(it) }

    /** A copy that cannot be read is no copy: the next answer replaces it. */
    private fun read(saved: String): SavedAppearance? = try {
        json.decodeFromString<SavedAppearance>(saved)
    } catch (e: SerializationException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }

    override suspend fun refresh(
        userId: String,
        afterChange: Boolean,
        currentUserId: suspend () -> String?,
    ): DataResult<Unit> {
        val issuedBefore = issued.get()
        val finishedBefore = finished.get()
        return refreshLock.withLock {
            // Another caller's request that answers this one too. After a change, only one asked since then does.
            val shared = lastRefresh?.takeIf {
                it.userId == userId &&
                    if (afterChange) it.number > issuedBefore else finished.get() != finishedBefore
            }
            if (shared != null) return@withLock shared.result
            val asked = issued.incrementAndGet()
            val result = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
                keep(userId, currentUserId, api.appearance()) { asked }
            }
            lastRefresh = Refresh(userId, asked, result)
            finished.incrementAndGet()
            result
        }
    }

    override suspend fun save(
        userId: String,
        change: AppearanceChange,
        currentUserId: suspend () -> String?,
    ): DataResult<SaveOutcome> = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
        saveLock.withLock {
            // Asked first: the other app may have changed the icon or the theme since the saved copy.
            val latest = api.appearance()
            if (currentUserId() != userId) return@withLock SaveOutcome.Saved
            val response = api.save(latest.selected.changedBy(change))
            val answer = response.body()
            if (response.isSuccessful && answer != null) {
                // Newer than every question asked before it arrived.
                keep(userId, currentUserId, answer) { issued.incrementAndGet() }
                return@withLock SaveOutcome.Saved
            }
            // Peeked: the body is read again below, for the code of any other error.
            val error = response.errorBody()?.source()?.peek()?.readUtf8()?.let(::readError)?.error
            if (error?.code != PLAN_REQUIRED) throw HttpException(response)
            keep(userId, currentUserId, latest) { issued.incrementAndGet() }
            SaveOutcome.PlanRequired(tierOf(error.requiredPlan))
        }
    }

    private fun readError(body: String): AppearanceErrorDto? = try {
        json.decodeFromString<AppearanceErrorDto>(body)
    } catch (e: SerializationException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }

    private fun SelectionDto.changedBy(change: AppearanceChange): JsonObject {
        val avatar = if (change is AppearanceChange.Avatar) change.pokemonId else avatarPokemonId
        val frame = if (change is AppearanceChange.Frame) change.frameId else frameId
        val theme = if (change is AppearanceChange.Theme) change.themeId else themeId
        return JsonObject(
            mapOf(
                "avatarPokemonId" to JsonPrimitive(avatar),
                "frameId" to JsonPrimitive(frame),
                "themeId" to JsonPrimitive(theme),
                "iconId" to JsonPrimitive(iconId),
            ),
        )
    }

    private suspend fun keep(
        userId: String,
        currentUserId: suspend () -> String?,
        answer: AppearanceDto,
        order: () -> Long,
    ) {
        writeLock.withLock {
            val number = order()
            // Asked while holding the lock: a sign-out either is seen here or clears after this write.
            if (currentUserId() != userId || number < kept) return
            kept = number
            store.putString(KEY, json.encodeToString(SavedAppearance(userId, answer)))
        }
    }

    override suspend fun clear(): DataResult<Unit> = dataResultOf({ DataError.Local.Write(it) }) {
        writeLock.withLock {
            kept = issued.incrementAndGet()
            store.clear()
        }
    }

    private fun AppearanceDto.toDetails() = AppearanceDetails(
        appearance = Appearance(selected.toSelection(), effective.toSelection(), avatarImageUrl),
        frames = options.frames.map { FrameOption(it.id, tierOf(it.requiredPlan)) },
        themes = options.themes.map { ThemeOption(it.id, tierOf(it.requiredPlan)) },
    )

    private fun SelectionDto.toSelection() = AppearanceSelection(avatarPokemonId, frameId, themeId, iconId)

    private fun tierOf(plan: String?): PlanTier? =
        PlanTier.entries.firstOrNull { it != PlanTier.NONE && it.name.lowercase() == plan }

    internal companion object {
        const val STORE_NAME = "appearance"
        const val KEY = "saved"
        private const val PLAN_REQUIRED = "plan_required"
    }
}
