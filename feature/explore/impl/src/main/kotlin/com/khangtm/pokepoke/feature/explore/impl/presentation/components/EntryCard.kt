package com.khangtm.pokepoke.feature.explore.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.explore.impl.presentation.ExploreCardUiState
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val TileSize = 48.dp

private val IconSize = 24.dp

/**
 * The whole card is one button: TalkBack reads title, description, action and the sign-in line together. It fills the
 * height it is given, so cards side by side look even, with the action at the bottom.
 */
@Composable
internal fun EntryCard(
    card: ExploreCardUiState,
    showsLoginHint: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth().semantics { role = Role.Button }) {
        Column(
            Modifier.fillMaxHeight().padding(PokeSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md)) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.size(TileSize),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(card.illustration),
                            contentDescription = null,
                            modifier = Modifier.size(IconSize),
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(text = card.title.asString(), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = card.description.asString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            // Looks like the button, but the card is what is clicked.
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    text = card.actionLabel.asString(),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.xs),
                )
            }
            if (showsLoginHint) {
                Text(
                    text = stringResource(R.string.explore_login_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
