package com.khangtm.pokepoke.feature.credit.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.impl.data.remote.CreditApi
import com.khangtm.pokepoke.feature.credit.impl.data.remote.CreditEntryDto
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditReason
import com.khangtm.pokepoke.feature.credit.impl.domain.repository.CreditRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Must be a singleton: the stale mark and the order of the writes live in memory. */
internal class CreditRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: CreditApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : CreditRepository {

    private val store = storeFactory.create(STORE_NAME)
    private val stale = MutableStateFlow(false)

    /**
     * Guards [revision] and the writes to [store]. The user is read while holding it, after the session cleaners can no
     * longer run in between: a logout either is seen (no user) or clears after the write.
     */
    private val lock = Mutex()

    /** Raised by every newer intent to write: a request only saves its answer if nothing came after it. */
    private var revision = 0

    /** One value for both the owner and the number, so another user can never read a half written pair. */
    override fun observeBalance(userId: String): Flow<DataResult<CreditBalance?>> =
        combine(store.observeString(KEY), stale) { saved, isStale ->
            saved?.takeIf { it.substringAfter(SEPARATOR) == userId }
                ?.substringBefore(SEPARATOR)?.toIntOrNull()
                ?.let { CreditBalance(it, isStale) }
        }.asDataResult { DataError.Local.Read(it) }

    override suspend fun refreshBalance(currentUserId: suspend () -> String?): DataResult<Unit> {
        var mine = 0
        val userId = lock.withLock { currentUserId()?.also { mine = ++revision } } ?: return DataResult.Success(Unit)
        val answer = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.balance().balance }
        return when (answer) {
            is DataResult.Success -> dataResultOf({ DataError.Local.Write(it) }) {
                lock.withLock { if (mine == revision) write(userId, answer.value) }
            }
            is DataResult.Failure -> {
                lock.withLock { if (mine == revision) stale.value = true }
                answer
            }
        }
    }

    override suspend fun updateBalance(balance: Int, currentUserId: suspend () -> String?): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                val userId = currentUserId() ?: return@withLock
                revision++
                write(userId, balance)
            }
        }

    private suspend fun write(userId: String, balance: Int) {
        store.putString(KEY, "$balance$SEPARATOR$userId")
        stale.value = false
    }

    override suspend fun getEntries(cursor: String?): DataResult<CreditPage> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val page = api.entries(cursor, PAGE_SIZE)
            CreditPage(page.items.map { it.toEntry() }, page.nextCursor)
        }

    override suspend fun clear(): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                revision++
                stale.value = false
                store.clear()
            }
        }

    private fun CreditEntryDto.toEntry() = CreditEntry(
        id = id,
        amount = amount,
        balanceAfter = balanceAfter,
        reason = CreditReason.entries.firstOrNull { it != CreditReason.OTHER && it.name.lowercase() == reason }
            ?: CreditReason.OTHER,
        createdAtEpochMillis = Instant.parse(createdAt).toEpochMilli(),
    )

    internal companion object {
        const val STORE_NAME = "credit"
        const val KEY = "balance"
        const val PAGE_SIZE = 20
        private const val SEPARATOR = '|'
    }
}
