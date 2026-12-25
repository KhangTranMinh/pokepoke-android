package com.khangtm.pokepoke.feature.details.impl.presentation.details.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun FavouriteButton(isFavourite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavourite) PokeIcons.FavouriteSelected else PokeIcons.Favourite,
            contentDescription = stringResource(
                if (isFavourite) R.string.details_remove_favourite else R.string.details_add_favourite,
            ),
            tint = if (isFavourite) MaterialTheme.colorScheme.primary else LocalContentColor.current,
        )
    }
}
