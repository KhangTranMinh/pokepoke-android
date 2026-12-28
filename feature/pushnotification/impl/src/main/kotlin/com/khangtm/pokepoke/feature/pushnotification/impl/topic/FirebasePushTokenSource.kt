package com.khangtm.pokepoke.feature.pushnotification.impl.topic

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.khangtm.pokepoke.feature.pushnotification.api.PushTokenSource
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** Null when Firebase is not initialized (tests) or cannot give a token now. */
internal class FirebasePushTokenSource(private val context: Context) : PushTokenSource {
    override suspend fun current(): String? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return suspendCancellableCoroutine { continuation ->
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                continuation.resume(if (task.isSuccessful) task.result else null)
            }
        }
    }
}
