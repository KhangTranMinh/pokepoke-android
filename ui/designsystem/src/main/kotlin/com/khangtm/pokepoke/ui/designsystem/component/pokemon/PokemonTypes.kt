package com.khangtm.pokepoke.ui.designsystem.component.pokemon

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.component.PokeChip
import com.khangtm.pokepoke.ui.translation.R

/** Brand color of a Pokémon type, by its PokeAPI key (screens.md §5.3); it does not change with the theme. */
fun pokemonTypeColor(typeKey: String): Color = when (typeKey) {
    "normal" -> Color(0xFFA8A77A)
    "fire" -> Color(0xFFEE8130)
    "water" -> Color(0xFF6390F0)
    "electric" -> Color(0xFFF7D02C)
    "grass" -> Color(0xFF7AC74C)
    "ice" -> Color(0xFF96D9D6)
    "fighting" -> Color(0xFFC22E28)
    "poison" -> Color(0xFFA33EA1)
    "ground" -> Color(0xFFE2BF65)
    "flying" -> Color(0xFFA98FF3)
    "psychic" -> Color(0xFFF95587)
    "bug" -> Color(0xFFA6B91A)
    "rock" -> Color(0xFFB6A136)
    "ghost" -> Color(0xFF735797)
    "dragon" -> Color(0xFF6F35FC)
    "dark" -> Color(0xFF705746)
    "steel" -> Color(0xFFB7B7CE)
    "fairy" -> Color(0xFFD685AD)
    else -> Color(0xFF68A090)
}

@StringRes
fun pokemonTypeLabelRes(typeKey: String): Int = when (typeKey) {
    "normal" -> R.string.details_type_normal
    "fire" -> R.string.details_type_fire
    "water" -> R.string.details_type_water
    "electric" -> R.string.details_type_electric
    "grass" -> R.string.details_type_grass
    "ice" -> R.string.details_type_ice
    "fighting" -> R.string.details_type_fighting
    "poison" -> R.string.details_type_poison
    "ground" -> R.string.details_type_ground
    "flying" -> R.string.details_type_flying
    "psychic" -> R.string.details_type_psychic
    "bug" -> R.string.details_type_bug
    "rock" -> R.string.details_type_rock
    "ghost" -> R.string.details_type_ghost
    "dragon" -> R.string.details_type_dragon
    "dark" -> R.string.details_type_dark
    "steel" -> R.string.details_type_steel
    "fairy" -> R.string.details_type_fairy
    else -> R.string.details_type_unknown
}

/** White on dark colors, black on light ones. */
internal fun Color.contentColor(): Color = if (luminance() < 0.5f) Color.White else Color.Black

/** The colored name of a type. */
@Composable
fun PokemonTypeChip(typeKey: String, modifier: Modifier = Modifier) {
    val color = pokemonTypeColor(typeKey)
    PokeChip(
        text = stringResource(pokemonTypeLabelRes(typeKey)),
        modifier = modifier,
        containerColor = color,
        contentColor = color.contentColor(),
    )
}
