package com.liftinghub.ui.update

import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Pins the downloader's pure half: the bytes streamed to a file with their SHA-256 fed as they
 * arrive, the length and digest verification that decides Ready, and the deletion every mismatch,
 * stream failure and cancellation leaves behind. No test opens a socket.
 */
class UpdateDownloaderTest {

    @get:Rule
    val temp = TemporaryFolder()

    /** The known payload every case streams to disk. */
    private val bytes = "the pending release's apk bytes".toByteArray()

    /** The payload's SHA-256 as lowercase hex, computed independently of the downloader. */
    private fun sha256(data: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }

    @Test
    fun `known bytes with their digest verify to Ready`() = runBlocking {
        val file = File(temp.root, "liftinghub-dev.apk")
        val progress = mutableListOf<Long>()

        val state = streamToFile(
            input = ByteArrayInputStream(bytes),
            file = file,
            expectedSize = bytes.size.toLong(),
            expectedSha256 = sha256(bytes),
            onProgress = { progress += it },
        )

        assertEquals(DownloadState.Ready(file), state)
        assertTrue("the verified file stays on disk", file.isFile)
        assertArrayEquals("the bytes landed intact", bytes, file.readBytes())
        assertEquals("progress counts the bytes as they arrive", bytes.size.toLong(), progress.last())
    }

    @Test
    fun `a truncated stream fails and leaves no file`() = runBlocking {
        val file = File(temp.root, "liftinghub-dev.apk")

        val state = streamToFile(
            input = ByteArrayInputStream(bytes),
            file = file,
            expectedSize = bytes.size.toLong() + 10,
            expectedSha256 = sha256(bytes),
        )

        assertEquals(DownloadState.Failed(DownloadFailure.Mismatch), state)
        assertFalse("no truncated file reaches Ready or the disk", file.exists())
    }

    @Test
    fun `a wrong digest fails and leaves no file`() = runBlocking {
        val file = File(temp.root, "liftinghub-dev.apk")

        val state = streamToFile(
            input = ByteArrayInputStream(bytes),
            file = file,
            expectedSize = bytes.size.toLong(),
            expectedSha256 = "0".repeat(64),
        )

        assertEquals(DownloadState.Failed(DownloadFailure.Mismatch), state)
        assertFalse("a mismatched file is deleted", file.exists())
    }

    @Test
    fun `a digest-less payload verifies by length alone`() = runBlocking {
        val file = File(temp.root, "liftinghub-dev.apk")

        val state = streamToFile(
            input = ByteArrayInputStream(bytes),
            file = file,
            expectedSize = bytes.size.toLong(),
            expectedSha256 = "",
        )

        assertEquals(DownloadState.Ready(file), state)
        assertTrue(file.isFile)
    }

    @Test
    fun `a stream failure is the generic failure and leaves no file`() = runBlocking {
        val file = File(temp.root, "liftinghub-dev.apk")
        val broken = object : InputStream() {
            override fun read(): Int = throw IOException("connection reset")
        }

        val state = streamToFile(
            input = broken,
            file = file,
            expectedSize = bytes.size.toLong(),
            expectedSha256 = sha256(bytes),
        )

        assertEquals(DownloadState.Failed(DownloadFailure.Other), state)
        assertFalse("a failed stream leaves no file", file.exists())
    }

    @Test
    fun `a cancelled stream deletes its partial file`() = runBlocking {
        val file = File(temp.root, "liftinghub-dev.apk")
        val large = ByteArray(64 * 1024) { it.toByte() }
        val job = launch {
            streamToFile(
                input = ByteArrayInputStream(large),
                file = file,
                expectedSize = large.size.toLong(),
                expectedSha256 = "",
                onProgress = { cancel() },
            )
        }
        job.join()

        assertTrue("the job was cancelled mid-stream", job.isCancelled)
        assertFalse("cancellation deletes the partial file", file.exists())
    }
}
