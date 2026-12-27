package com.khangtm.pokepoke.debugtool.mock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import com.khangtm.pokepoke.debugtool.DebugScaffold
import com.khangtm.pokepoke.debugtool.R
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MockApiScreen(
    state: MockApiUiState,
    onAction: (MockApiUiAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DebugScaffold(stringResource(R.string.debugtool_home_mock), onBack = onBack, modifier = modifier) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(state.enabled, role = Role.Switch) { onAction(MockApiUiAction.SetEnabled(it)) }
                    .padding(PokeSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.debugtool_mock_switch), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.debugtool_mock_switch_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = state.enabled, onCheckedChange = null)
            }
            HorizontalDivider()
            if (state.routes.isEmpty()) {
                Text(
                    stringResource(R.string.debugtool_mock_empty),
                    modifier = Modifier.padding(PokeSpacing.lg),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            state.routes.forEach { route ->
                Column(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm)) {
                    Text(route.id, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
                        route.scenarios.forEach { scenario ->
                            FilterChip(
                                selected = scenario == route.selected,
                                onClick = { onAction(MockApiUiAction.SelectScenario(route.id, scenario)) },
                                label = { Text(scenario) },
                                enabled = state.enabled,
                            )
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }
}
