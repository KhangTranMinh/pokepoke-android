package com.khangtm.pokepoke.ui.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.max
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/**
 * The title is one line, cut with an ellipsis when it is too long (e.g. a URL path). A [subtitle] goes under it and may
 * wrap; the bar grows so that neither is clipped at a large font. [onBack] != null shows a navigation icon (a back arrow by default; e.g. a close icon for a modal screen). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokeTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    navigationIcon: ImageVector = PokeIcons.Back,
    navigationContentDescription: String = stringResource(R.string.designsystem_back),
    actions: @Composable RowScope.() -> Unit = {},
    subtitle: String? = null,
) {
    var subtitleLines by remember(subtitle) { mutableIntStateOf(1) }
    val typography = MaterialTheme.typography
    val height = if (subtitle == null) {
        TopAppBarDefaults.TopAppBarExpandedHeight
    } else {
        val text = with(LocalDensity.current) {
            typography.titleLarge.lineHeight.toDp() + typography.bodySmall.lineHeight.toDp() * subtitleLines
        }
        max(TopAppBarDefaults.TopAppBarExpandedHeight, text + PokeSpacing.lg)
    }
    TopAppBar(
        title = {
            Column {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        onTextLayout = { subtitleLines = it.lineCount },
                    )
                }
            }
        },
        expandedHeight = height,
        modifier = modifier,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(navigationIcon, contentDescription = navigationContentDescription)
                }
            }
        },
        actions = actions,
    )
}
