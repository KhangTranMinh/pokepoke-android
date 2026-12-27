package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import android.content.Context
import android.view.View
import com.khangtm.pokepoke.collection_host.CollectionCallbacks
import com.khangtm.pokepoke.collection_host.CollectionConfig
import kotlinx.coroutines.flow.StateFlow

/**
 * One opening of the collection page: what the screen uses of the library's `CollectionPage`, which starts a Flutter
 * engine and so cannot run in a unit test. Public for the tests of `:app`, which give a fake one.
 */
interface CollectionPageHandle : AutoCloseable {
    /** A card is open: system back closes it through [back]. */
    val canGoBack: StateFlow<Boolean>

    fun update(config: CollectionConfig, callbacks: CollectionCallbacks)

    fun back()

    /** [context] is the context of the Activity. */
    fun createView(context: Context): View

    /** Destroys the engine and cancels the running requests. */
    override fun close()
}
