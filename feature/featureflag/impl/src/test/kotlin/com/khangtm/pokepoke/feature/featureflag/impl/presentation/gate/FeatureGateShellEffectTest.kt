package com.khangtm.pokepoke.feature.featureflag.impl.presentation.gate

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.ConsumeFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.ObserveFeaturePausedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowToast


@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FeatureGateShellEffectTest {

    @Test
    fun `shows the pending notice once as a toast`() = runComposeUiTest {
        val pending = MutableStateFlow(true)
        val viewModel = FeatureGateViewModel(
            ObserveFeatureEnabledUseCase { MutableStateFlow(AppResult.Success(true)) },
            ObserveFeaturePausedUseCase { pending.map { AppResult.Success(it) } },
            ReportFeaturePausedUseCase { AppResult.Success(Unit) },
            ConsumeFeaturePausedUseCase { pending.value = false; AppResult.Success(Unit) },
            FakeNavigator(),
        )

        setContent { FeatureGateEffect(viewModel) }
        waitForIdle()

        assertEquals("This feature is paused.", ShadowToast.getTextOfLatestToast())
        assertEquals(1, ShadowToast.shownToastCount())
        assertFalse(pending.value)
    }
}
