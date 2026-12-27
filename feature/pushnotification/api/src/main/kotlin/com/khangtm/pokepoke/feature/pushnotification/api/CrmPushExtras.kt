package com.khangtm.pokepoke.feature.pushnotification.api

/** Extras of the intent a tap on a CRM push sends (`push_opened`, backend `docs/api.md` §21.4). */
const val EXTRA_CRM_MESSAGE_ID = "com.khangtm.pokepoke.extra.CRM_MESSAGE_ID"

/** Who was signed in when the push arrived: the event is only recorded for the same user. */
const val EXTRA_CRM_USER_ID = "com.khangtm.pokepoke.extra.CRM_USER_ID"
