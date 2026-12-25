package com.khangtm.pokepoke.feature.appupdate.impl.data.local

import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.AppConfig
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory data source shared by the repository and the `426` interceptor. It depends on nothing, so the
 * interceptor can live inside the `OkHttpClient` without a dependency cycle. Not persisted: a new process asks again.
 */
@Singleton
internal class AppUpdateMemory @Inject constructor() {
    val config = MutableStateFlow<AppConfig?>(null)
    val rejection = MutableStateFlow<UpdateRejection?>(null)
}
