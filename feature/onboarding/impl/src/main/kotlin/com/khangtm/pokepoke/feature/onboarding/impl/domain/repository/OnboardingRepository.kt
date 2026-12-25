package com.khangtm.pokepoke.feature.onboarding.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.Flow

/** Owns the "onboarding completed" flag (docs/design/contracts.md §9). */
internal interface OnboardingRepository {
    /** Emits `false` while the flag was never written. */
    fun observeCompleted(): Flow<DataResult<Boolean>>

    suspend fun markCompleted(): DataResult<Unit>
}
