package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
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

/** A test period lasts minutes, so its times show the seconds (backend `docs/api.md` §19.3). */
@Composable
internal fun planDateText(instant: Instant, testMode: Boolean): String = DateTimeFormatter
    .ofLocalizedDateTime(FormatStyle.MEDIUM, if (testMode) FormatStyle.MEDIUM else FormatStyle.SHORT)
    .withLocale(LocalConfiguration.current.locales[0])
    .withZone(ZoneId.systemDefault())
    .format(instant)

/** A date of a plan: the day alone, weeks or months away; a test period lasts minutes, so it shows the time. */
@Composable
internal fun planDayText(instant: Instant, testMode: Boolean): String {
    if (testMode) return planDateText(instant, testMode = true)
    return DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(LocalConfiguration.current.locales[0])
        .withZone(ZoneId.systemDefault())
        .format(instant)
}
