package com.liftinghub.ui.update

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.format.DateTimeParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** The feed the Updates screen reads: every published release, in the order GitHub answers. */
private const val RELEASES_URL =
    "https://api.github.com/repos/Rob-The-Coder/LiftingHub/releases?per_page=50"

/** The API refuses a request with no agent, so one is named explicitly. */
internal const val USER_AGENT = "LiftingHub"

/** Short explicit socket limits: a fetch that cannot complete reports its failure, never a wait. */
internal const val CONNECT_TIMEOUT_MS = 3_000
internal const val READ_TIMEOUT_MS = 3_000

/**
 * One published release as the list renders it: the tag without its one leading `v`, the notes
 * body, when it was published in epoch millis (null when the payload's date does not parse),
 * whether GitHub marks it as a pre-release, the release page's URL, empty when the payload does
 * not name one, the release's `name` (empty when absent), and the first asset's name, size, bare
 * SHA-256 digest, when it was last updated and its download URL — empty, 0 or null when the
 * release carries no asset.
 */
data class Release(
    val version: String,
    val body: String,
    val publishedAt: Long?,
    val prerelease: Boolean,
    val htmlUrl: String,
    val name: String = "",
    val assetName: String = "",
    val assetSize: Long = 0L,
    val assetSha256: String = "",
    val assetUpdatedAt: Long? = null,
    val assetUrl: String = "",
)

/**
 * What the shell knows about the installed build: nothing yet, a request in flight, or one settled
 * answer. A failure keeps the last loaded releases; only the sentence changes.
 */
sealed interface UpdateState {
    /** No check has run since the process started. */
    data object Idle : UpdateState

    /** A request is in flight, so the status row is not a target while it runs. */
    data object Checking : UpdateState

    /** The newest release is not newer than the installed build. */
    data object UpToDate : UpdateState

    /**
     * A release newer than the installed build waits, with the [label] it is announced by and
     * whether it is a pre-release.
     */
    data class Available(val label: String, val prerelease: Boolean = false) : UpdateState

    /** The call, its status code or its payload failed. */
    data object Failed : UpdateState
}

/**
 * One payload's answer: the releases it lists in payload order, or the failure every bad answer
 * maps to. Nothing here throws, so a caller renders a state either way.
 */
sealed interface FeedResult {
    data class Loaded(val releases: List<Release>) : FeedResult

    data object Failed : FeedResult
}

/**
 * The stamp a settled answer leaves: a loaded payload records [now] as the last successful check,
 * and a failure yields nothing so the stored stamp is left alone. Pure, so a test pins it beside
 * [parse] without a socket.
 */
fun lastCheckStamp(result: FeedResult, now: Long): Long? = when (result) {
    is FeedResult.Loaded -> now
    FeedResult.Failed -> null
}

/**
 * The payload as the list shows it: drafts always dropped, pre-releases dropped unless
 * [includePrereleases], and a non-200 status or a payload that does not parse landing in
 * [FeedResult.Failed]. Pure, so a test pins it without a socket.
 */
fun parse(status: Int, body: String?, includePrereleases: Boolean): FeedResult {
    if (status != HttpURLConnection.HTTP_OK || body == null) return FeedResult.Failed
    return try {
        val payload = JSONArray(body)
        val releases = buildList {
            for (index in 0 until payload.length()) {
                val entry = payload.getJSONObject(index)
                if (entry.optBoolean("draft", false)) continue
                val prerelease = entry.optBoolean("prerelease", false)
                if (prerelease && !includePrereleases) continue
                val tag = text(entry, "tag_name")
                if (tag.isEmpty()) continue
                val asset = entry.optJSONArray("assets")?.optJSONObject(0)
                add(
                    Release(
                        version = tag.removePrefix("v"),
                        body = text(entry, "body"),
                        publishedAt = instant(text(entry, "published_at")),
                        prerelease = prerelease,
                        htmlUrl = text(entry, "html_url"),
                        name = text(entry, "name"),
                        assetName = asset?.let { text(it, "name") }.orEmpty(),
                        assetSize = asset?.optLong("size") ?: 0L,
                        assetSha256 = asset?.let { text(it, "digest") }.orEmpty()
                            .removePrefix("sha256:"),
                        assetUpdatedAt = asset?.let { instant(text(it, "updated_at")) },
                        assetUrl = asset?.let { text(it, "browser_download_url") }.orEmpty(),
                    ),
                )
            }
        }
        FeedResult.Loaded(releases)
    } catch (_: JSONException) {
        FeedResult.Failed
    }
}

