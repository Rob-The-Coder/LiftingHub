package com.liftinghub.ui.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Hands [file] to the system installer through one [PackageInstaller] session: the app's leftover
 * sessions are abandoned first, a full-install session is opened for this package with the file's
 * size, the bytes are copied to `base.apk` and fsynced, and the session commits toward
 * [UpdateInstallReceiver] with a mutable broadcast [PendingIntent] (the installer fills in its
 * status extras). The calls the platform gates above the app's minimum are version-guarded. Runs
 * on [Dispatchers.IO]; a session that throws returns false so the shell records the install
 * failure instead of crashing.
 */
suspend fun installUpdate(context: Context, file: File): Boolean = withContext(Dispatchers.IO) {
    var installer: PackageInstaller? = null
    var sessionId = -1
    fun abandon() {
        val current = installer ?: return
        if (sessionId >= 0) runCatching { current.abandonSession(sessionId) }
    }
    try {
        val packageInstaller = context.packageManager.packageInstaller
        installer = packageInstaller
        packageInstaller.mySessions.forEach { session ->
            runCatching { packageInstaller.abandonSession(session.sessionId) }
        }
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(file.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }
        sessionId = packageInstaller.createSession(params)
        packageInstaller.openSession(sessionId).use { session ->
            file.inputStream().use { input ->
                session.openWrite("base.apk", 0, file.length()).use { output ->
                    input.copyTo(output)
                    session.fsync(output)
                }
            }
            // FLAG_MUTABLE: the installer fills in the status extras. Below S the flag does not
            // exist and the PendingIntent is mutable by default.
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val callback = PendingIntent.getBroadcast(
                context,
                sessionId,
                // The manifest's entry resolves in the app's root package; target that subclass
                // so the installer's status broadcast reaches the declared receiver.
                Intent(context, com.liftinghub.update.UpdateInstallReceiver::class.java),
                flags,
            )
            session.commit(callback.intentSender)
        }
        true
    } catch (error: CancellationException) {
        abandon()
        throw error
    } catch (_: Exception) {
        abandon()
        false
    }
}
