package com.khangtm.pokepoke.feature.pushnotification.impl.domain.model

/** What is registered: this [token] of this installation for this user. Not a data class: the token is not printed. */
internal class PushRegistration(val userId: String, val installationId: String, val token: String)
