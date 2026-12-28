package com.khangtm.pokepoke.ui.designsystem.component.pokemon

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.translation.R

/** The height of a Pokémon in the app's words, from the decimetres of the API. */
@Composable
fun pokemonHeight(decimeters: Int): String = stringResource(R.string.details_height_value, decimeters / 10f)

/** The weight of a Pokémon in the app's words, from the hectograms of the API. */
@Composable
fun pokemonWeight(hectograms: Int): String = stringResource(R.string.details_weight_value, hectograms / 10f)
