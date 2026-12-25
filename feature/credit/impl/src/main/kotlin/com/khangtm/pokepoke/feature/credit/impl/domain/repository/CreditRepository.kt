package com.khangtm.pokepoke.feature.credit.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import com.khangtm.pokepoke.feature.credit.impl.domain.userId
import kotlinx.coroutines.flow.Flow

/** Owns `v1/me/credit*` and the balance saved on this device. */
internal interface CreditRepository {
    /** The balance saved for [userId]; `null` when there is none or it belongs to someone else. */
    fun observeBalance(userId: String): Flow<DataResult<CreditBalance?>>

    /**
     * Loads and saves the balance of [currentUserId] (null: signed out, nothing happens). The answer is dropped when a
     * newer write, or [clear], happened after the request started.
     */
    suspend fun refreshBalance(currentUserId: suspend () -> String?): DataResult<Unit>

    /** Saves [balance] for [currentUserId] (null: nothing happens) and drops the loads that are running. */
    suspend fun updateBalance(balance: Int, currentUserId: suspend () -> String?): DataResult<Unit>

    /** One page of the history, newest first. [cursor] is `null` for the first page, then [CreditPage.nextCursor]. */
    suspend fun getEntries(cursor: String?): DataResult<CreditPage>

    /** Removes the saved balance and drops the loads that are running. */
    suspend fun clear(): DataResult<Unit>
}
