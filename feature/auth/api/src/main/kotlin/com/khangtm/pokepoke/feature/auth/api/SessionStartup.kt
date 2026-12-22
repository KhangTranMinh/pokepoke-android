package com.khangtm.pokepoke.feature.auth.api

/**
 * Called once by the application when the process starts. Removes a session left by an older app version that the
 * backend no longer accepts (T30). Returns at once; the work runs in the background.
 */
fun interface SessionStartup {
    fun start()
}
