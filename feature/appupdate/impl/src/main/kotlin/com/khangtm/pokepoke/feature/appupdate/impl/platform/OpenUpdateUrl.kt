package com.khangtm.pokepoke.feature.appupdate.impl.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Opens the store page: the Play Store app for a Play link, otherwise a browser. Does nothing if neither exists. */
internal fun openUpdateUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        // The screen stays as it is, with its message.
    }
}
