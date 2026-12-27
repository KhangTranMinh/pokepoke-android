package com.khangtm.pokepoke.feature.shop.impl.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** On every screen that sells something: the money and the cards are not real. */
@Composable
internal fun SimulatedNotice() {
    Text(
        text = stringResource(R.string.shop_simulated),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = PokeSpacing.lg),
    )
}
