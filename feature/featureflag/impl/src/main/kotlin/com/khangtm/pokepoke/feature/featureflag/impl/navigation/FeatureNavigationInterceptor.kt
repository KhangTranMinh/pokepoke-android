package com.khangtm.pokepoke.feature.featureflag.impl.navigation

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.InterceptResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.NavigationInterceptor
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.CheckFeatureAccessUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import javax.inject.Inject

/**
 * A request for a [FeatureGated] key whose flag is off goes to Home with a notice. Runs after the auth interceptor, so
 * a signed-out user signs in first and the flag is judged for that user when the pending request is executed.
 */
internal class FeatureNavigationInterceptor @Inject constructor(
    private val checkFeatureAccess: CheckFeatureAccessUseCase,
    private val reportFeaturePaused: ReportFeaturePausedUseCase,
) : NavigationInterceptor {

    override val priority: Int = PRIORITY

    override suspend fun intercept(request: NavRequest, currentStack: List<NavKey>): InterceptResult {
        val gates = request.keys().filterIsInstance<FeatureGated>().map { it.alternativeFeatures + it.feature }.toSet()
        if (gates.isEmpty()) return InterceptResult.Proceed
        if ((checkFeatureAccess(gates) as? AppResult.Success)?.value == true) return InterceptResult.Proceed
        reportFeaturePaused()
        return InterceptResult.Redirect(NavRequest.ResetTo(listOf(HomeNavKey)))
    }

    private fun NavRequest.keys(): List<NavKey> = when (this) {
        is NavRequest.Push -> listOf(key)
        is NavRequest.ReplaceTop -> listOf(key)
        is NavRequest.ResetTo -> keys
    }

    internal companion object {
        const val PRIORITY = 150
    }
}
