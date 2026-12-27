package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import android.content.Context
import com.khangtm.pokepoke.collection_host.CollectionCallbacks
import com.khangtm.pokepoke.collection_host.CollectionConfig
import com.khangtm.pokepoke.collection_host.CollectionHostApi

/** Opens the collection page. Bound in `CollectionPageModule`. */
fun interface CollectionPageFactory {
    fun open(
        context: Context,
        hostApi: CollectionHostApi,
        config: CollectionConfig,
        callbacks: CollectionCallbacks,
    ): CollectionPageHandle
}
