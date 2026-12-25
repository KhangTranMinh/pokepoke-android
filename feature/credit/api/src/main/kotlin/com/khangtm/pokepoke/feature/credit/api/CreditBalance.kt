package com.khangtm.pokepoke.feature.credit.api

/**
 * The balance as the server last gave it; the app never adds or subtracts. [isStale]: the last load failed, so this is
 * the saved number and may be out of date.
 */
data class CreditBalance(val balance: Int, val isStale: Boolean)
