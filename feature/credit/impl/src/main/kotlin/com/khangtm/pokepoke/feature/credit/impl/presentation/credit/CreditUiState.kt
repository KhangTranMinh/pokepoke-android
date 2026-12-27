package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

import com.khangtm.pokepoke.feature.credit.api.CreditBalance

internal data class CreditUiState(
    /** `null` until a balance of this user is saved, and while the `credit_balance` flag is off. */
    val balance: CreditBalance? = null,
    /** The row that opens the history: the `credit_balance` flag is on. */
    val showsHistory: Boolean = false,
)
