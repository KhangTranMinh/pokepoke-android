package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.impl.domain.model.FeatureRefresh
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import com.khangtm.pokepoke.feature.featureflag.impl.domain.userId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update


internal fun loggedIn(userId: String = "u1"): AuthState = AuthState.LoggedIn(Session(userId, "ash@example.com", "Ash", 1L))

/** In-memory [FeatureFlagRepository]: set [saved] / [forced]; [onRefresh] decides what a load does. */
internal class FakeFeatureFlagRepository : FeatureFlagRepository {
    val saved = MutableStateFlow<Map<AppFeature, Boolean>>(emptyMap())
    val forced = MutableStateFlow<Map<AppFeature, Boolean>>(emptyMap())
    val refreshedFor = mutableListOf<String?>()
    var lastRefresh: FeatureRefresh? = null
    var finishedUserId: String? = null
    var onRefresh: suspend (String?) -> DataResult<Unit> = { DataResult.Success(Unit) }
    var readError: DataResult.Failure? = null
    val disabled = mutableListOf<AppFeature?>()
    val notice = MutableStateFlow(false)

    override fun observeSaved(feature: AppFeature): Flow<DataResult<Boolean?>> =
        saved.map { readError ?: DataResult.Success(it[feature]) }

    override fun observeOverride(feature: AppFeature): Flow<DataResult<Boolean?>> =
        forced.map { readError ?: DataResult.Success(it[feature]) }

    override suspend fun refresh(userId: String?): DataResult<Unit> {
        refreshedFor += userId
        return onRefresh(userId).also { finishedUserId = userId }
    }

    override suspend fun getLastRefresh(): DataResult<FeatureRefresh?> = DataResult.Success(lastRefresh)

    override suspend fun hasFinishedLoad(userId: String): DataResult<Boolean> = DataResult.Success(finishedUserId == userId)

    override suspend fun disable(feature: AppFeature?): DataResult<Unit> {
        disabled += feature
        if (feature != null) saved.update { it + (feature to false) }
        return DataResult.Success(Unit)
    }

    override fun observePausedNotice(): Flow<DataResult<Boolean>> = notice.map { DataResult.Success(it) }

    override suspend fun setPausedNotice(pending: Boolean): DataResult<Unit> {
        notice.value = pending
        return DataResult.Success(Unit)
    }

    /** A load that stays open until [CompletableDeferred.complete] is called. */
    fun holdRefresh(): CompletableDeferred<DataResult<Unit>> {
        val answer = CompletableDeferred<DataResult<Unit>>()
        onRefresh = { answer.await() }
        return answer
    }
}
