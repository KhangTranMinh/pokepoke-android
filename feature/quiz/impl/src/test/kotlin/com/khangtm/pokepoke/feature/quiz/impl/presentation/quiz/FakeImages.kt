package com.khangtm.pokepoke.feature.quiz.impl.presentation.quiz

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import coil3.request.SuccessResult
import coil3.decode.DataSource
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers

/**
 * Stands in for the network of Coil: the silhouette is a black creature drawn here, the artwork the same one in colour.
 * [requested] lists the URLs asked for, [failing] ones end in an error, [held] ones wait.
 */
@OptIn(DelicateCoilApi::class)
internal class FakeImages {

    val requested = CopyOnWriteArrayList<String>()
    val failing = mutableSetOf<String>()
    val held = mutableMapOf<String, CompletableDeferred<Unit>>()

    fun install() {
        val interceptor = Interceptor { chain ->
            val url = chain.request.data as String
            requested += url
            held[url]?.await()
            if (url in failing) {
                ErrorResult(null, chain.request, IllegalStateException("no image"))
            } else {
                val color = if ("/quiz/" in url) Color.BLACK else Color.rgb(245, 196, 40)
                SuccessResult(creature(color).asImage(), chain.request, DataSource.MEMORY)
            }
        }
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(ApplicationProvider.getApplicationContext<android.content.Context>())
                .components { add(interceptor) }
                .coroutineContext(Dispatchers.Unconfined)
                .build(),
        )
    }

    private fun creature(color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawOval(40f, 75f, 160f, 185f, paint)
        // Two horns and a tail, so it is nobody's character.
        val spikes = Path().apply {
            moveTo(55f, 100f)
            lineTo(40f, 15f)
            lineTo(100f, 80f)
            lineTo(160f, 15f)
            lineTo(145f, 100f)
            close()
            moveTo(150f, 130f)
            lineTo(195f, 95f)
            lineTo(155f, 165f)
            close()
        }
        canvas.drawPath(spikes, paint)
        return bitmap
    }
}
