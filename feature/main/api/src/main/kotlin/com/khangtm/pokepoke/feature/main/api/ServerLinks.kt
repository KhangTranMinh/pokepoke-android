package com.khangtm.pokepoke.feature.main.api

/**
 * A link the backend asks the app to open, in an in-app message or a push (backend `docs/api.md` §22): the part after
 * `<scheme>://`. Only the paths listed there; it then goes the way of any deeplink, with its login and flag rules.
 */
object ServerLinks {

    private val paths = setOf(
        "home", "explore", "quiz", "chat", "rewards", "rewards/cart", "collection", "store", "store/subscription",
        "me", "me/credit", "favourite",
    )
    private val pokemon = Regex("pokemon/[1-9][0-9]{0,5}")

    /** The deeplink of [link] for this build, or null when the path is not one of those. */
    fun uri(scheme: String, link: String): String? =
        if (link in paths || pokemon.matches(link)) "$scheme://$link" else null
}
