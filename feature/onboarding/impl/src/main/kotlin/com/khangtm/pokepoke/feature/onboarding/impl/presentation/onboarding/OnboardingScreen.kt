package com.khangtm.pokepoke.feature.onboarding.impl.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.onboarding.impl.presentation.onboarding.components.OnboardingPage
import com.khangtm.pokepoke.feature.onboarding.impl.presentation.onboarding.components.OnboardingPageContent
import com.khangtm.pokepoke.feature.onboarding.impl.presentation.onboarding.components.PageIndicator
import com.khangtm.pokepoke.ui.designsystem.PokePrimaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTextButton
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun OnboardingScreen(
    state: OnboardingUiState,
    onAction: (OnboardingUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(initialPage = state.page, pageCount = { state.pageCount })

    // The pager is the source of truth while swiping; the state drives it for the Next button.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { onAction(OnboardingUiAction.PageChanged(it)) }
    }
    LaunchedEffect(state.page) {
        if (pagerState.currentPage != state.page) pagerState.animateScrollToPage(state.page)
    }

    Scaffold(modifier = modifier, containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(PokeSizes.minTouchTarget).padding(horizontal = PokeSpacing.sm),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!state.isLastPage) {
                    PokeTextButton(
                        text = stringResource(R.string.onboarding_skip),
                        onClick = { if (!state.isFinishing) onAction(OnboardingUiAction.Skip) },
                    )
                }
            }
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
                OnboardingPageContent(OnboardingPage.entries[index])
            }
            PageIndicator(count = state.pageCount, selected = state.page)
            PokePrimaryButton(
                text = stringResource(if (state.isLastPage) R.string.onboarding_get_started else R.string.onboarding_next),
                onClick = { onAction(OnboardingUiAction.Next) },
                loading = state.isFinishing,
                modifier = Modifier
                    .widthIn(max = PokeSizes.maxContentWidth)
                    .padding(horizontal = PokeSpacing.xl, vertical = PokeSpacing.xl),
            )
        }
    }
}
