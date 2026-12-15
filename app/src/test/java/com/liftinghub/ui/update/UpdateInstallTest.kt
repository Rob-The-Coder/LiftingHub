package com.liftinghub.ui.update

import android.content.Intent
import android.content.pm.PackageInstaller
import com.liftinghub.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Pins the installer's status mapping: each failure status has its own sentence, every other
 * status falls to the generic default, and the incompatible sentence names the signing difference
 * a locally built APK over a CI build produces. No notification and no device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UpdateInstallTest {

    private val context = RuntimeEnvironment.getApplication()

    @Test
    fun `a session failure status maps to its own sentence`() {
        val expected = mapOf(
            PackageInstaller.STATUS_FAILURE_ABORTED to R.string.updates_detail_install_aborted,
            PackageInstaller.STATUS_FAILURE_BLOCKED to R.string.updates_detail_install_blocked,
            PackageInstaller.STATUS_FAILURE_CONFLICT to R.string.updates_detail_install_conflict,
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE to R.string.updates_detail_install_incompatible,
            PackageInstaller.STATUS_FAILURE_INVALID to R.string.updates_detail_install_invalid,
            PackageInstaller.STATUS_FAILURE_STORAGE to R.string.updates_detail_install_storage,
        )
        expected.forEach { (status, sentence) ->
            assertEquals(sentence, installFailure(status).message)
        }
        assertEquals(
            "the generic failure status is the default sentence",
            R.string.updates_detail_install_failed,
            installFailure(PackageInstaller.STATUS_FAILURE).message,
        )
        assertEquals(
            "an unknown failure status is the generic default",
            R.string.updates_detail_install_failed,
            installFailure(999).message,
        )

        val sentences = InstallFailure.entries.map { context.getString(it.message) }
        assertEquals("every failure status has its own sentence", sentences.size, sentences.toSet().size)
        assertTrue(
            "the incompatible sentence explains the differently-signed build",
            context.getString(InstallFailure.Incompatible.message).contains("signed differently"),
        )
    }

    @Test
    fun `the receiver records success and failure reports in memory`() {
        val receiver = UpdateInstallReceiver()
        InstallReports.clear()

        receiver.onReceive(
            context,
            Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_INCOMPATIBLE),
        )
        assertEquals(InstallReport.Failed(InstallFailure.Incompatible), InstallReports.report)

        receiver.onReceive(
            context,
            Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_SUCCESS),
        )
        assertEquals(InstallReport.Success, InstallReports.report)
        InstallReports.clear()
    }
}
