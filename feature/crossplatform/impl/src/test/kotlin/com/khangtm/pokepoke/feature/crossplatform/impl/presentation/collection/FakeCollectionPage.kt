package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import android.content.Context
import android.view.View
import android.widget.TextView
import com.khangtm.pokepoke.collection_host.CollectionCallbacks
import com.khangtm.pokepoke.collection_host.CollectionConfig
import kotlinx.coroutines.flow.MutableStateFlow

/** Stands for the Flutter page, which cannot run in a unit test: records what the screen does with it. */
internal class FakeCollectionPage(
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

    override fun back() {
        backs++
    }

    override fun createView(context: Context): View = TextView(context).apply { text = "collection" }

    override fun close() {
        closes++
    }
}
