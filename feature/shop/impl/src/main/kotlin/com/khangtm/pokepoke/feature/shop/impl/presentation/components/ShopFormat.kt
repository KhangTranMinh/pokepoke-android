package com.khangtm.pokepoke.feature.shop.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.text.NumberFormat
import java.util.Currency

/** `25.000 ₫` / `₫25,000`, in the language of the app. */
@Composable
internal fun priceText(vnd: Long): String = NumberFormat.getCurrencyInstance(LocalConfiguration.current.locales[0])
    .apply {
        currency = Currency.getInstance("VND")
        maximumFractionDigits = 0
    }
    .format(vnd)

@Composable
internal fun countText(value: Int): String =
    NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0]).format(value)
