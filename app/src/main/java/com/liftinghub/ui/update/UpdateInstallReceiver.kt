package com.liftinghub.ui.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.IntentCompat
import com.liftinghub.R

/**
 * The system installer's failure mapped from its [PackageInstaller] status to the sentence the
 * page prints. The incompatible sentence names the signing difference a locally built APK over a
 * CI build produces.
 */
enum class InstallFailure(@StringRes val message: Int) {
    Aborted(R.string.updates_detail_install_aborted),
    Blocked(R.string.updates_detail_install_blocked),
    Conflict(R.string.updates_detail_install_conflict),
    Incompatible(R.string.updates_detail_install_incompatible),
    Invalid(R.string.updates_detail_install_invalid),
    Storage(R.string.updates_detail_install_storage),
    Other(R.string.updates_detail_install_failed),
}

/** The failure an installer status maps to; every unknown failure is the generic default. */
fun installFailure(status: Int): InstallFailure = when (status) {
    PackageInstaller.STATUS_FAILURE_ABORTED -> InstallFailure.Aborted
    PackageInstaller.STATUS_FAILURE_BLOCKED -> InstallFailure.Blocked
    PackageInstaller.STATUS_FAILURE_CONFLICT -> InstallFailure.Conflict
    PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> InstallFailure.Incompatible
    PackageInstaller.STATUS_FAILURE_INVALID -> InstallFailure.Invalid
    PackageInstaller.STATUS_FAILURE_STORAGE -> InstallFailure.Storage
    else -> InstallFailure.Other
}

/** What the installer reported back to the app: success or the failure the page explains. */
sealed interface InstallReport {
    data object Success : InstallReport

    data class Failed(val failure: InstallFailure) : InstallReport
}

/**
 * The process-lifetime install report the shell observes: the receiver writes it and the shell
 * reads it as Compose state. Nothing is persisted and the page renders no "done" — installing
 * over the running app restarts it, so only failures are reliably seen.
 */
object InstallReports {
    var report by mutableStateOf<InstallReport?>(null)
        private set

    fun record(value: InstallReport) {
        report = value
    }

    fun clear() {
        report = null
    }
}

/**
 * The install session's status receiver, declared non-exported in the manifest. A user-action
 * status relays the system's confirmation intent (the only prompt on API 26-30, where the session
 * cannot waive it), success records success, and every failure records its mapped sentence.
 * Nothing is persisted and no notification is posted.
 */
open class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
                    ?: return
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(confirm)
            }

            PackageInstaller.STATUS_SUCCESS -> InstallReports.record(InstallReport.Success)

            else -> InstallReports.record(InstallReport.Failed(installFailure(status)))
        }
    }
}
