package ai.mashhad.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * نتيجة فحص رابط الفيديو قبل الحفظ: الحالة، ونوع المحتوى، والحجم إن توفّر.
 * تُستخدم في الاستوديو لرفض صفحات المشاركة (Drive/يوتيوب/ميغا) قبل النشر.
 */
data class VideoProbe(
    val status: Int,
    val contentType: String? = null,
    val bytes: Long? = null,
    val error: String? = null,
    val url: String = "",
) {
    private val type: String get() = contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()

    private val hasMediaExtension: Boolean
        get() = runCatching { java.net.URI(url.trim()).path.orEmpty().lowercase() }.getOrNull()
            ?.let { path -> MEDIA_EXTENSIONS.any { path.endsWith(it) } } == true

    /**
     * يقبل أنواع الفيديو الصريحة، و`application/octet-stream` (أو نوع غائب) إذا كان
     * امتداد المسار معروفًا، ويرفض صفحات HTML/XML التي تظهر مكان ملف الفيديو.
     */
    val isVideoFile: Boolean
        get() = status in 200..299 && when {
            type.startsWith("video/") -> true
            type.contains("mpegurl") || type.contains("dash+xml") -> true
            type.startsWith("text/html") || type.startsWith("application/xml") -> false
            type.startsWith("application/octet-stream") || type.isEmpty() -> hasMediaExtension
            else -> false
        }

    /** سطر واحد يظهر للمشرف. */
    val summary: String
        get() {
            error?.let { return "تعذّر الفحص: $it" }
            if (status == 0) return "رابط غير صالح"
            if (status !in 200..299) {
                return when (status) {
                    401, 403 -> "الرابط محمي أو محجوب ($status)"
                    404, 410 -> "الملف غير موجود ($status)"
                    in 500..599 -> "خادم الفيديو لا يستجيب ($status)"
                    else -> "الخادم رفض الطلب ($status)"
                }
            }
            val size = bytes?.takeIf { it > 0 }?.let { " · ${"%.1f".format(it / 1048576f)} م.ب" }.orEmpty()
            return if (isVideoFile) {
                "ملف فيديو جاهز${if (type.isNotEmpty()) " ($type$size)" else size}"
            } else {
                "صفحة ويب لا ملف فيديو${if (type.isNotEmpty()) " ($type)" else ""}"
            }
        }

    private companion object {
        val MEDIA_EXTENSIONS = listOf(
            ".mp4", ".m4v", ".mkv", ".webm", ".mov", ".avi", ".flv", ".ts", ".m3u8", ".mpd",
        )
    }
}

private val probeClient = OkHttpClient.Builder()
    .connectTimeout(8, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .followRedirects(true)
    .followSslRedirects(true)
    .build()

/** يفحص الرابط فعليًا: HEAD ثم GET بنطاق بايت واحد إن رفض الخادم HEAD. */
suspend fun probeVideo(src: String): VideoProbe = withContext(Dispatchers.IO) {
    val url = src.trim()
    when {
        url.startsWith("asset:///") -> VideoProbe(200, "video/mp4", url = url)
        url.startsWith("file://") -> {
            val file = File(url.removePrefix("file://"))
            if (file.isFile && file.length() > 0) {
                VideoProbe(200, "video/mp4", file.length(), url = url)
            } else {
                VideoProbe(404, url = url)
            }
        }
        url.startsWith("https://") -> probeRemote(url)
        url.startsWith("http://") -> VideoProbe(0, error = "التطبيق لا يسمح بروابط غير مشفّرة", url = url)
        else -> VideoProbe(0, error = "غير مدعوم", url = url)
    }
}

private fun probeRemote(url: String): VideoProbe {
    val head = runCatching { call(url, "HEAD") }
        .getOrElse { return VideoProbe(0, error = it.message ?: "فشل الاتصال", url = url) }
    if (head.status != 405 && head.status != 501) return head
    return runCatching { call(url, "GET") }
        .getOrElse { VideoProbe(0, error = it.message ?: "فشل الاتصال", url = url) }
}

private fun call(url: String, method: String): VideoProbe {
    val request = Request.Builder()
        .url(url)
        .method(method, null)
        .header("User-Agent", "MashhadApp/1.0")
        .apply { if (method == "GET") header("Range", "bytes=0-0") }
        .build()
    probeClient.newCall(request).execute().use { response ->
        val length = response.body?.contentLength()?.takeIf { it > 1 }
        return VideoProbe(response.code, response.header("Content-Type"), length, url = url)
    }
}

/**
 * روابط صفحات المشاركة ليست ملفات فيديو: المشغّل يقبل MP4/MKV/HLS فقط.
 * درايف يُقبل فقط عبر رابط التنزيل المباشر `uc?export=download`.
 */
internal fun isSharingLink(src: String): Boolean {
    val uri = runCatching { java.net.URI(src.trim()) }.getOrNull() ?: return false
    val host = uri.host?.lowercase()?.removePrefix("www.") ?: return false
    val path = uri.path.orEmpty()
    return when (host) {
        "drive.google.com", "docs.google.com" ->
            !path.startsWith("/uc") && !uri.query.orEmpty().contains("export=download")
        "youtube.com", "m.youtube.com", "music.youtube.com", "youtu.be" -> true
        "mega.nz", "mega.co.nz" -> true
        "dropbox.com" -> !uri.query.orEmpty().contains("dl=1")
        "t.me", "telegram.me", "telegram.dog" -> true
        "vimeo.com", "dailymotion.com", "dai.ly" -> true
        "facebook.com", "fb.watch", "instagram.com", "tiktok.com" -> true
        else -> false
    }
}
