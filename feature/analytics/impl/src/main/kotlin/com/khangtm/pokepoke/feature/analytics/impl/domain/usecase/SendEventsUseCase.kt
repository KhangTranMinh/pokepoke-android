package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppError
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageRecorder
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageSession
import com.khangtm.pokepoke.feature.analytics.impl.domain.model.QueuedEvent
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.EventRepository
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.SharingRepository
import com.khangtm.pokepoke.feature.analytics.impl.domain.userId
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureStateUseCase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex

internal const val SEND_THRESHOLD = 20

internal enum class SendTrigger {
    /** [SEND_THRESHOLD] events are queued: skipped while a send runs, and after a failed one until another trigger. */
    QUEUE_FULL,

    /** The 30 second timer, or the app going to the background. */
    SCHEDULED,
}

/** Sends the whole queue, one request at a time (backend `docs/api.md` §15.5). Must be a singleton. */
internal fun interface SendEventsUseCase {
    suspend operator fun invoke(trigger: SendTrigger): AppResult<Unit>
}

@Singleton
internal class SendEventsUseCaseImpl @Inject constructor(
    private val events: EventRepository,
    private val sharing: SharingRepository,
    private val recorder: UsageRecorder,
    private val session: UsageSession,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val observeFeatureState: ObserveFeatureStateUseCase,
) : SendEventsUseCase {

    private val mutex = Mutex()

    @Volatile
    private var lastSendFailed = false

    override suspend fun invoke(trigger: SendTrigger): AppResult<Unit> {
        if (trigger == SendTrigger.QUEUE_FULL) {
            if (lastSendFailed || !mutex.tryLock()) return AppResult.Success(Unit)
        } else {
            mutex.lock()
        }
        return try {
            sendAll()
        } finally {
            mutex.unlock()
        }
    }

    private suspend fun sendAll(): AppResult<Unit> {
        while (true) {
            if ((sharing.isEnabled() as? DataResult.Success)?.value != true) return AppResult.Success(Unit)
            when ((observeFeatureState(AppFeature.EVENT_TRACKING).first() as? AppResult.Success)?.value) {
                true -> Unit
                false -> return recorder.clearQueue()
                null -> return AppResult.Success(Unit)
            }
            val pending = when (val result = events.pending()) {
                is DataResult.Success -> result.value
                is DataResult.Failure -> return failed(result.error)
            }
            val oldest = pending.firstOrNull() ?: return AppResult.Success(Unit)
            val userId = observeAuthState().first().userId()
            val sessionId = session.id()
            // Bearer only for the events of who is signed in, and unowned ones of this session: the server gives
            // whatever comes with a Bearer to that user.
            fun withBearer(event: QueuedEvent) = userId != null &&
                (event.userId == userId || (event.userId == null && event.sessionId == sessionId))

            val authorized = withBearer(oldest)
            val batch = when (val result = events.firstBatch(pending.filter { withBearer(it) == authorized })) {
                is DataResult.Success -> result.value
                is DataResult.Failure -> return failed(result.error)
            }
            val sent = events.send(batch, authorized)
            if (sent is DataResult.Failure) {
                val error = sent.error as? DataError.Network.Http
                when {
                    error?.code == FORBIDDEN && error.errorCode == FEATURE_DISABLED -> return recorder.clearQueue()
                    // Wrong as it is: sending it again cannot help.
                    error?.code == BAD_REQUEST || error?.code == PAYLOAD_TOO_LARGE -> Unit
                    else -> return failed(sent.error)
                }
            }
            val deleted = events.delete(batch.map { it.id })
            if (deleted is DataResult.Failure) return failed(deleted.error)
            lastSendFailed = false
        }
    }

    private fun failed(error: DataError): AppResult<Unit> {
        lastSendFailed = true
        return AppResult.Failure(error.toAppError())
    }

    private companion object {
        const val BAD_REQUEST = 400
        const val FORBIDDEN = 403
        const val PAYLOAD_TOO_LARGE = 413
        const val FEATURE_DISABLED = "feature_disabled"
    }
}
