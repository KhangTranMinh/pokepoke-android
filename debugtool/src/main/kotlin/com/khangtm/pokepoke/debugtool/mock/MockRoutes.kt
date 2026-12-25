package com.khangtm.pokepoke.debugtool.mock

/** One answer a route can give: HTTP [status] and the body in `assets/mock/`[asset] (copied from the backend's api.md). */
internal data class MockScenario(val id: String, val asset: String, val status: Int = 200)

/**
 * One mocked endpoint. [pathPattern] is the whole path without the leading slash; a `{name}` segment matches any value.
 * The first scenario is the default. Mocks keep no state: to see other data, pick another scenario.
 */
internal data class MockRoute(val method: String, val pathPattern: String, val scenarios: List<MockScenario>) {

    /** Stable key of the route, also its title on the Mock API screen. */
    val id: String get() = "$method $pathPattern"

    private val segments = pathPattern.split('/')

    fun matches(method: String, pathSegments: List<String>): Boolean =
        method == this.method && pathSegments.size == segments.size &&
            segments.zip(pathSegments).all { (pattern, actual) ->
                if (pattern.startsWith("{")) actual.isNotEmpty() else pattern == actual
            }

    fun scenario(id: String?): MockScenario = scenarios.firstOrNull { it.id == id } ?: scenarios.first()
}

/**
 * Every mocked endpoint. A task adds routes (and their JSON in `assets/mock/`) only for an API that is not on the dev
 * backend yet, and the task that joins it removes them (phase3.md §1). Empty: nothing is answered on the device.
 */
internal val MOCK_ROUTES: List<MockRoute> = emptyList()
