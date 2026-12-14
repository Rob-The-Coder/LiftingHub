package com.liftinghub.ui.update

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pins the feed's pure half: the payload as the list shows it, the failures every bad answer maps
 * to, the release page's URL, the stamp a settled answer leaves, and the numeric newer-than rule.
 * Robolectric supplies the real `org.json`; no test opens a socket.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UpdateFeedTest {

    /** One draft, one stable release and one pre-release, in the order GitHub answers. */
    private val payload = """
        [
          {
            "tag_name": "v0.4.0",
            "body": "Unfinished",
            "published_at": "2026-12-05T10:00:00Z",
            "html_url": "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.4.0",
            "draft": true,
            "prerelease": false
          },
          {
            "tag_name": "v0.2.0",
            "body": "Fixed the bar",
            "published_at": "2026-12-03T10:00:00Z",
            "html_url": "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.2.0",
            "draft": false,
            "prerelease": false
          },
          {
            "tag_name": "v0.3.0-rc1",
            "body": "Cuts a nightly",
            "published_at": "2026-12-10T10:00:00Z",
            "html_url": "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.3.0-rc1",
            "draft": false,
            "prerelease": true
          }
        ]
    """.trimIndent()

    @Test
    fun `a payload parses its releases and drops the drafts`() {
        val stable = Release(
            version = "0.2.0",
            body = "Fixed the bar",
            publishedAt = Instant.parse("2026-12-03T10:00:00Z").toEpochMilli(),
            prerelease = false,
            htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.2.0",
        )

        assertEquals(
            "the stable release parses and both the draft and the pre-release stay out",
            FeedResult.Loaded(listOf(stable)),
            parse(200, payload, includePrereleases = false),
        )
        assertEquals(
            "the dev-builds switch lets the pre-release through and still drops the draft",
            FeedResult.Loaded(
                listOf(
                    stable,
                    Release(
                        version = "0.3.0-rc1",
                        body = "Cuts a nightly",
                        publishedAt = Instant.parse("2026-12-10T10:00:00Z").toEpochMilli(),
                        prerelease = true,
                        htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.3.0-rc1",
                    ),
                ),
            ),
            parse(200, payload, includePrereleases = true),
        )
    }

    @Test
    fun `a release reads its html_url and a missing or null one reads empty`() {
        val payload = """
            [
              {
                "tag_name": "v0.2.0",
                "published_at": "2026-12-03T10:00:00Z",
                "html_url": "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.2.0"
              },
              {
                "tag_name": "v0.1.0",
                "html_url": null
              },
              {
                "tag_name": "v0.0.9"
              }
            ]
        """.trimIndent()

        val loaded = parse(200, payload, includePrereleases = false) as FeedResult.Loaded

        assertEquals(
            "the release page's URL parses through the text convention",
            "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/v0.2.0",
            loaded.releases[0].htmlUrl,
        )
        assertEquals("a JSON null URL reads empty", "", loaded.releases[1].htmlUrl)
        assertEquals("a missing URL reads empty", "", loaded.releases[2].htmlUrl)
    }

    @Test
    fun `a loaded answer stamps the settle moment and a failure stamps nothing`() {
        val now = Instant.parse("2026-12-14T09:30:00Z").toEpochMilli()

        assertEquals(
            "a loaded answer records the moment the check settled",
            now,
            lastCheckStamp(FeedResult.Loaded(emptyList()), now),
        )
        assertNull(
            "a failed answer leaves the stored stamp alone",
            lastCheckStamp(FeedResult.Failed, now),
        )
    }

    @Test
    fun `an empty payload parses empty`() {
        assertEquals(
            FeedResult.Loaded(emptyList()),
            parse(200, "[]", includePrereleases = false),
        )
    }

    @Test
    fun `a broken payload fails`() {
        assertEquals(
            FeedResult.Failed,
            parse(200, "{not a release list", includePrereleases = false),
        )
    }

    @Test
    fun `a 403 fails`() {
        assertEquals(
            FeedResult.Failed,
            parse(403, payload, includePrereleases = false),
        )
    }

    @Test
    fun `0_10_0 beats 0_9_0`() {
        assertTrue(isNewer("0.10.0", "0.9.0"))
    }

    @Test
    fun `v1_2_3 equals 1_2_3`() {
        assertFalse(isNewer("v1.2.3", "1.2.3"))
    }

    @Test
    fun `nightly is not newer`() {
        assertFalse(isNewer("nightly", "0.1.0"))
    }

    @Test
    fun `a dev payload parses its release name and first asset`() {
        val payload = """
            [
              {
                "tag_name": "dev-latest",
                "name": "Dev build",
                "body": "Rolling dev build",
                "published_at": "2026-12-02T10:00:00Z",
                "html_url": "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/dev-latest",
                "draft": false,
                "prerelease": true,
                "assets": [
                  {
                    "name": "liftinghub-dev.apk",
                    "size": 13550413,
                    "digest": "sha256:e8be84c",
                    "updated_at": "2026-12-14T15:42:00Z",
                    "browser_download_url": "https://github.com/Rob-The-Coder/LiftingHub/releases/download/dev-latest/liftinghub-dev.apk"
                  }
                ]
              }
            ]
        """.trimIndent()

        val loaded = parse(200, payload, includePrereleases = true) as FeedResult.Loaded

        assertEquals(
            "the release name and its first asset parse onto the release",
            Release(
                version = "dev-latest",
                body = "Rolling dev build",
                publishedAt = Instant.parse("2026-12-02T10:00:00Z").toEpochMilli(),
                prerelease = true,
                htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/dev-latest",
                name = "Dev build",
                assetName = "liftinghub-dev.apk",
                assetSize = 13_550_413L,
                assetSha256 = "e8be84c",
                assetUpdatedAt = Instant.parse("2026-12-14T15:42:00Z").toEpochMilli(),
                assetUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/download/dev-latest/liftinghub-dev.apk",
            ),
            loaded.releases.single(),
        )
    }

    @Test
    fun `a matching digest is not newer`() {
        assertFalse(
            "equal bytes are up to date even when the asset's timestamp is later",
            isPrereleaseNewer(
                devRelease(assetSha256 = "e8be84c", assetUpdatedAt = 2_000L),
                installedSha256 = "e8be84c",
                installedUpdatedAt = 1_000L,
            ),
        )
    }

    @Test
    fun `a different digest is newer`() {
        assertTrue(
            "different bytes are newer even when the asset's timestamp is earlier",
            isPrereleaseNewer(
                devRelease(assetSha256 = "fffffff", assetUpdatedAt = 1_000L),
                installedSha256 = "e8be84c",
                installedUpdatedAt = 2_000L,
            ),
        )
    }

    @Test
    fun `a prerelease with no asset is never newer`() {
        val release = Release(
            version = "dev-latest",
            body = "",
            publishedAt = null,
            prerelease = true,
            htmlUrl = "",
            name = "Dev build",
        )

        assertFalse(
            "a release with no asset has nothing to compare",
            isPrereleaseNewer(release, installedSha256 = "e8be84c", installedUpdatedAt = 1_000L),
        )
    }

    @Test
    fun `timestamps decide a prerelease only when a digest is missing`() {
        assertTrue(
            "a later asset time is newer when the release carries no digest",
            isPrereleaseNewer(
                devRelease(assetSha256 = "", assetUpdatedAt = 2_000L),
                installedSha256 = "e8be84c",
                installedUpdatedAt = 1_000L,
            ),
        )
        assertFalse(
            "an equal asset time is not newer",
            isPrereleaseNewer(
                devRelease(assetSha256 = "", assetUpdatedAt = 1_000L),
                installedSha256 = "e8be84c",
                installedUpdatedAt = 1_000L,
            ),
        )
        assertFalse(
            "an earlier asset time is not newer",
            isPrereleaseNewer(
                devRelease(assetSha256 = "", assetUpdatedAt = 500L),
                installedSha256 = "e8be84c",
                installedUpdatedAt = 1_000L,
            ),
        )
        assertTrue(
            "a later asset time is newer when the installed APK cannot be hashed",
            isPrereleaseNewer(
                devRelease(assetSha256 = "fffffff", assetUpdatedAt = 2_000L),
                installedSha256 = null,
                installedUpdatedAt = 1_000L,
            ),
        )
        assertFalse(
            "no asset time leaves the fallback undecided",
            isPrereleaseNewer(
                devRelease(assetSha256 = "", assetUpdatedAt = null),
                installedSha256 = null,
                installedUpdatedAt = 1_000L,
            ),
        )
    }

    @Test
    fun `0_2_0 beats 0_1_0+abc1234`() {
        assertTrue(isNewer("0.2.0", "0.1.0+abc1234"))
    }

    /** The rolling dev release as GitHub describes it: a name, one asset and its updated time. */
    private fun devRelease(assetSha256: String, assetUpdatedAt: Long?) = Release(
        version = "dev-latest",
        body = "Rolling dev build",
        publishedAt = Instant.parse("2026-12-02T10:00:00Z").toEpochMilli(),
        prerelease = true,
        htmlUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/tag/dev-latest",
        name = "Dev build",
        assetName = "liftinghub-dev.apk",
        assetSize = 13_550_413L,
        assetSha256 = assetSha256,
        assetUpdatedAt = assetUpdatedAt,
        assetUrl = "https://github.com/Rob-The-Coder/LiftingHub/releases/download/dev-latest/liftinghub-dev.apk",
    )
}
