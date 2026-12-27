package com.khangtm.pokepoke.feature.appearance.impl.presentation.components

/** What stands for the user while no avatar is chosen. */
internal fun initialOf(name: String): String = name.trim().take(1).uppercase()
