package ai.mashhad.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.nio.file.Files

class LocalCatalogTest {

    private val seedText: String by lazy { File("src/main/assets/site.json").readText() }

    private fun repo(): SiteRepository {
        val dir = Files.createTempDirectory("catalog").toFile()
        return SiteRepository(dir) { seedText }
    }

    private fun SiteData.firstSeries() = series.first()

    @Test
    fun seededCatalogParses() {
        val site = repo().published()
        assertTrue("الكتالوج المرفق يجب أن يحتوي مسلسلات", site.series.size >= 14)
        assertTrue(site.series.all { it.id.isNotEmpty() && it.episodeCount > 0 })
        assertTrue(site.packs.isNotEmpty())
    }

    @Test
    fun draftEpisodeStaysHiddenUntilPublished() {
        val repo = repo()
        val series = repo.published().firstSeries()
        val n = series.episodeCount + 1

        repo.updateWorking {
            it.withEpisode(series.id, EpisodeVideo(n = n, src = "asset:///demo/clip-1.mp4", draft = true))
        }

        val working = repo.working().series.first { it.id == series.id }
        assertEquals("رفع الحلقة يجب أن يرفع episodeCount", n, working.episodeCount)
        assertTrue("الحلقة المسودة لا تظهر للزائر", working.episodes().none { it.n == n })
        assertFalse(repo.published().series.first { it.id == series.id }.videos.any { it.n == n })
        assertEquals("تغيير واحد غير منشور", 1, repo.working().changesAgainst(repo.published()))

        repo.updateWorking { it.withEpisodeLive(series.id, n) }
        repo.publishDraft()

        val live = repo.published().series.first { it.id == series.id }
        assertTrue("بعد النشر تظهر الحلقة", live.episodes().any { it.n == n })
        assertFalse("لا تبقى مسودة", repo.hasDraft())
    }

    @Test
    fun publishNowWritesStraightToPublished() {
        val repo = repo()
        val series = repo.published().firstSeries()
        val n = series.episodeCount + 1

        repo.updatePublished {
            it.withEpisode(series.id, EpisodeVideo(n = n, src = "https://example.com/clip.mp4"))
        }

        val live = repo.published().series.first { it.id == series.id }
        assertEquals(n, live.episodeCount)
        assertTrue(live.episodes().any { it.n == n })
        assertFalse(repo.hasDraft())
    }

    @Test
    fun futureScheduleIsHiddenFromViewer() {
        val repo = repo()
        val series = repo.published().firstSeries()
        val n = series.episodeCount + 1

        repo.updatePublished {
            it.withEpisode(
                series.id,
                EpisodeVideo(n = n, src = "asset:///demo/clip-1.mp4", publishAt = "2999-01-01T00:00"),
            )
        }

        val live = repo.published().series.first { it.id == series.id }
        assertTrue("الموعد المستقبلي يخفي الحلقة", live.episodes().none { it.n == n })
        assertTrue(live.episodes(includeUnpublished = true).any { it.n == n })
    }

    @Test
    fun badSourceIsRejected() {
        val site = repo().published()
        val series = site.firstSeries()
        try {
            site.withEpisode(series.id, EpisodeVideo(n = 1, src = "ftp://nope"))
            fail("رابط غير مدعوم يجب أن يُرفض")
        } catch (expected: IllegalArgumentException) {
            Unit
        }
    }

    @Test
    fun httpSourceIsRejected() {
        val site = repo().published()
        val series = site.firstSeries()
        try {
            site.withEpisode(series.id, EpisodeVideo(n = 1, src = "http://example.com/clip.mp4"))
            fail("الرابط غير المشفّر يجب أن يُرفض")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("http"))
        }
    }

    @Test
    fun sharingPageLinkIsRejected() {
        val site = repo().published()
        val series = site.firstSeries()
        val pages = listOf(
            "https://drive.google.com/file/d/abc123/view",
            "https://youtu.be/abc123",
            "https://mega.nz/file/abc123",
            "https://www.dropbox.com/s/abc123/clip.mp4",
            "https://t.me/somechannel/12",
        )
        pages.forEach { page ->
            try {
                site.withEpisode(series.id, EpisodeVideo(n = 1, src = page))
                fail("رابط صفحة مشاركة يجب أن يُرفض: $page")
            } catch (expected: IllegalArgumentException) {
                assertTrue(expected.message.orEmpty().contains("صفحة"))
            }
        }
    }

    @Test
    fun directVideoLinkIsAccepted() {
        val site = repo().published()
        val series = site.firstSeries()
        val updated = site.withEpisode(
            series.id,
            EpisodeVideo(n = 1, src = "https://cdn.example.com/shows/ep1.mp4"),
        )
        assertTrue(updated.series.first { it.id == series.id }.videos.any { it.src.contains("ep1.mp4") })
        val direct = site.withEpisode(
            series.id,
            EpisodeVideo(n = 2, src = "https://www.dropbox.com/s/abc123/clip.mp4?dl=1"),
        )
        assertTrue(direct.series.first { it.id == series.id }.videos.any { it.n == 2 })
    }

    @Test
    fun deleteRemovesEpisodeFromBothCopies() {
        val repo = repo()
        val series = repo.published().firstSeries()
        val n = series.episodeCount + 1
        repo.updatePublished {
            it.withEpisode(series.id, EpisodeVideo(n = n, src = "asset:///demo/clip-1.mp4"))
        }

        repo.updateWorking { it.withoutEpisode(series.id, n) }
        repo.updatePublished { it.withoutEpisode(series.id, n) }

        assertTrue(repo.published().series.first { it.id == series.id }.videos.none { it.n == n })
        assertTrue(repo.working().series.first { it.id == series.id }.videos.none { it.n == n })
    }
}
