package com.khangtm.pokepoke.feature.pushnotification.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.SyncPushTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
internal class PushTokenViewModel @Inject constructor(
    private val syncToken: SyncPushTokenUseCase,
) : ViewModel() {
    /** The app came to the front: registers when the user or the token is not the one registered last. */
    fun onForeground() {
        viewModelScope.launch { syncToken(newToken = null, afterSignIn = false) }
    }
}
