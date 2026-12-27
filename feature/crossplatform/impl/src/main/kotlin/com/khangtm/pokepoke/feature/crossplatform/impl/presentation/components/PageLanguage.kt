package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/** The language to tell an embedded page: `en` or `vi`. The configuration has the per-app language. */
@Composable
internal fun pageLanguage(): String = if (LocalConfiguration.current.locales[0].language == "vi") "vi" else "en"
