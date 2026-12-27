package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import androidx.compose.runtime.retain.RetainObserver

/**
 * Keeps [page] over the recreation of the Activity (rotation, app language) and closes it once the screen has really left
 * the composition.
 */
internal class RetainedCollectionPage(val page: CollectionPageHandle) : RetainObserver {
    override fun onRetired() = page.close()

    override fun onUnused() = page.close()

    override fun onRetained() = Unit

    override fun onEnteredComposition() = Unit

    override fun onExitedComposition() = Unit
}
