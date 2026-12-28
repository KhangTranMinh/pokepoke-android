package com.khangtm.pokepoke.ui.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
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
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.R

object PokeIcons {
    val Home: ImageVector = Icons.Outlined.Home
    val HomeSelected: ImageVector = Icons.Filled.Home
    val Favourite: ImageVector = Icons.Outlined.FavoriteBorder
    val FavouriteSelected: ImageVector = Icons.Filled.Favorite
    val Me: ImageVector = Icons.Outlined.Person
    val MeSelected: ImageVector = Icons.Filled.Person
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

    // The chatbot: Material "smart_toy". iOS draws the same path. Even-odd cuts out the eyes and the mouth.
    val ChatBot: ImageVector = materialVector(
        "ChatBot",
        "M20,9V7c0,-1.1 -0.9,-2 -2,-2h-3c0,-1.66 -1.34,-3 -3,-3S9,3.34 9,5H6C4.9,5 4,5.9 4,7v2c-1.66,0 -3,1.34 -3,3" +
            "s1.34,3 3,3v4c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2v-4c1.66,0 3,-1.34 3,-3S21.66,9 20,9zM7.5,11.5C7.5,10.67 " +
            "8.17,10 9,10s1.5,0.67 1.5,1.5S9.83,13 9,13S7.5,12.33 7.5,11.5zM16,17H8v-2h8V17zM15,13c-0.83,0 -1.5,-0.67 " +
            "-1.5,-1.5S14.17,10 15,10s1.5,0.67 1.5,1.5S15.83,13 15,13z",
        PathFillType.EvenOdd,
    )

    // The four below are Material icons of material-icons-extended 1.7.8 (path data as there).

    // "star_outline": an outlined star, easy to tell apart from the coin of Credit. iOS uses SF Symbol "star".
    val Subscription: ImageVector = materialVector(
        "Subscription",
        "M22,9.24l-7.19,-0.62L12,2L9.19,8.63L2,9.24l5.46,4.73L5.82,21L12,17.27L18.18,21l-1.63,-7.03L22,9.24z" +
            "M12,15.4l-3.76,2.27l1,-4.28l-3.32,-2.88l4.38,-0.38L12,6.1l1.71,4.04l4.38,0.38l-3.32,2.88l1,4.28L12,15.4z",
    )

    // "receipt".
    val Transactions: ImageVector = materialVector(
        "Transactions",
        "M18,17L6,17v-2h12v2zM18,13L6,13v-2h12v2zM18,9L6,9L6,7h12v2zM3,22l1.5,-1.5L6,22l1.5,-1.5L9,22l1.5,-1.5L12,22" +
            "l1.5,-1.5L15,22l1.5,-1.5L18,22l1.5,-1.5L21,22L21,2l-1.5,1.5L18,2l-1.5,1.5L15,2l-1.5,1.5L12,2l-1.5,1.5L9,2" +
            "L7.5,3.5L6,2L4.5,3.5L3,2v20z",
    )

    // "campaign": a megaphone.
    val Promotions: ImageVector = materialVector(
        "Promotions",
        "M18,11v2h4v-2h-4zM16,17.61c0.96,0.71 2.21,1.65 3.2,2.39c0.4,-0.53 0.8,-1.07 1.2,-1.6c-0.99,-0.74 -2.24,-1.68 " +
            "-3.2,-2.4c-0.4,0.54 -0.8,1.08 -1.2,1.61zM20.4,5.6c-0.4,-0.53 -0.8,-1.07 -1.2,-1.6c-0.99,0.74 -2.24,1.68 " +
            "-3.2,2.4c0.4,0.53 0.8,1.07 1.2,1.6c0.96,-0.72 2.21,-1.65 3.2,-2.4zM4,9c-1.1,0 -2,0.9 -2,2v2c0,1.1 0.9,2 " +
            "2,2h1v4h2v-4h1l5,3L13,6L8,9L4,9zM15.5,12c0,-1.33 -0.58,-2.53 -1.5,-3.35v6.69c0.92,-0.81 1.5,-2.01 1.5,-3.34z",
    )

    // "palette": avatar and theme.
    val Appearance: ImageVector = materialVector(
        "Appearance",
        "M12,2C6.49,2 2,6.49 2,12s4.49,10 10,10c1.38,0 2.5,-1.12 2.5,-2.5c0,-0.61 -0.23,-1.2 -0.64,-1.67c-0.08,-0.1 " +
            "-0.13,-0.21 -0.13,-0.33c0,-0.28 0.22,-0.5 0.5,-0.5H16c3.31,0 6,-2.69 6,-6C22,6.04 17.51,2 12,2zM17.5,13" +
            "c-0.83,0 -1.5,-0.67 -1.5,-1.5c0,-0.83 0.67,-1.5 1.5,-1.5s1.5,0.67 1.5,1.5C19,12.33 18.33,13 17.5,13zM14.5,9" +
            "C13.67,9 13,8.33 13,7.5C13,6.67 13.67,6 14.5,6S16,6.67 16,7.5C16,8.33 15.33,9 14.5,9zM5,11.5C5,10.67 5.67,10 " +
            "6.5,10S8,10.67 8,11.5C8,12.33 7.33,13 6.5,13S5,12.33 5,11.5zM11,7.5C11,8.33 10.33,9 9.5,9S8,8.33 8,7.5" +
            "C8,6.67 8.67,6 9.5,6S11,6.67 11,7.5z",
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
    /** A Poké Ball, always gold: show it with [CreditIcon]. */
    val Credit: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_catching_pokemon)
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
private fun materialVector(name: String, pathData: String, fillType: PathFillType = PathFillType.NonZero): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .addPath(addPathNodes(pathData), pathFillType = fillType, fill = SolidColor(Color.Black))
        .build()
