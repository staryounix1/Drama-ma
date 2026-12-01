package ai.mashhad.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class R2UploadTest {

    @Test
    fun contentTypeFor_recognisesVideoExtensions() {
        assertEquals("video/mp4", R2Upload.contentTypeFor("episode.MP4"))
        assertEquals("video/mp4", R2Upload.contentTypeFor("clip.m4v"))
        assertEquals("video/x-matroska", R2Upload.contentTypeFor("ep.mkv"))
        assertEquals("video/webm", R2Upload.contentTypeFor("ep.webm"))
        assertEquals("video/quicktime", R2Upload.contentTypeFor("ep.mov"))
        assertNull(R2Upload.contentTypeFor("notes.pdf"))
        assertNull(R2Upload.contentTypeFor("no-extension"))
    }

    @Test
    fun parseSigned_readsTheWorkerResponse() {
        val signed = R2Upload.parseSigned(
            """
            {"key":"episodes/s/1-abcd.mp4","uploadUrl":"https://acct.r2.cloudflarestorage.com/b/k?X-Amz-Signature=x",
             "publicUrl":"https://pub.r2.dev/episodes/s/1-abcd.mp4","contentType":"video/mp4","expiresAt":1767225600000}
            """.trimIndent(),
        )
        assertEquals("video/mp4", signed.contentType)
        assertEquals("https://pub.r2.dev/episodes/s/1-abcd.mp4", signed.publicUrl)
        assertEquals(1767225600000L, signed.expiresAt)
    }

    @Test
    fun parseSigned_rejectsNonHttpsOrGarbage() {
        assertThrows(CloudException::class.java) { R2Upload.parseSigned("not json") }
        assertThrows(CloudException::class.java) {
            R2Upload.parseSigned("""{"uploadUrl":"http://x/y","publicUrl":"https://p/x"}""")
        }
        assertThrows(CloudException::class.java) {
            R2Upload.parseSigned("""{"uploadUrl":"https://x/y"}""")
        }
    }

    @Test
    fun upload_failsFastWhenServiceIsNotConfigured() {
        if (R2Upload.configured) return // لا يُضبط العنوان في اختبارات الوحدة
        assertThrows(CloudException::class.java) {
            kotlinx.coroutines.runBlocking {
                R2Upload.upload(java.io.File("missing.mp4"), "s", 1, {}, { false })
            }
        }
    }
}
