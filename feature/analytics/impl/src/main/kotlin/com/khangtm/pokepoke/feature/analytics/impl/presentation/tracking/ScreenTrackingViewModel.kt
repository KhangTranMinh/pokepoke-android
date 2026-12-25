package com.khangtm.pokepoke.feature.analytics.impl.presentation.tracking

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.TrackScreenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/**
 * The one place that records `screen_viewed`: the top of the back stack. It lives as long as the activity, so rotation,
 * recomposition and coming back from the background add nothing; going back to a screen does.
 */
@HiltViewModel
internal class ScreenTrackingViewModel @Inject constructor(
    private val trackScreen: TrackScreenUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    init {
        viewModelScope.launch {
            // Root and size too: two equal keys on top of each other (or in another tab) are two screens.
            snapshotFlow { Triple(navigator.backStack.firstOrNull(), navigator.backStack.size, navigator.backStack.lastOrNull()) }
                .collect { (_, _, top) -> if (top != null) trackScreen(top) }
        }
    }
}
