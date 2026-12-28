package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

internal sealed interface CreditUiAction {
    data object Back : CreditUiAction
    data object OpenHistory : CreditUiAction
}
