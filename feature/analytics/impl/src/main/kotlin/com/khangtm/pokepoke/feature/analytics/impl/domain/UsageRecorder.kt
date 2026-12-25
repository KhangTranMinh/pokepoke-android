package com.khangtm.pokepoke.feature.analytics.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.analytics.impl.domain.model.QueuedEvent
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.EventRepository
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.SharingRepository
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureStateUseCase
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal const val QUEUE_CAPACITY = 500
internal const val NEW_SESSION_AFTER_MILLIS = 30 * 60 * 1000L
internal const val EVENT_APP_OPENED = "app_opened"

/**
 * Usage sessions and `seq` (backend `docs/api.md` §15.2): everything that writes to the queue goes through one
 * [Mutex], in the order of the calls. A session opens with `app_opened`, at the latest just before its first event.
 */
@Singleton
internal class UsageRecorder @Inject constructor(
    private val events: EventRepository,
    private val sharing: SharingRepository,
    private val session: UsageSession,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val observeFeatureState: ObserveFeatureStateUseCase,
    private val clock: Clock,
) {
    private val mutex = Mutex()
    private var seq = 0
    private var opened = false

    @Volatile
    private var backgroundedAt: Long? = null

    /** App start. */
    suspend fun start(): AppResult<Unit> = mutex.withLock {
        renewIfExpired()
        open()
    }

    /** Returns how many events are queued, 0 when this one was not stored. */
    suspend fun record(name: String, properties: Map<String, String>): AppResult<Int> = mutex.withLock {
        // A tap on a notification can arrive before the app is told it is in the foreground again.
        renewIfExpired()
        open()
        append(name, properties)
    }

    /** After logout. */
    suspend fun startNewSession(): AppResult<Unit> = mutex.withLock { renew() }

    fun enterBackground() {
        backgroundedAt = clock.nowMillis()
    }

    suspend fun enterForeground(): AppResult<Unit> = mutex.withLock {
        val result = renewIfExpired()
        backgroundedAt = null
        result
    }

    suspend fun setSharing(enabled: Boolean): AppResult<Unit> = mutex.withLock {
        val wasEnabled = sharingEnabled()
        when (val saved = sharing.setEnabled(enabled)) {
            is DataResult.Failure -> saved.toAppResult()
            is DataResult.Success -> when {
                !enabled -> events.clear().toAppResult()
                !wasEnabled -> renew()
                else -> AppResult.Success(Unit)
            }
        }
    }

    suspend fun clearQueue(): AppResult<Unit> = mutex.withLock { events.clear().toAppResult() }

    private suspend fun renewIfExpired(): AppResult<Unit> {
        val since = backgroundedAt ?: return AppResult.Success(Unit)
        return if (clock.nowMillis() - since >= NEW_SESSION_AFTER_MILLIS) renew() else AppResult.Success(Unit)
    }

    private suspend fun renew(): AppResult<Unit> {
        backgroundedAt = null
        session.renew()
        seq = 0
        opened = false
        return open()
    }

    private suspend fun open(): AppResult<Unit> {
        if (opened) return AppResult.Success(Unit)
        opened = true
        return when (val result = append(EVENT_APP_OPENED, emptyMap())) {
            is AppResult.Success -> AppResult.Success(Unit)
            is AppResult.Failure -> result
        }
    }

    /** A flag never loaded (first start) or unreadable still queues: nothing leaves the device before it is known. */
    private suspend fun append(name: String, properties: Map<String, String>): AppResult<Int> {
        val flag = observeFeatureState(AppFeature.EVENT_TRACKING).first()
        if (!sharingEnabled() || (flag as? AppResult.Success)?.value == false) return AppResult.Success(0)
        val auth = observeAuthState().first()
        val event = QueuedEvent(
            id = UUID.randomUUID().toString(),
            name = name,
            sessionId = session.id(),
            seq = ++seq,
            occurredAtMillis = clock.nowMillis(),
            properties = properties,
            userId = auth.userId(),
        )
        return events.add(event, QUEUE_CAPACITY).toAppResult()
    }

    /** Unreadable = off. */
    private suspend fun sharingEnabled(): Boolean = (sharing.isEnabled() as? DataResult.Success)?.value == true
}
