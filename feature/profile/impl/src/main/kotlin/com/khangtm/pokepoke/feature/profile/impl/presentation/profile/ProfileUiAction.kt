package com.khangtm.pokepoke.feature.profile.impl.presentation.profile

import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage

internal sealed interface ProfileUiAction {
    data object Login : ProfileUiAction
    data object OpenSessions : ProfileUiAction
    data object OpenSubscription : ProfileUiAction
    data object OpenPaymentHistory : ProfileUiAction
    data object OpenAppearance : ProfileUiAction

    /** The tab came to the front: the balance is loaded again. */
    data object Shown : ProfileUiAction
    data object OpenCredit : ProfileUiAction
    data class SetShareUsage(val enabled: Boolean) : ProfileUiAction
    data class SetPromotions(val enabled: Boolean) : ProfileUiAction
    data object OpenLanguagePicker : ProfileUiAction
    data class SelectLanguage(val language: AppLanguage) : ProfileUiAction
    data object DismissLanguagePicker : ProfileUiAction
    data object Logout : ProfileUiAction
    data object ConfirmLogout : ProfileUiAction
    data object DismissLogout : ProfileUiAction
    data object MessageShown : ProfileUiAction
}
