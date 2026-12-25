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

private val SERVER_ERROR = MockScenario("server_error", "error_internal.json", status = 500)

/** Every mocked endpoint. The task that wires a phase to the real backend removes its routes and assets (phase3.md §1). */
internal val MOCK_ROUTES: List<MockRoute> = listOf(
    MockRoute(
        "GET",
        "v1/features",
        listOf(MockScenario("ok", "features.json"), MockScenario("all_off", "features_all_off.json"), SERVER_ERROR),
    ),
    MockRoute(
        "GET",
        "v1/me/credit",
        listOf(MockScenario("ok", "credit.json"), MockScenario("zero", "credit_zero.json"), SERVER_ERROR),
    ),
    MockRoute(
        "GET",
        "v1/me/credit/entries",
        listOf(MockScenario("ok", "credit_entries.json"), MockScenario("empty", "credit_entries_empty.json"), SERVER_ERROR),
    ),
    MockRoute(
        "POST",
        "v1/events",
        listOf(
            MockScenario("ok", "events.json"),
            MockScenario("rejected", "events_rejected.json"),
            MockScenario("feature_disabled", "error_feature_disabled.json", status = 403),
            SERVER_ERROR,
        ),
    ),
)
