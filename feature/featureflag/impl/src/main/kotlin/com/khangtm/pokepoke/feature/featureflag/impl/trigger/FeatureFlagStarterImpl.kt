package com.khangtm.pokepoke.feature.featureflag.impl.trigger

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.FeatureFlagStarter
import com.khangtm.pokepoke.feature.featureflag.api.RefreshFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.RefreshStaleFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.userId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Triggers of backend `docs/api.md` §13.3. The first auth state is the app start; each change of user loads again at
 * once; `ON_START` only loads a copy that is old. Loads run on [scope], nothing waits for them.
 */
internal class FeatureFlagStarterImpl(
    private val lifecycle: Lifecycle,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val refreshFeatures: RefreshFeaturesUseCase,
    private val refreshStaleFeatures: RefreshStaleFeaturesUseCase,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
) : FeatureFlagStarter {

    override fun start() {
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_START) scope.launch(ioDispatcher) { refreshStaleFeatures() }
            },
        )
        scope.launch(ioDispatcher) {
            observeAuthState()
                .map { it.userId() }
                .distinctUntilChanged()
                // A new user does not wait for the load of the previous one.
                .collect { launch { refreshFeatures() } }
        }
    }
}
