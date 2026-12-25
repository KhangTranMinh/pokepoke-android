package com.khangtm.pokepoke.debugtool.mock

import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The master switch (off by default) and the scenario picked for each route (none picked → the first one). */
internal data class MockConfig(val enabled: Boolean = false, val scenarios: Map<String, String> = emptyMap())

/** [MockConfig] saved in the store `debug_mock`. */
@Singleton
internal class MockSettings @Inject constructor(factory: KeyValueStoreFactory) {

    private val store = factory.create(STORE)

    val config: Flow<MockConfig> = store.observeAll().map { entries ->
        MockConfig(
            enabled = entries[KEY_ENABLED] as? Boolean ?: false,
            scenarios = entries.entries
                .filter { it.key.startsWith(SCENARIO_PREFIX) }
                .associate { it.key.removePrefix(SCENARIO_PREFIX) to it.value.toString() },
        )
    }

    suspend fun setEnabled(enabled: Boolean) = store.putBoolean(KEY_ENABLED, enabled)

    suspend fun setScenario(routeId: String, scenarioId: String) = store.putString(SCENARIO_PREFIX + routeId, scenarioId)

    private companion object {
        const val STORE = "debug_mock"
        const val KEY_ENABLED = "enabled"
        const val SCENARIO_PREFIX = "scenario:"
    }
}
