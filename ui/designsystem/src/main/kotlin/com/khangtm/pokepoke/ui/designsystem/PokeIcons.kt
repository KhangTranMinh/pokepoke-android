package com.khangtm.pokepoke.ui.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource

object PokeIcons {
    val Home: ImageVector = Icons.Outlined.Home
    val HomeSelected: ImageVector = Icons.Filled.Home
    val Favourite: ImageVector = Icons.Outlined.FavoriteBorder
    val FavouriteSelected: ImageVector = Icons.Filled.Favorite
    val Profile: ImageVector = Icons.Outlined.Person
    val ProfileSelected: ImageVector = Icons.Filled.Person
    val Search: ImageVector = Icons.Filled.Search
    val Clear: ImageVector = Icons.Filled.Clear
    val Close: ImageVector = Icons.Filled.Close
    val Check: ImageVector = Icons.Filled.Check
    val Back: ImageVector = Icons.AutoMirrored.Filled.ArrowBack
    val Forward: ImageVector = Icons.AutoMirrored.Filled.ArrowForward
    val Delete: ImageVector = Icons.Outlined.Delete
    val Lock: ImageVector = Icons.Outlined.Lock
    val Info: ImageVector = Icons.Outlined.Info
    val Star: ImageVector = Icons.Filled.Star
    val Send: ImageVector = Icons.AutoMirrored.Filled.Send

    // Material "chat" (speech bubble with lines): only in material-icons-extended.
    val Chat: ImageVector = materialVector(
        "Chat",
        "M20,2H4c-1.1,0 -1.99,0.9 -1.99,2L2,22l4,-4h14c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zM6,9h12v2H6V9z" +
            "M14,14H6v-2h8v2zM18,8H6V6h12v2z",
    )

    // Material "explore" (compass): only in material-icons-extended, which the app does not ship.
    val Explore: ImageVector = materialVector(
        "Explore",
        "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 " +
            "8,-8 8,3.59 8,8 -3.59,8 -8,8zM6.5,17.5l7.51,-3.49L17.5,6.5 9.99,9.99 6.5,17.5zM12,10.9c0.61,0 1.1,0.49 " +
            "1.1,1.1s-0.49,1.1 -1.1,1.1 -1.1,-0.49 -1.1,-1.1 0.49,-1.1 1.1,-1.1z",
    )
    val ExploreSelected: ImageVector = materialVector(
        "ExploreSelected",
        "M12,10.9c-0.61,0 -1.1,0.49 -1.1,1.1s0.49,1.1 1.1,1.1c0.61,0 1.1,-0.49 1.1,-1.1s-0.49,-1.1 -1.1,-1.1zM12,2C6.48," +
            "2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM14.19,14.19L6,18l3.81,-8.19L18,6l-3.81,8.19z",
    )

    val Language: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_language)
    val Analytics: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_bar_chart)
    val Credit: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_toll)
    val CloudOff: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_cloud_off)
    val Visibility: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_visibility)
    val VisibilityOff: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_visibility_off)
    val Pokeball: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_catching_pokemon)
}

/** A 24 dp one-color icon from SVG path data, like the ones of `Icons`. */
private fun materialVector(name: String, pathData: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .addPath(addPathNodes(pathData), fill = SolidColor(Color.Black))
        .build()
