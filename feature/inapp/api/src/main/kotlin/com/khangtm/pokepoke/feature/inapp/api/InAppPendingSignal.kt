package com.khangtm.pokepoke.feature.inapp.api

/**
 * The server said that a message is waiting for the signed-in user. `:app` reads that from the responses (it is a rule
 * of the backend); it is called on a network thread, so it only takes note and returns.
 */
fun interface InAppPendingSignal {
    fun onPending()
}
