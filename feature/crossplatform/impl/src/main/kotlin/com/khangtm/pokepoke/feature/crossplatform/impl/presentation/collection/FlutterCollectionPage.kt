package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import android.content.Context
import android.view.View
import com.khangtm.pokepoke.collection_host.CollectionCallbacks
import com.khangtm.pokepoke.collection_host.CollectionConfig
import com.khangtm.pokepoke.collection_host.CollectionPage
import kotlinx.coroutines.flow.StateFlow

/** The page of the library, with a Flutter engine of its own. Main thread only. */
internal class FlutterCollectionPage(private val page: CollectionPage) : CollectionPageHandle {

    override val canGoBack: StateFlow<Boolean> get() = page.canGoBack

    override fun update(config: CollectionConfig, callbacks: CollectionCallbacks) {
        page.config = config
        page.callbacks = callbacks
    }

    override fun back() = page.back()

    override fun createView(context: Context): View = page.createView(context)

    override fun close() = page.close()
}
