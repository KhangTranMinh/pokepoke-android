package com.khangtm.pokepoke.debugtool.featureflag

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import com.khangtm.pokepoke.debugtool.DebugScaffold
import com.khangtm.pokepoke.debugtool.R
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeatureFlagsScreen(
    state: FeatureFlagsUiState,
    onAction: (FeatureFlagsUiAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DebugScaffold(stringResource(R.string.debugtool_home_flags), onBack = onBack, modifier = modifier) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
            Text(
                stringResource(if (state.flags.isEmpty()) R.string.debugtool_flags_empty else R.string.debugtool_flags_help),
                modifier = Modifier.padding(PokeSpacing.lg),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider()
            state.flags.forEach { flag ->
                Column(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm)) {
                    Text(flag.name, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
                    Text(
                        stringResource(
                            when (flag.server) {
                                true -> R.string.debugtool_flags_server_on
                                false -> R.string.debugtool_flags_server_off
                                null -> R.string.debugtool_flags_server_none
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
                        listOf(
                            null to R.string.debugtool_flags_use_server,
                            true to R.string.debugtool_flags_force_on,
                            false to R.string.debugtool_flags_force_off,
                        ).forEach { (value, label) ->
                            FilterChip(
                                selected = flag.forced == value,
                                onClick = { onAction(FeatureFlagsUiAction.Force(flag.name, value)) },
                                label = { Text(stringResource(label)) },
                            )
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }
}
