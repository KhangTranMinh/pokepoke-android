package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun CollectionRoute(pages: CollectionPageFactory, showBadge: Boolean, viewModel: CollectionViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CollectionScreen(state, viewModel.hostApi, pages, viewModel::onAction, showBadge)
}
