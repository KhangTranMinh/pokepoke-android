package com.khangtm.pokepoke.e2e

import android.content.Context
import android.view.View
import android.widget.TextView
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionPageHandle
import com.khangtm.pokepoke.collection_host.CollectionCallbacks
import com.khangtm.pokepoke.collection_host.CollectionConfig
import com.khangtm.pokepoke.collection_host.CollectionHostApi
import kotlinx.coroutines.flow.MutableStateFlow

/** Stands for the Flutter page: it shows nothing of its own, the test plays it through [hostApi] and [callbacks]. */
internal class FakeCollectionPage(
    val hostApi: CollectionHostApi,
    var config: CollectionConfig,
    var callbacks: CollectionCallbacks,
) : CollectionPageHandle {
    override val canGoBack = MutableStateFlow(false)

    var backs = 0
        private set
    var closes = 0
        private set

    override fun update(config: CollectionConfig, callbacks: CollectionCallbacks) {
        this.config = config
        this.callbacks = callbacks
    }

    /** As the real page: back closes the card that is open. */
    override fun back() {
        backs++
        canGoBack.value = false
    }

    override fun createView(context: Context): View = TextView(context).apply { text = "fake collection" }

    override fun close() {
        closes++
    }
}
