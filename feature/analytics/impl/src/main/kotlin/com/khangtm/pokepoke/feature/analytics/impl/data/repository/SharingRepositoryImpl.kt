package com.khangtm.pokepoke.feature.analytics.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.SharingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Stores the opt-out, so a new install shares until the user says otherwise. Logout does not change it. */
internal class SharingRepositoryImpl @Inject constructor(storeFactory: KeyValueStoreFactory) : SharingRepository {

    private val store = storeFactory.create(STORE_NAME)

    override fun observeEnabled(): Flow<DataResult<Boolean>> =
        store.observeBoolean(KEY_DISABLED).map { it != true }.asDataResult { DataError.Local.Read(it) }

    override suspend fun isEnabled(): DataResult<Boolean> =
        dataResultOf({ DataError.Local.Read(it) }) { store.observeBoolean(KEY_DISABLED).first() != true }

    override suspend fun setEnabled(enabled: Boolean): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) { store.putBoolean(KEY_DISABLED, !enabled) }

    internal companion object {
        const val STORE_NAME = "analytics"
        const val KEY_DISABLED = "sharing_disabled"
    }
}
