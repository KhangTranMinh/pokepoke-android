package com.khangtm.pokepoke.debugtool.featureflag

import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** [server] = the value the app saved from `v1/features`; [forced] = the value forced on this device, null = not forced. */
internal data class FlagState(val name: String, val server: Boolean?, val forced: Boolean?)

/**
 * The two stores of `:feature:featureflag` (docs/design/phase3.md §3). The debug tool may not depend on a feature, so
 * it shares only their names: the app lists what it saved in `feature_flags` and reads `feature_flag_overrides` over it.
 */
internal class FeatureFlagSettings @Inject constructor(factory: KeyValueStoreFactory) {

    private val saved = factory.create(SAVED_STORE)
    private val overrides = factory.create(OVERRIDES_STORE)

    val flags: Flow<List<FlagState>> = combine(saved.observeAll(), overrides.observeAll()) { server, forced ->
        (server.keys + forced.keys).sorted().map { FlagState(it, server[it] as? Boolean, forced[it] as? Boolean) }
    }

    /** [value] null removes the forced value. */
    suspend fun force(name: String, value: Boolean?) {
        if (value == null) overrides.remove(name) else overrides.putBoolean(name, value)
    }

    internal companion object {
        const val SAVED_STORE = "feature_flags"
        const val OVERRIDES_STORE = "feature_flag_overrides"
    }
}
