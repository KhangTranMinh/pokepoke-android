package com.khangtm.pokepoke.feature.shop.impl.domain.model

/** Newest first. [nextCursor] is sent back unchanged; null on the last page. */
internal data class TransactionPage(val items: List<ShopTransaction>, val nextCursor: String?)
