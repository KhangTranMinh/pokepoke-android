package com.khangtm.pokepoke.feature.featureflag.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Asks for the "This feature is paused" notice to be shown. For a screen behind no flag of its own that still cannot be
 * opened (the Explore tab with no card); a [FeatureGated] key needs nothing.
 */
fun interface ReportFeaturePausedUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}
