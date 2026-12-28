package com.khangtm.pokepoke.ui.designsystem.component.state

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.component.PokeTextButton
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.LoadMoreState
import com.khangtm.pokepoke.ui.translation.R

private val FooterProgressSize = 24.dp

/** Footer of a paged list. Shows nothing for [LoadMoreState.Idle] and [LoadMoreState.EndReached]. */
@Composable
fun LoadMoreFooter(
    state: LoadMoreState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        LoadMoreState.Idle, LoadMoreState.EndReached -> Unit
        LoadMoreState.Loading -> {
            val description = stringResource(R.string.ui_loading)
            Box(
                modifier = modifier.fillMaxWidth().padding(PokeSpacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(FooterProgressSize).semantics { contentDescription = description },
                    strokeWidth = 2.dp,
                )
            }
        }

        is LoadMoreState.Error -> Row(
            modifier = modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.ui_load_more_error),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PokeTextButton(text = stringResource(R.string.ui_retry), onClick = onRetry)
        }
    }
}
