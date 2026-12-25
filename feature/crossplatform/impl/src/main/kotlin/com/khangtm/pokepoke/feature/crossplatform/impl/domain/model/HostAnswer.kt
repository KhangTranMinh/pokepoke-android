package com.khangtm.pokepoke.feature.crossplatform.impl.domain.model

/** What the server said, whatever the status: an HTTP error is an answer, not a failure. */
internal data class HostAnswer(val status: Int, val body: String?)
