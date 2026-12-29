package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
internal fun CollectionRoute(pages: CollectionPageFactory, showBadge: Boolean, viewModel: CollectionViewModel = hiltViewModel()) {
    CollectionScreen(viewModel.hostApi, pages, viewModel::onAction, showBadge)
}
