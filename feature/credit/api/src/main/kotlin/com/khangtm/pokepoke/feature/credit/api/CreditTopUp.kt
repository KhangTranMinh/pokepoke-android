package com.khangtm.pokepoke.feature.credit.api

import androidx.compose.runtime.Composable

/** The top-up part of the Credit page, contributed by the feature that takes the money. Bound exactly once. */
interface CreditTopUp {
    /**
     * Called by the page for as long as it is composed, so the part keeps its own state and effects. Returns what to
     * draw between the balance and the history, or null while there is nothing to show.
     */
    @Composable
    fun content(): (@Composable () -> Unit)?
}
