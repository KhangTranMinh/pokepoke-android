package com.khangtm.pokepoke.feature.pushnotification.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.pushnotification.impl.data.remote.PushTokenApi
import com.khangtm.pokepoke.feature.pushnotification.impl.data.remote.PushTokenDto
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.model.PushRegistration
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushTokenRepository
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** Must be a singleton: the order of a registration and a removal is kept in memory. */
@Singleton
internal class PushTokenRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: PushTokenApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : PushTokenRepository {

    private val store = storeFactory.create(STORE_NAME)

    /** One call to the server at a time. */
    private val lock = Mutex()

    @Volatile private var isSigningOut = false

    @Volatile private var registering: Job? = null

    override suspend fun register(
        registration: PushRegistration,
        afterSignIn: Boolean,
        currentUserId: suspend () -> String?,
    ): DataResult<Unit> {
        if (afterSignIn) isSigningOut = false
        return lock.withLock {
            val note = noteOf(registration)
            val before = dataResultOf({ DataError.Local.Write(it) }) {
                if (isSigningOut || currentUserId() != registration.userId) return@withLock DataResult.Success(Unit)
                if (!afterSignIn && store.observeString(KEY).first() == note) return@withLock DataResult.Success(Unit)
                // Until the server answers there is no registration to rely on: a failure is sent again next time.
                store.remove(KEY)
            }
            if (before is DataResult.Failure) return@withLock before
            val sent = send(registration) ?: return@withLock DataResult.Success(Unit)
            if (sent is DataResult.Failure) return@withLock sent
            dataResultOf({ DataError.Local.Write(it) }) {
                if (!isSigningOut && currentUserId() == registration.userId) store.putString(KEY, note)
            }
        }
    }

    /** As a job of its own, so a sign-out can stop it; null when it was stopped. */
    private suspend fun send(registration: PushRegistration): DataResult<Unit>? {
        var result: DataResult<Unit>? = null
        coroutineScope {
            val call = launch {
                result = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
                    api.register(registration.installationId, PushTokenDto(registration.token))
                }
            }
            registering = call
            if (isSigningOut) call.cancel()
        }
        registering = null
        return result
    }

    override suspend fun unregister(installationId: String): DataResult<Unit> {
        isSigningOut = true
        // Let a registration on its way finish first; one that hangs is given up.
        registering?.let { call -> if (withTimeoutOrNull(WAIT_MILLIS) { call.join() } == null) call.cancel() }
        return lock.withLock {
            dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
                store.remove(KEY)
                api.unregister(installationId)
            }
        }
    }

    override suspend fun forget(): DataResult<Unit> = dataResultOf({ DataError.Local.Write(it) }) {
        isSigningOut = false
        store.remove(KEY)
    }

    /** A hash, not the token: the storage can be browsed in the debug tool. */
    private fun noteOf(registration: PushRegistration): String {
        val hash = MessageDigest.getInstance("SHA-256").digest(registration.token.toByteArray())
        return registration.userId + ":" + hash.joinToString("") { "%02x".format(it) }
    }

    internal companion object {
        const val STORE_NAME = "push_token"
        const val KEY = "registered_token"
        private const val WAIT_MILLIS = 1_000L
    }
}
