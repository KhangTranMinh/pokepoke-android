package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** One line of what the plans give (backend `docs/api.md` §19.1); [NONE] and [ALL] are special values. */
internal data class PlanBenefit(
    val key: BenefitKey,
    val platforms: List<String>,
    val free: Int,
    val monthly: Int,
    val yearly: Int,
) {
    val isAvailableHere: Boolean get() = PLATFORM in platforms

    companion object {
        const val NONE = 0
        const val ALL = -1
        private const val PLATFORM = "android"
    }
}
