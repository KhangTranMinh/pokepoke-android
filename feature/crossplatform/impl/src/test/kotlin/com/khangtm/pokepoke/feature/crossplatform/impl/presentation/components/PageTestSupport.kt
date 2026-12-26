package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostResponse

/** The page loads pictures from the internet: every one fails at once, so tests and screenshots do not depend on it. */
@OptIn(DelicateCoilApi::class)
internal fun blockImages() {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val failing = Interceptor { chain -> ErrorResult(null, chain.request, IllegalStateException("offline")) }
    SingletonImageLoader.setUnsafe(ImageLoader.Builder(context).components { add(failing) }.build())
}

/** A sample of backend `docs/api.md` §18 from `src/test/resources`. */
internal fun sample(name: String): String =
    checkNotNull(RecordingHostApi::class.java.classLoader?.getResource(name)) { "No sample $name" }.readText()

/** Answers the reads of the page with the samples of the backend. */
internal class RecordingHostApi : HostApi {
    val requests = mutableListOf<String>()

    override suspend fun send(method: String, path: String, body: String?): HostResponse {
        requests += "$method $path"
        return HostResponse(200, sample(if (path == "v1/rewards") "backend_rewards.json" else "backend_cart.json"))
    }
}
