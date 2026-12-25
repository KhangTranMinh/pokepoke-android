package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageRecorder
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageSession
import com.khangtm.pokepoke.feature.analytics.impl.domain.model.QueuedEvent
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.EventRepository
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.SharingRepository
import com.khangtm.pokepoke.feature.analytics.impl.domain.userId
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureStateUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeEventRepository : EventRepository {
    val queue = mutableListOf<QueuedEvent>()

    /** Every request: its events and whether it carried the Bearer. */
    val sends = mutableListOf<Pair<List<QueuedEvent>, Boolean>>()

    /** Failure of the next sends, null = `200`. */
    var sendError: DataError? = null

    /** While set, a send waits for it (a slow request). */
    var gate: CompletableDeferred<Unit>? = null

    var deleteError: DataError? = null

    override suspend fun add(event: QueuedEvent, capacity: Int): DataResult<Int> {
        queue += event
        while (queue.size > capacity) queue.removeAt(0)
        return DataResult.Success(queue.size)
    }

    override suspend fun pending(): DataResult<List<QueuedEvent>> = DataResult.Success(queue.toList())

    override suspend fun delete(ids: List<String>): DataResult<Unit> {
        deleteError?.let { return DataResult.Failure(it) }
        queue.removeAll { it.id in ids }
        return DataResult.Success(Unit)
    }

    override suspend fun clear(): DataResult<Unit> {
        queue.clear()
        return DataResult.Success(Unit)
    }

    override suspend fun firstBatch(events: List<QueuedEvent>): DataResult<List<QueuedEvent>> =
        DataResult.Success(events.take(30))

    override suspend fun send(events: List<QueuedEvent>, authorized: Boolean): DataResult<Unit> {
        sends += events to authorized
        gate?.await()
        return sendError?.let { DataResult.Failure(it) } ?: DataResult.Success(Unit)
    }
}

internal class FakeSharingRepository : SharingRepository {
    val enabled = MutableStateFlow(true)

    override fun observeEnabled(): Flow<DataResult<Boolean>> = enabled.map { DataResult.Success(it) }

    override suspend fun isEnabled(): DataResult<Boolean> = DataResult.Success(enabled.value)

    override suspend fun setEnabled(enabled: Boolean): DataResult<Unit> {
        this.enabled.value = enabled
        return DataResult.Success(Unit)
    }
}

/** The recorder with fakes around it; the flag is on and nobody is signed in unless a test says otherwise. */
internal class AnalyticsFixture {
    val events = FakeEventRepository()
    val sharing = FakeSharingRepository()
    val session = UsageSession()
    val auth = FakeAuthSession()
    val flag = MutableStateFlow<AppResult<Boolean?>>(AppResult.Success(true))
    val observeFlag = ObserveFeatureStateUseCase { flag }
    var now = 1_000_000L
    val clock = Clock { now }
    val recorder = UsageRecorder(events, sharing, session, auth.observeAuthState, observeFlag, clock)

    fun signIn(userId: String) {
        auth.state.value = AppResult.Success(AuthState.LoggedIn(Session(userId, "$userId@example.com", userId, 0)))
    }

    fun signOut() {
        auth.state.value = AppResult.Success(AuthState.LoggedOut)
    }

    fun sendUseCase() = SendEventsUseCaseImpl(events, sharing, recorder, session, auth.observeAuthState, observeFlag)

    val names: List<String> get() = events.queue.map { it.name }
}
