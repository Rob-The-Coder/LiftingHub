package com.liftinghub.ui

import android.content.Context

/**
 * The app's version name from the package manager: `buildConfig` is off, and a hardcoded number
 * would go stale. A missing version is null, so a caller can leave its own line alone.
 */
fun appVersionName(context: Context): String? {
    @Suppress("DEPRECATION")
    return context.packageManager.getPackageInfo(context.packageName, 0).versionName
}
