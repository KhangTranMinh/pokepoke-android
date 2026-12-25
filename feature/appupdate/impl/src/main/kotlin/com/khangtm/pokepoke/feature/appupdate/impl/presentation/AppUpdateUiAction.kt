package com.khangtm.pokepoke.feature.appupdate.impl.presentation

internal sealed interface AppUpdateUiAction {
    data object DismissBanner : AppUpdateUiAction
}
