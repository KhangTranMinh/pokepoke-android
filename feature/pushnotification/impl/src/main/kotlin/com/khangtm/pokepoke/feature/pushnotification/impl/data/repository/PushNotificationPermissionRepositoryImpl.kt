package com.khangtm.pokepoke.feature.pushnotification.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushNotificationPermissionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class PushNotificationPermissionRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
) : PushNotificationPermissionRepository {

    private val store = storeFactory.create(STORE_NAME)

    override fun observeAsked(): Flow<DataResult<Boolean>> =
        store.observeBoolean(KEY_ASKED)
            .map { it ?: false }
            .asDataResult { DataError.Local.Read(it) }

    override suspend fun markAsked(): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) { store.putBoolean(KEY_ASKED, true) }

    internal companion object {
        const val STORE_NAME = "pushnotification"
        const val KEY_ASKED = "permission_asked"
    }
}
