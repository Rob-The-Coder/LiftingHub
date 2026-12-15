package com.liftinghub.ui.update

import android.content.Context
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** The cache directory the pending release's APK streams into, and its one file name. */
private const val UPDATES_DIRECTORY = "updates"
private const val DOWNLOAD_FILE_NAME = "liftinghub-dev.apk"

/** The chunk the digest and the file are fed together. */
private const val BUFFER_SIZE = 8 * 1024

/**
 * Where the pending release's download stands: nothing started, bytes arriving with the count
 * written against the asset's size, a verified file ready to install, or the reason it failed.
 */
sealed interface DownloadState {
    data object Idle : DownloadState

    data class Running(val written: Long, val total: Long) : DownloadState

    data class Ready(val file: File) : DownloadState

    data class Failed(val reason: DownloadFailure) : DownloadState
}

/**
 * Why a download failed: a length or digest mismatch against the release's asset — the file was
 * deleted — or every other failure (a request, status or file write) that maps to the same state.
 */
enum class DownloadFailure {
    Mismatch,
    Other,
}

/**
 * Streams [input] into [file] while feeding a SHA-256 as the bytes arrive and reporting the running
 * count through [onProgress]. On completion the written length is compared with [expectedSize] and
 * the digest with [expectedSha256] ignoring case, when the release names one; any mismatch deletes
 * the file so it never reaches [DownloadState.Ready]. Cooperative cancellation checks the
 * coroutine's liveness on every chunk and deletes the partial file before rethrowing. Pure apart
 * from its file and stream, so a JVM test drives known bytes, a truncated stream and a wrong
 * digest without a socket.
 */
internal suspend fun streamToFile(
    input: InputStream,
    file: File,
    expectedSize: Long,
    expectedSha256: String,
    onProgress: (Long) -> Unit = {},
): DownloadState {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(BUFFER_SIZE)
    var written = 0L
    return try {
        file.outputStream().use { output ->
            while (true) {
                currentCoroutineContext().ensureActive()
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
                output.write(buffer, 0, read)
                written += read
                currentCoroutineContext().ensureActive()
                onProgress(written)
            }
            output.flush()
        }
        val computed = digest.digest().joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }
        val lengthMatches = written == expectedSize
        val digestMatches = expectedSha256.isEmpty() || computed.equals(expectedSha256, ignoreCase = true)
        if (!lengthMatches || !digestMatches) {
            file.delete()
            return DownloadState.Failed(DownloadFailure.Mismatch)
        }
        DownloadState.Ready(file)
    } catch (error: CancellationException) {
        file.delete()
        throw error
    } catch (_: Exception) {
        file.delete()
        DownloadState.Failed(DownloadFailure.Other)
    }
}

/**
 * The pending release's APK, fetched the way [fetchReleases] fetches the feed: an
 * [HttpURLConnection] to [Release.assetUrl] with the same named `User-Agent` and short timeouts on
 * [Dispatchers.IO], the status read before the body (a non-200 fails), the payload streamed into
 * `cacheDir/updates/liftinghub-dev.apk` after clearing that directory, and every failure mapped to
 * a [DownloadState] rather than thrown. Progress is reported against [Release.assetSize] as it
 * arrives; the finished file is verified by length and digest before it becomes
 * [DownloadState.Ready].
 */
suspend fun downloadUpdate(
    context: Context,
    release: Release,
    onProgress: (DownloadState.Running) -> Unit = {},
): DownloadState = withContext(Dispatchers.IO) {
    val directory = File(context.cacheDir, UPDATES_DIRECTORY)
    val file = File(directory, DOWNLOAD_FILE_NAME)
    var connection: HttpURLConnection? = null
    try {
        // A half file from an earlier attempt never survives into this one.
        directory.deleteRecursively()
        if (!directory.mkdirs() && !directory.isDirectory) {
            return@withContext DownloadState.Failed(DownloadFailure.Other)
        }
        if (release.assetUrl.isEmpty()) return@withContext DownloadState.Failed(DownloadFailure.Other)
        connection = URL(release.assetUrl).openConnection() as HttpURLConnection
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.setRequestProperty("User-Agent", USER_AGENT)
        val status = connection.responseCode
        if (status != HttpURLConnection.HTTP_OK) {
            return@withContext DownloadState.Failed(DownloadFailure.Other)
        }
        onProgress(DownloadState.Running(0L, release.assetSize))
        connection.inputStream.use { input ->
            streamToFile(
                input = input,
                file = file,
                expectedSize = release.assetSize,
                expectedSha256 = release.assetSha256,
                onProgress = { written ->
                    onProgress(DownloadState.Running(written, release.assetSize))
                },
            )
        }
    } catch (error: CancellationException) {
        file.delete()
        throw error
    } catch (_: Exception) {
        file.delete()
        DownloadState.Failed(DownloadFailure.Other)
    } finally {
        connection?.disconnect()
    }
}
