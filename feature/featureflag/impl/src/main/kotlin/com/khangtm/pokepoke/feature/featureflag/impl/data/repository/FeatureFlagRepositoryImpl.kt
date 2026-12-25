package com.khangtm.pokepoke.feature.featureflag.impl.data.repository

import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.common.flatMap
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.impl.data.remote.FeatureApi
import com.khangtm.pokepoke.feature.featureflag.impl.domain.model.FeatureRefresh
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Must be a singleton: the shared load and the pending notice live in memory. */
internal class FeatureFlagRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: FeatureApi,
    private val errorCodeParser: HttpErrorCodeParser,
    private val clock: Clock,
    @param:ApplicationScope private val scope: CoroutineScope,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : FeatureFlagRepository {

    private val saved = storeFactory.create(STORE_NAME)
    private val overrides = storeFactory.create(OVERRIDES_STORE_NAME)
    private val pausedNotice = MutableStateFlow(false)

    private class InFlight(val userId: String?, val result: Deferred<DataResult<Unit>>)

    /** Guards the four fields below and the writes to [saved]. */
    private val lock = Mutex()
    private var generation = 0
    private var inFlight: InFlight? = null
    private var lastRefresh: FeatureRefresh? = null
    private var finishedUserId: String? = null

    override fun observeSaved(feature: AppFeature): Flow<DataResult<Boolean?>> =
        saved.observeBoolean(feature.key).asDataResult { DataError.Local.Read(it) }

    override fun observeOverride(feature: AppFeature): Flow<DataResult<Boolean?>> =
        overrides.observeBoolean(feature.key).asDataResult { DataError.Local.Read(it) }

    override suspend fun refresh(userId: String?): DataResult<Unit> {
        val running = lock.withLock {
            inFlight?.takeIf { it.userId == userId && it.result.isActive }?.result ?: run {
                val mine = ++generation
                scope.async(ioDispatcher) { load(userId, mine) }.also { inFlight = InFlight(userId, it) }
            }
        }
        return running.await()
    }

    private suspend fun load(userId: String?, mine: Int): DataResult<Unit> {
        val result = loadAndSave(userId, mine)
        lock.withLock { if (mine == generation) finishedUserId = userId }
        return result
    }

    private suspend fun loadAndSave(userId: String?, mine: Int): DataResult<Unit> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.get().features }
            .flatMap { features ->
                dataResultOf({ DataError.Local.Write(it) }) {
                    lock.withLock {
                        if (mine == generation) {
                            save(features)
                            lastRefresh = FeatureRefresh(userId, clock.nowMillis())
                        }
                    }
                }
            }

    /** Every known flag is written (a missing key is off, an unknown one is ignored); unchanged ones are not rewritten. */
    private suspend fun save(features: Map<String, Boolean>) {
        val old = saved.observeAll().first()
        AppFeature.entries.forEach { feature ->
            val enabled = features[feature.key] == true
            if (old[feature.key] != enabled) saved.putBoolean(feature.key, enabled)
        }
    }

    override suspend fun getLastRefresh(): DataResult<FeatureRefresh?> =
        dataResultOf({ DataError.Local.Read(it) }) { lock.withLock { lastRefresh } }

    override suspend fun hasFinishedLoad(userId: String): DataResult<Boolean> =
        dataResultOf({ DataError.Local.Read(it) }) { lock.withLock { finishedUserId == userId } }

    override suspend fun disable(feature: AppFeature?): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                generation++
                inFlight = null
                if (feature != null) saved.putBoolean(feature.key, false)
            }
        }

    override fun observePausedNotice(): Flow<DataResult<Boolean>> =
        pausedNotice.asDataResult { DataError.Local.Read(it) }

    override suspend fun setPausedNotice(pending: Boolean): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) { pausedNotice.value = pending }

    internal companion object {
        /** The debug tool reads / writes these two stores by name (it may not depend on a feature). */
        const val STORE_NAME = "feature_flags"
        const val OVERRIDES_STORE_NAME = "feature_flag_overrides"
    }
}
