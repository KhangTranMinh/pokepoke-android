package com.khangtm.pokepoke.feature.inappmessage.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.inappmessage.impl.data.local.InAppMessageHistory
import com.khangtm.pokepoke.feature.inappmessage.impl.data.local.PendingInAppMessageAction
import com.khangtm.pokepoke.feature.inappmessage.impl.data.remote.InAppMessageActionDto
import com.khangtm.pokepoke.feature.inappmessage.impl.data.remote.InAppMessageApi
import com.khangtm.pokepoke.feature.inappmessage.impl.data.remote.InAppMessageDto
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageAction
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageRepository
import java.time.Instant
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Must be a singleton: the two locks keep the queue of a user in order. */
@Singleton
internal class InAppMessageRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: InAppMessageApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : InAppMessageRepository {

    private val store = storeFactory.create(STORE_NAME)
    private val json = Json { ignoreUnknownKeys = true }

    /** One read-and-write of a history at a time. */
    private val historyLock = Mutex()

    /** One sender at a time, so nothing is sent twice or out of order. */
    private val flushLock = Mutex()

    override suspend fun getMessages(): DataResult<List<InAppMessage>> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.messages().items.mapNotNull { it.toModel() } }

    override suspend fun getShownIds(userId: String): DataResult<Set<String>> =
        dataResultOf({ DataError.Local.Read(it) }) { history(userId).shownIds.toSet() }

    override suspend fun record(userId: String, messageId: String, action: InAppMessageAction): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            val pending = PendingInAppMessageAction(messageId, action.value)
            update(userId) { history ->
                val shown = history.shownIds
                InAppMessageHistory(
                    shownIds = if (action == InAppMessageAction.SHOWN && messageId !in shown) {
                        (shown + messageId).takeLast(LIMIT)
                    } else {
                        shown
                    },
                    outbox = if (pending in history.outbox) history.outbox else (history.outbox + pending).takeLast(LIMIT),
                )
            }
        }

    override suspend fun flush(userId: String, currentUserId: suspend () -> String?): DataResult<Unit> =
        flushLock.withLock {
            var failure: DataResult.Failure? = null
            while (failure == null) {
                val next = dataResultOf({ DataError.Local.Read(it) }) { history(userId).outbox.firstOrNull() }
                if (next is DataResult.Failure) return@withLock next
                val pending = (next as DataResult.Success).value ?: break
                // The request is signed as whoever is signed in now.
                if (currentUserId() != userId) break
                failure = send(pending)?.takeUnless { it.isFinal() }?.let { DataResult.Failure(it) }
                if (failure == null) {
                    // A refusal that came for another user says nothing about this entry.
                    if (currentUserId() != userId) break
                    val removed = dataResultOf({ DataError.Local.Write(it) }) {
                        update(userId) { it.copy(outbox = it.outbox - pending) }
                    }
                    if (removed is DataResult.Failure) failure = removed
                }
            }
            failure ?: DataResult.Success(Unit)
        }

    private suspend fun send(pending: PendingInAppMessageAction): DataError? {
        val sent = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            api.send(pending.messageId, InAppMessageActionDto(pending.action))
        }
        return (sent as? DataResult.Failure)?.error
    }

    /** The server answers the same every time. */
    private fun DataError.isFinal() =
        this == DataError.NotFound || (this as? DataError.Network.Http)?.code == BAD_REQUEST

    private suspend fun history(userId: String): InAppMessageHistory {
        val saved = store.observeString(key(userId)).first() ?: return InAppMessageHistory()
        return try {
            json.decodeFromString<InAppMessageHistory>(saved)
        } catch (_: SerializationException) {
            InAppMessageHistory()
        }
    }

    private suspend fun update(userId: String, change: (InAppMessageHistory) -> InAppMessageHistory) = historyLock.withLock {
        store.putString(key(userId), json.encodeToString(change(history(userId))))
    }

    private fun InAppMessageDto.toModel(): InAppMessage? {
        val expires = try {
            expiresAt?.let(Instant::parse)
        } catch (_: DateTimeParseException) {
            null
        }
        return InAppMessage(
            id = id?.takeIf { it.isNotBlank() } ?: return null,
            template = InAppMessageTemplate.entries.firstOrNull { it.value == template } ?: return null,
            title = title ?: return null,
            body = body.orEmpty(),
            imageUrl = imageUrl?.takeIf { it.isNotBlank() },
            buttonText = buttonText?.takeIf { it.isNotBlank() } ?: return null,
            link = link?.takeIf { it.isNotBlank() },
            expiresAt = expires ?: return null,
        )
    }

    private fun key(userId: String) = "history.$userId"

    internal companion object {
        const val STORE_NAME = "inappmessage"
        /** The server only keeps messages that have not expired; this many is enough. */
        private const val LIMIT = 100
        private const val BAD_REQUEST = 400
    }
}
