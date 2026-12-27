package com.khangtm.pokepoke.feature.inapp.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.feature.inapp.api.InAppPendingSignal
import com.khangtm.pokepoke.feature.inapp.impl.domain.repository.InAppPendingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@Singleton
internal class InAppPendingRepositoryImpl @Inject constructor() : InAppPendingRepository, InAppPendingSignal {

    private val count = MutableStateFlow(0L)

    override fun onPending() = count.update { it + 1 }

    override fun observe(): Flow<DataResult<Long>> = count.asDataResult { DataError.Unexpected(it) }
}