/**
 * Whether [candidate] is a newer version than [installed], by number only: one leading `v` and
 * everything from a `+` on are dropped, every dot-separated part is compared as an integer, a
 * missing part counts as 0, and a tag that does not parse is never newer.
 */
fun isNewer(candidate: String, installed: String): Boolean {
    val newer = versionParts(candidate) ?: return false
    val current = versionParts(installed) ?: return false
    for (index in 0 until maxOf(newer.size, current.size)) {
        val left = newer.getOrElse(index) { 0 }
        val right = current.getOrElse(index) { 0 }
        if (left != right) return left > right
    }
    return false
}

/**
 * Whether the pre-release [release] is newer than the installed build. The digest rule answers
 * when the release's asset carries a SHA-256 and [installedSha256] is known: different bytes are
 * newer, equal bytes are up to date. When either digest is unavailable the timestamp rule answers,
 * with the asset's [Release.assetUpdatedAt] strictly later than [installedUpdatedAt]; a release
 * with no asset, or a fallback with no timestamp to compare, is never newer. The UI never says
 * which rule answered.
 */
fun isPrereleaseNewer(
    release: Release,
    installedSha256: String?,
    installedUpdatedAt: Long?,
): Boolean {
    if (!release.hasAsset()) return false
    if (release.assetSha256.isNotEmpty() && !installedSha256.isNullOrEmpty()) {
        // The digest rule: the published APK's bytes differ from the installed APK's.
        return !release.assetSha256.equals(installedSha256, ignoreCase = true)
    }
    // The timestamp rule: the asset was updated strictly after the installed build.
    val assetUpdatedAt = release.assetUpdatedAt ?: return false
    val installedAt = installedUpdatedAt ?: return false
    return assetUpdatedAt > installedAt
}

/** Whether the release carried an asset at all, rather than the empty/0/null defaults. */
private fun Release.hasAsset(): Boolean =
    assetName.isNotEmpty() || assetUrl.isNotEmpty() || assetSize != 0L ||
        assetSha256.isNotEmpty() || assetUpdatedAt != null

/** [tag]'s numeric parts, or null when one of them is not an integer. */
private fun versionParts(tag: String): List<Int>? {
    val parts = tag.removePrefix("v").substringBefore('+').split('.')
    return parts.map { it.toIntOrNull() ?: return null }
}

/**
 * One request on [Dispatchers.IO], the way the creator avatar fetches: a `User-Agent` the API
 * demands, short explicit limits, the status read before the body, the stream and the connection
 * closed again, and every failure mapped to [FeedResult.Failed] rather than thrown.
 */
suspend fun fetchReleases(includePrereleases: Boolean): FeedResult = withContext(Dispatchers.IO) {
    var connection: HttpURLConnection? = null
    try {
        connection = URL(RELEASES_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.setRequestProperty("User-Agent", USER_AGENT)
        val status = connection.responseCode
        val body = if (status == HttpURLConnection.HTTP_OK) {
            connection.inputStream.use { stream -> stream.readBytes().decodeToString() }
        } else {
            null
        }
        parse(status, body, includePrereleases)
    } catch (_: IOException) {
        FeedResult.Failed
    } finally {
        connection?.disconnect()
    }
}

/** A payload string, with a JSON null reading as empty rather than as the text "null". */
private fun text(entry: JSONObject, key: String): String =
    if (entry.isNull(key)) "" else entry.optString(key)

/** The payload's ISO-8601 instant in epoch millis, or null when it does not name one. */
private fun instant(value: String): Long? =
    try {
        Instant.parse(value).toEpochMilli()
    } catch (_: DateTimeParseException) {
        null
    }
