package com.khangtm.pokepoke.core.deeplink

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri

/** Intents that open the app on a deeplink; [context] is the application context. */
fun DeepLinkIntentFactory(context: Context): DeepLinkIntentFactory = DeepLinkIntentFactoryImpl(context)

internal class DeepLinkIntentFactoryImpl(private val context: Context) : DeepLinkIntentFactory {

    override fun pendingIntent(uri: String, requestCode: Int, extras: Map<String, String>): PendingIntent {
        val intent = (context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent().setPackage(context.packageName))
            .apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse(uri)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                extras.forEach { (name, value) -> putExtra(name, value) }
            }
        return PendingIntent.getActivity(context, requestCode, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}
