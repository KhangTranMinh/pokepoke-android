package com.khangtm.pokepoke.ui.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun PokeListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    /** In place of [leadingIcon] when an icon has a look of its own, e.g. [CreditIcon]. */
    leading: (@Composable () -> Unit)? = null,
) {
    ListItem(
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
        supportingContent = supporting?.let { { Text(it) } },
        leadingContent = leading ?: leadingIcon?.let { { Icon(it, contentDescription = null) } },
        trailingContent = trailing,
    ) {
        Text(headline)
    }
}
