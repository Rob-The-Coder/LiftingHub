package com.liftinghub.ui.update

import android.content.Context
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The installed build's facts for the pre-release rule: the APK's digest and its install time. */
data class InstalledBuild(val sha256: String?, val updatedAt: Long)

/** The process's one digest read, failed or not: a local file does not fail transiently. */
private var digestRead = false
private var cachedDigest: String? = null

/**
 * The installed build, read the way `appVersionName` reads the version: one package-manager read
 * gives the install time, and `applicationInfo.sourceDir` is hashed to SHA-256 at most once per
 * process on [Dispatchers.IO]. A sourceDir that cannot be read leaves [InstalledBuild.sha256] null
 * and is not retried, so the timestamp rule answers instead. Nothing is written anywhere.
 */
suspend fun installedBuild(context: Context): InstalledBuild = withContext(Dispatchers.IO) {
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val sourceDir = packageInfo.applicationInfo?.sourceDir
    InstalledBuild(
        sha256 = sourceDir?.let { installedDigest(it) },
        updatedAt = packageInfo.lastUpdateTime,
    )
}

/** The process's one digest answer for [sourceDir], read on the first call and remembered since. */
private fun installedDigest(sourceDir: String): String? {
    if (!digestRead) {
        cachedDigest = sha256Of(sourceDir)
        digestRead = true
    }
    return cachedDigest
}

/** The file's SHA-256 as lowercase hex, or null when it cannot be opened or hashed. */
private fun sha256Of(sourceDir: String): String? =
    try {
        val digest = MessageDigest.getInstance("SHA-256")
        File(sourceDir).inputStream().use { stream ->
            val buffer = ByteArray(8 * 1024)
            while (true) {
                val read = stream.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    } catch (_: NoSuchAlgorithmException) {
        null
    }
