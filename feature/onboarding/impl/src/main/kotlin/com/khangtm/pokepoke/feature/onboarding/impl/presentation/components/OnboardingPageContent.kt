package com.khangtm.pokepoke.feature.onboarding.impl.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val IllustrationCircleSize = 200.dp

private val IllustrationIconSize = 120.dp

internal enum class OnboardingPage(@StringRes val title: Int, @StringRes val body: Int) {
    Discover(R.string.onboarding_page1_title, R.string.onboarding_page1_body),
    Search(R.string.onboarding_page2_title, R.string.onboarding_page2_body),
    Favourites(R.string.onboarding_page3_title, R.string.onboarding_page3_body),
}

@Composable
private fun OnboardingPage.icon(): ImageVector = when (this) {
    OnboardingPage.Discover -> PokeIcons.Pokeball
    OnboardingPage.Search -> PokeIcons.Search
    OnboardingPage.Favourites -> PokeIcons.FavouriteSelected
}

@Composable
internal fun OnboardingPageContent(page: OnboardingPage, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = PokeSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(IllustrationCircleSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = page.icon(),
                contentDescription = null,
                modifier = Modifier.size(IllustrationIconSize),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(PokeSpacing.xxl))
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth),
        )
        Spacer(Modifier.height(PokeSpacing.md))
        Text(
            text = stringResource(page.body),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth),
        )
    }
}
