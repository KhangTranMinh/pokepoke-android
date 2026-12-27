package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance.AppearanceChoice

/** A frame or a theme: a sample, the name, the plan it needs, and whether it is in use or locked. */
@Composable
internal fun ChoiceRow(
    choice: AppearanceChoice,
    name: String,
    isEnabled: Boolean,
    onClick: () -> Unit,
    sample: @Composable () -> Unit,
) {
    val plan = choice.requiredPlan?.let { needsPlanText(it) }
    val waiting = if (choice.isWaiting) stringResource(R.string.appearance_waiting) else null
    val supporting = listOfNotNull(plan, waiting).joinToString(" · ")
    ListItem(
        headlineContent = { Text(name) },
        supportingContent = if (supporting.isEmpty()) null else ({ Text(supporting) }),
        leadingContent = sample,
        trailingContent = {
            if (choice.isCurrent) {
                Icon(PokeIcons.Check, contentDescription = stringResource(R.string.appearance_in_use))
            } else if (choice.isLocked) {
                Icon(PokeIcons.Lock, contentDescription = stringResource(R.string.appearance_locked))
            }
        },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
        modifier = Modifier.clickable(enabled = isEnabled, onClick = onClick),
    )
}
