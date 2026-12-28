package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.component.PokeDialog
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceUiAction
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.PlanRequired

@Composable
internal fun PlanRequiredDialog(required: PlanRequired, onAction: (AppearanceUiAction) -> Unit) {
    val dismiss = { onAction(AppearanceUiAction.DismissPlanRequired) }
    val title = needsPlanText(required.tier)
    val text = stringResource(R.string.appearance_plan_required_message)
    if (required.canSubscribe) {
        PokeDialog(
            title = title,
            text = text,
            confirmText = stringResource(R.string.appearance_see_plans),
            onConfirm = { onAction(AppearanceUiAction.SeePlans) },
            dismissText = stringResource(R.string.appearance_close),
            onDismiss = dismiss,
        )
    } else {
        AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(title) },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.appearance_close)) } },
        )
    }
}
