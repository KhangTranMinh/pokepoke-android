package com.khangtm.pokepoke.core.common.android

import android.content.Context
import com.khangtm.pokepoke.core.common.AppInfo
import com.khangtm.pokepoke.core.common.AppVersion

/** The [AppInfo] of the installed app; [context] is the application context. */
fun AppInfo(context: Context): AppInfo = AppInfoImpl(context)

internal class AppInfoImpl(private val context: Context) : AppInfo {
    override val version: AppVersion by lazy {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        AppVersion(name = info.versionName.orEmpty(), code = info.longVersionCode)
    }
}
