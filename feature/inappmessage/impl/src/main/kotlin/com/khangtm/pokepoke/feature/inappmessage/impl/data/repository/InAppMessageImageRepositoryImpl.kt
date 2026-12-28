package com.khangtm.pokepoke.feature.inappmessage.impl.data.repository

import android.content.Context
import coil3.SingletonImageLoader
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageImageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Through the app's image loader, whose cache then gives it to the screen. */
internal class InAppMessageImageRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : InAppMessageImageRepository {
    override suspend fun load(url: String): DataResult<Unit> = dataResultOf({ DataError.Unexpected(it) }) {
        val result = SingletonImageLoader.get(context).execute(ImageRequest.Builder(context).data(url).build())
        if (result is ErrorResult) throw result.throwable
    }
}
