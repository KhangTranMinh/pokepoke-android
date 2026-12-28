package com.khangtm.pokepoke.feature.inappmessage.impl.domain.model

/** A message that can be shown now; [hasImage] is false without one, or when it could not be loaded in time. */
internal data class PreparedInAppMessage(val message: InAppMessage, val hasImage: Boolean)
