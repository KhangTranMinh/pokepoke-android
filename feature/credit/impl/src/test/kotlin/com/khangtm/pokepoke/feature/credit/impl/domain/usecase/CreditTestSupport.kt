package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import com.khangtm.pokepoke.feature.credit.impl.domain.repository.CreditRepository
import com.khangtm.pokepoke.feature.credit.impl.domain.userId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal fun loggedIn(userId: String): AppResult<AuthState> =
    AppResult.Success(AuthState.LoggedIn(Session(userId, "ash@example.com", "Ash", 0L)))

internal class FakeCreditRepository : CreditRepository {
    /** Saved balance per user. */
    val balances = MutableStateFlow<Map<String, CreditBalance>>(emptyMap())
    var result: DataResult<Unit> = DataResult.Success(Unit)
    var page: DataResult<CreditPage> = DataResult.Success(CreditPage(emptyList(), null))
    val refreshedFor = mutableListOf<String?>()
    val updates = mutableListOf<Pair<String?, Int>>()
    val cursors = mutableListOf<String?>()
    var clearCount = 0

    override fun observeBalance(userId: String): Flow<DataResult<CreditBalance?>> =
        balances.map { DataResult.Success(it[userId]) }

    override suspend fun refreshBalance(currentUserId: suspend () -> String?): DataResult<Unit> {
        refreshedFor += currentUserId()
        return result
    }

    override suspend fun updateBalance(balance: Int, currentUserId: suspend () -> String?): DataResult<Unit> {
        updates += currentUserId() to balance
        return result
    }

    override suspend fun getEntries(cursor: String?): DataResult<CreditPage> {
        cursors += cursor
        return page
    }

    override suspend fun clear(): DataResult<Unit> {
        clearCount++
        return result
    }
}
