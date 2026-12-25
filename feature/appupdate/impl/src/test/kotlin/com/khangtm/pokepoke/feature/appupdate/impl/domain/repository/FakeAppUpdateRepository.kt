package com.khangtm.pokepoke.feature.appupdate.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.AppConfig
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeAppUpdateRepository : AppUpdateRepository {
    val config = MutableStateFlow<AppConfig?>(null)
    val rejection = MutableStateFlow<UpdateRejection?>(null)
    val dismissed = MutableStateFlow<DataResult<String?>>(DataResult.Success(null))
    var refreshResult: DataResult<Unit> = DataResult.Success(Unit)

    override suspend fun refreshConfig() = refreshResult
    override fun observeConfig(): Flow<DataResult<AppConfig?>> = config.map { DataResult.Success(it) }
    override fun observeRejection(): Flow<DataResult<UpdateRejection?>> = rejection.map { DataResult.Success(it) }
    override fun observeDismissedVersion(): Flow<DataResult<String?>> = dismissed

    override suspend fun dismissVersion(version: String): DataResult<Unit> {
        dismissed.value = DataResult.Success(version)
        return DataResult.Success(Unit)
    }

    fun failDismissedRead() {
        dismissed.value = DataResult.Failure(DataError.Local.Read(RuntimeException("disk")))
    }
}
