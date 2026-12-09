package com.liftinghub.ui

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The creator's GitHub avatar, in its id-based form so no username redirect is in play, at 120px
 * because the circle is 60dp and 120 covers two densities.
 */
private const val CREATOR_AVATAR_URL = "https://avatars.githubusercontent.com/u/69402496?s=120"

/** Short explicit socket limits: a fetch that cannot complete leaves the monogram, never a wait. */
private const val CONNECT_TIMEOUT_MS = 3_000
private const val READ_TIMEOUT_MS = 3_000

/**
 * The process-lifetime cache: one successful decode serves every visit after the first. A failure
 * caches nothing, so a later visit retries once connectivity returns.
 */
private var cachedAvatar: ImageBitmap? = null

/**
 * The creator's avatar, fetched with the framework alone and held in memory for the process;
 * nothing is written to disk. The screen hoists the result the way it hoists `versionName`, so a
 * preview or test pins the state and the row draws its monogram when this returns null — in
 * flight, offline, a 404 or a bad decode — instead of showing a hole.
 */
@Composable
fun rememberCreatorAvatar(): ImageBitmap? {
    var avatar by remember { mutableStateOf(cachedAvatar) }
    LaunchedEffect(Unit) {
        if (avatar == null) {
            val fetched = fetchCreatorAvatar()
            if (fetched != null) {
                cachedAvatar = fetched
                avatar = fetched
            }
        }
    }
    return avatar
}

/**
 * One request, one decode: [BitmapFactory.decodeStream] over an [HttpURLConnection] stream on
 * [Dispatchers.IO], with the stream and the connection closed again. Every failure returns null
 * rather than throwing, so a sandboxed gate or an offline phone never waits on a dead socket.
 */
private suspend fun fetchCreatorAvatar(): ImageBitmap? = withContext(Dispatchers.IO) {
    var connection: HttpURLConnection? = null
    try {
        connection = URL(CREATOR_AVATAR_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.inputStream.use { stream ->
            BitmapFactory.decodeStream(stream)?.asImageBitmap()
        }
    } catch (_: IOException) {
        null
    } finally {
        connection?.disconnect()
    }
}
