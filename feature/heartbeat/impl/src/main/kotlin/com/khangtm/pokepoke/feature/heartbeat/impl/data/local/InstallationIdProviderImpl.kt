package com.khangtm.pokepoke.feature.heartbeat.impl.data.local

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import com.khangtm.pokepoke.feature.heartbeat.impl.data.repository.HeartbeatRepositoryImpl
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps the store and key the heartbeat has used since T29, so existing installs keep their id. Must be a singleton:
 * the lock is what makes one id for two first callers.
 */
internal class InstallationIdProviderImpl @Inject constructor(storeFactory: KeyValueStoreFactory) : InstallationIdProvider {

    private val store = storeFactory.create(HeartbeatRepositoryImpl.STORE_NAME)
    private val lock = Mutex()

    @Volatile
    private var cached: String? = null

    override suspend fun get(): DataResult<String> {
        cached?.let { return DataResult.Success(it) }
        return dataResultOf({ DataError.Local.Read(it) }) {
            lock.withLock {
                cached ?: (
                    store.observeString(KEY_INSTALLATION_ID).first()
                        ?: UUID.randomUUID().toString().also { store.putString(KEY_INSTALLATION_ID, it) }
                    ).also { cached = it }
            }
        }
    }

    internal companion object {
        const val KEY_INSTALLATION_ID = "installation_id"
    }
}
