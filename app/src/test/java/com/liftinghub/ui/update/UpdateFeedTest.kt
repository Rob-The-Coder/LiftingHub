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
    fun `0_2_0 beats 0_1_0+abc1234`() {
        assertTrue(isNewer("0.2.0", "0.1.0+abc1234"))
    }
}
