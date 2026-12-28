package com.khangtm.pokepoke.feature.quiz.impl.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val OptionMinHeight = 56.dp

private val OptionIconSize = 20.dp

/** Right and wrong differ by icon, border and spoken state, not only by colour. */
@Composable
internal fun OptionButton(name: String, look: OptionLook, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val (green, greenFill) = correctColors()
    val accent = when (look) {
        OptionLook.CORRECT -> green
        OptionLook.WRONG -> scheme.error
        OptionLook.SELECTED, OptionLook.SENDING -> scheme.primary
        OptionLook.NORMAL, OptionLook.DISABLED -> null
    }
    val fill = when (look) {
        OptionLook.CORRECT -> greenFill
        OptionLook.WRONG -> scheme.errorContainer
        OptionLook.SELECTED, OptionLook.SENDING -> scheme.primaryContainer
        OptionLook.NORMAL, OptionLook.DISABLED -> scheme.surfaceContainerLow
    }
    val content = when (look) {
        OptionLook.WRONG -> scheme.onErrorContainer
        OptionLook.SELECTED, OptionLook.SENDING -> scheme.onPrimaryContainer
        OptionLook.DISABLED -> scheme.onSurfaceVariant
        OptionLook.NORMAL, OptionLook.CORRECT -> scheme.onSurface
    }
    val spoken = when (look) {
        OptionLook.CORRECT -> stringResource(R.string.quiz_option_correct)
        OptionLook.WRONG -> stringResource(R.string.quiz_option_wrong)
        OptionLook.SENDING -> stringResource(R.string.quiz_option_sending)
        OptionLook.NORMAL, OptionLook.DISABLED, OptionLook.SELECTED -> null
    }
    Surface(
        onClick = onClick,
        enabled = look == OptionLook.NORMAL,
        modifier = modifier
            .heightIn(min = OptionMinHeight)
            .semantics { if (spoken != null) stateDescription = spoken },
        shape = MaterialTheme.shapes.medium,
        color = fill,
        contentColor = content,
        border = BorderStroke(if (accent == null) 1.dp else 2.dp, accent ?: scheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(PokeSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (look) {
                OptionLook.SENDING -> CircularProgressIndicator(Modifier.size(OptionIconSize), strokeWidth = 2.dp)
                OptionLook.CORRECT ->
                    Icon(PokeIcons.Check, contentDescription = null, Modifier.size(OptionIconSize), tint = green)
                OptionLook.WRONG ->
                    Icon(PokeIcons.Close, contentDescription = null, Modifier.size(OptionIconSize), tint = scheme.error)
                OptionLook.NORMAL, OptionLook.DISABLED, OptionLook.SELECTED -> Unit
            }
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                textDecoration = if (look == OptionLook.WRONG) TextDecoration.LineThrough else null,
            )
        }
    }
}
