package com.khangtm.pokepoke.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/**
 * One line of a list row with something at each end. When the two do not fit side by side, as with a large font, the end
 * moves under the start: neither is squeezed or cut.
 */
@Composable
fun PokeSplitRow(start: @Composable () -> Unit, end: @Composable () -> Unit, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.padding(end = PokeSpacing.md)) { start() }
        end()
    }
}
