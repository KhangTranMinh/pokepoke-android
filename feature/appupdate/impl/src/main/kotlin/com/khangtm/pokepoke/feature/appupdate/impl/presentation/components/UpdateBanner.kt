package com.khangtm.pokepoke.feature.appupdate.impl.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.component.PokeTextButton
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun UpdateBanner(onUpdate: (() -> Unit)?, onDismiss: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(start = PokeSpacing.lg, end = PokeSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.app_update_available),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(vertical = PokeSpacing.sm),
            )
            if (onUpdate != null) {
                PokeTextButton(text = stringResource(R.string.app_update_button), onClick = onUpdate)
            }
            IconButton(onClick = onDismiss) {
                Icon(PokeIcons.Close, contentDescription = stringResource(R.string.app_update_dismiss))
            }
        }
    }
}
