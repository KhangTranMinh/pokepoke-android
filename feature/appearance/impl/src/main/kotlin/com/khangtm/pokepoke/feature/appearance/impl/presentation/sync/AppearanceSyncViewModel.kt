package com.khangtm.pokepoke.feature.appearance.impl.presentation.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.payment.api.ObservePlanChangesUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ReloadAppearanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Keeps the appearance of the whole app up to date, whatever screen is shown: asked when the app comes to the front,
 * after a sign-in, when the flag turns on and after the plan changed.
 */
@HiltViewModel
internal class AppearanceSyncViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observePlanChanges: ObservePlanChangesUseCase,
    private val refreshAppearance: RefreshAppearanceUseCase,
    private val reloadAppearance: ReloadAppearanceUseCase,
) : ViewModel() {

    private val foregrounds = MutableStateFlow(0)

    /** The user whose appearance is wanted: signed in and the flag on. */
    private val user = combine(
        observeAuthState().map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId },
        observeFeatureEnabled(AppFeature.APPEARANCE).map { (it as? AppResult.Success)?.value == true },
    ) { userId, enabled -> userId.takeIf { enabled } }.distinctUntilChanged()

    init {
        viewModelScope.launch {
            combine(user, foregrounds) { userId, times -> userId?.takeIf { times > 0 }?.let { it to times } }
                .distinctUntilChanged()
                .filterNotNull()
                // A failure keeps the saved copy; the next time the app comes to the front asks again.
                .collect { launch { refreshAppearance() } }
        }
        viewModelScope.launch {
            observePlanChanges()
                .mapNotNull { (it as? AppResult.Success)?.value }
                .distinctUntilChanged()
                .drop(1)
                .collect { if (user.first() != null) reloadAppearance() }
        }
    }

    fun onForeground() = foregrounds.update { it + 1 }
}
