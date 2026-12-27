package com.khangtm.pokepoke.feature.pushnotification.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.CrmPushHistoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
internal class CrmPushHistoryRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
) : CrmPushHistoryRepository {

    private val store = storeFactory.create(STORE_NAME)
    private val lock = Mutex()

    override suspend fun markReceived(messageId: String): DataResult<Boolean> = add(KEY_RECEIVED, messageId)

    override suspend fun markOpened(messageId: String): DataResult<Boolean> = add(KEY_OPENED, messageId)

    private suspend fun add(key: String, messageId: String): DataResult<Boolean> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                val ids = store.observeString(key).first()?.split(SEPARATOR).orEmpty()
                if (messageId in ids) return@withLock false
                store.putString(key, (ids + messageId).takeLast(LIMIT).joinToString(SEPARATOR))
                true
            }
        }

    internal companion object {
        const val STORE_NAME = "crm_push"
        const val KEY_RECEIVED = "received"
        const val KEY_OPENED = "opened"
        const val LIMIT = 100
        private const val SEPARATOR = ","
    }
}
