package ai.mashhad.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val mashhadJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
    encodeDefaults = true
}

private fun nowIso(): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date())

private fun hashPassword(password: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest("mashhad-admin:$password".toByteArray())
        .joinToString("") { "%02x".format(it) }

/**
 * الكتالوج يعيش على الجهاز: `catalog.json` هو المنشور، و`catalog.draft.json`
 * هو مسودة الإدارة. لا شبكة ولا موقع خارجي.
 */
class SiteRepository(
    private val filesDir: File,
    private val seedText: () -> String?,
) {
    @Volatile
    var cached: SiteData? = null
        private set

    private val publishedFile = File(filesDir, "catalog.json")
    private val draftFile = File(filesDir, "catalog.draft.json")
    private val lock = Any()

    private fun seed() {
        if (publishedFile.exists()) return
        val text = seedText() ?: return
        runCatching { publishedFile.writeText(text) }
    }

    private fun decode(text: String): SiteData =
        mashhadJson.decodeFromString<SiteData>(text)

    private fun readPublished(): SiteData {
        seed()
        val data = runCatching { decode(publishedFile.readText()) }.getOrNull() ?: SiteData()
        cached = data
        return data
    }

    fun loadLocal(): SiteData? = runCatching { published() }.getOrNull()

    fun published(): SiteData = cached ?: synchronized(lock) {
        cached ?: readPublished()
    }

    fun draftData(): SiteData? = synchronized(lock) {
        if (!draftFile.exists()) return null
        runCatching { decode(draftFile.readText()) }.getOrNull()
    }

    fun hasDraft(): Boolean = draftFile.exists()

    /** نسخة العمل: المسودة إن وُجدت وإلا المنشور. */
    fun working(): SiteData = draftData() ?: published()

    fun updateWorking(transform: (SiteData) -> SiteData): SiteData = synchronized(lock) {
        seed()
        val next = transform(working()).copy(updatedAt = nowIso())
        draftFile.writeText(mashhadJson.encodeToString(next))
        next
    }

    fun updatePublished(transform: (SiteData) -> SiteData): SiteData = synchronized(lock) {
        val next = transform(published()).copy(updatedAt = nowIso())
        publishedFile.writeText(mashhadJson.encodeToString(next))
        cached = next
        next
    }

    fun publishDraft(): SiteData = synchronized(lock) {
        seed()
        val data = working()
        publishedFile.writeText(mashhadJson.encodeToString(data.copy(updatedAt = nowIso())))
        draftFile.delete()
        cached = data
        data
    }

    fun discardDraft(): SiteData = synchronized(lock) {
        draftFile.delete()
        cached = null
        published()
    }

    suspend fun fetch(force: Boolean = false): SiteData = withContext(Dispatchers.IO) {
        if (force) {
            synchronized(lock) { cached = null }
        }
        published()
    }

    fun invalidate() {
        synchronized(lock) { cached = null }
    }
}

internal fun EpisodeVideo.clean(): EpisodeVideo {
    val src = src.trim()
    require(src.isNotEmpty()) { "رابط الفيديو مطلوب" }
    require(
        src.startsWith("asset:///") || src.startsWith("https://") || src.startsWith("file://"),
    ) {
        if (src.startsWith("http://")) {
            "التطبيق لا يسمح بروابط غير مشفّرة (http://). استخدم https:// أو ارفع الملف داخل التطبيق"
        } else {
            "رابط الفيديو يجب أن يبدأ بـ asset:/// أو https:// أو file://"
        }
    }
    require(!isSharingLink(src)) {
        "هذا رابط صفحة مشاركة لا ملف فيديو. استخدم رابط MP4 مباشر أو ارفع الملف داخل التطبيق"
    }
    return copy(
        n = n.coerceAtLeast(1),
        title = title?.trim()?.takeIf { it.isNotEmpty() },
        hook = hook?.trim()?.takeIf { it.isNotEmpty() },
        poster = poster?.trim()?.takeIf { it.isNotEmpty() },
        publishAt = publishAt?.trim()?.takeIf { it.isNotEmpty() },
        duration = duration?.takeIf { it > 0 },
    )
}

internal fun SiteData.withSeries(raw: Series): SiteData {
    val clean = raw.copy(
        title = raw.title.trim(),
        videos = raw.videos.sortedBy { it.n },
        episodeCount = maxOf(raw.episodeCount, raw.videos.maxOfOrNull { it.n } ?: 0),
    )
    val exists = series.any { it.id == clean.id }
    return copy(
        series = if (exists) {
            series.map { if (it.id == clean.id) clean else it }
        } else {
            series + clean
        },
    )
}

internal fun SiteData.withEpisode(seriesId: String, raw: EpisodeVideo): SiteData {
    val episode = raw.clean()
    var found = false
    val series = series.map { s ->
        if (s.id != seriesId) return@map s
        found = true
        s.copy(
            videos = (s.videos.filter { it.n != episode.n } + episode).sortedBy { it.n },
            episodeCount = maxOf(s.episodeCount, episode.n),
        )
    }
    if (!found) throw IOException("المسلسل غير موجود")
    return copy(series = series)
}

internal fun SiteData.withoutEpisode(seriesId: String, n: Int): SiteData =
    copy(series = series.map { s ->
        if (s.id == seriesId) s.copy(videos = s.videos.filter { it.n != n }) else s
    })

internal fun SiteData.withEpisodeLive(seriesId: String, n: Int): SiteData =
    copy(series = series.map { s ->
        if (s.id != seriesId) s
        else s.copy(
            videos = s.videos.map { v ->
                if (v.n == n) v.copy(draft = false, publishAt = null) else v
            },
            episodeCount = maxOf(s.episodeCount, n),
        )
    })

internal fun SiteData.movedSeries(id: String, up: Boolean): SiteData {
    val ordered = series.sortedBy { it.order ?: 0 }.toMutableList()
    val index = ordered.indexOfFirst { it.id == id }
    val swapWith = if (up) index - 1 else index + 1
    if (index >= 0 && swapWith in ordered.indices) {
        val tmp = ordered[index]
        ordered[index] = ordered[swapWith]
        ordered[swapWith] = tmp
    }
    return copy(series = ordered.mapIndexed { i, s -> s.copy(order = i) })
}

internal fun SiteData.changesAgainst(published: SiteData): Int {
    var n = 0
    val pubSeries = published.series.associateBy { it.id }
    series.forEach { s ->
        val p = pubSeries[s.id]
        if (p == null) {
            n++
            return@forEach
        }
        if ((s.published != false) != (p.published != false)) n++
        val pv = p.videos.associateBy { it.n }
        s.videos.forEach { v -> if (pv[v.n] != v) n++ }
        p.videos.forEach { v -> if (s.videos.none { it.n == v.n }) n++ }
    }
    published.series.forEach { p -> if (series.none { it.id == p.id }) n++ }
    if (announcement != published.announcement) n++
    return n
}

class Session(private val catalog: SiteRepository, context: Context) {
    private val prefs = context.getSharedPreferences("mashhad_admin", Context.MODE_PRIVATE)

    /** أول تشغيل: لا توجد كلمة مرور بعد، تنشئها من الشاشة. */
    val hasPassword: Boolean get() = prefs.contains("admin_hash")

    val signedIn: Boolean get() = prefs.getBoolean("signed_in", false)

    suspend fun setupAdmin(password: String, confirm: String): String? = withContext(Dispatchers.IO) {
        when {
            hasPassword -> "كلمة المرور موجودة مسبقًا"
            password.length < 4 -> "كلمة المرور قصيرة (4 أحرف على الأقل)"
            password != confirm -> "التأكيد لا يطابق كلمة المرور"
            else -> {
                prefs.edit()
                    .putString("admin_hash", hashPassword(password))
                    .putBoolean("signed_in", true)
                    .apply()
                null
            }
        }
    }

    suspend fun login(password: String): String? = withContext(Dispatchers.IO) {
        val stored = prefs.getString("admin_hash", null)
            ?: return@withContext "لم تُنشئ كلمة مرور بعد"
        if (hashPassword(password) != stored) return@withContext "كلمة المرور غير صحيحة"
        prefs.edit().putBoolean("signed_in", true).apply()
        null
    }

    fun logout() {
        prefs.edit().putBoolean("signed_in", false).apply()
    }

    suspend fun snapshot(): AdminSnapshot = withContext(Dispatchers.IO) {
        if (!signedIn) throw Unauthorized()
        val site = catalog.working()
        AdminSnapshot(
            site = site,
            draft = catalog.hasDraft(),
            changes = site.changesAgainst(catalog.published()),
        )
    }

    suspend fun action(payload: JsonObject): Unit = withContext(Dispatchers.IO) {
        if (!signedIn) throw Unauthorized()
        val action = payload["action"]?.jsonPrimitive?.contentOrNull
            ?: throw IOException("طلب غير صالح")
        when (action) {
            "publish" -> catalog.publishDraft()
            "discard" -> catalog.discardDraft()

            "saveSeries" -> {
                val series = mashhadJson.decodeFromJsonElement<Series>(
                    payload["series"] ?: throw IOException("المسلسل مطلوب"),
                )
                catalog.updateWorking { it.withSeries(series) }
                // الإظهار/الإخفاء يظهر للزائر فورًا دون نشر بقية تعديلات المسودة.
                catalog.updatePublished { site ->
                    site.copy(series = site.series.map { s ->
                        if (s.id == series.id) s.copy(published = series.published) else s
                    })
                }
            }

            "saveEpisode" -> {
                val seriesId = payload["seriesId"]?.jsonPrimitive?.contentOrNull
                    ?: throw IOException("المسلسل مطلوب")
                val episode = mashhadJson.decodeFromJsonElement<EpisodeVideo>(
                    payload["episode"] ?: throw IOException("الحلقة مطلوبة"),
                )
                val publishNow = payload["publishNow"]?.jsonPrimitive?.booleanOrNull == true
                catalog.updateWorking { it.withEpisode(seriesId, episode) }
                if (publishNow) catalog.updatePublished { it.withEpisode(seriesId, episode) }
            }

            "publishEpisode" -> {
                val seriesId = payload["seriesId"]?.jsonPrimitive?.contentOrNull ?: ""
                val n = payload["n"]?.jsonPrimitive?.intOrNull ?: 0
                catalog.updateWorking { it.withEpisodeLive(seriesId, n) }
                catalog.updatePublished { it.withEpisodeLive(seriesId, n) }
            }

            "deleteEpisode" -> {
                val seriesId = payload["seriesId"]?.jsonPrimitive?.contentOrNull ?: ""
                val n = payload["n"]?.jsonPrimitive?.intOrNull ?: 0
                catalog.updateWorking { it.withoutEpisode(seriesId, n) }
                catalog.updatePublished { it.withoutEpisode(seriesId, n) }
            }

            "togglePublish" -> {
                val id = payload["id"]?.jsonPrimitive?.contentOrNull ?: ""
                val working = catalog.updateWorking { site ->
                    site.copy(series = site.series.map { s ->
                        if (s.id == id) s.copy(published = !(s.published != false)) else s
                    })
                }
                val flag = working.series.firstOrNull { it.id == id }?.published
                if (flag != null) catalog.updatePublished { site ->
                    site.copy(series = site.series.map { s ->
                        if (s.id == id) s.copy(published = flag) else s
                    })
                }
            }

            "moveSeries" -> {
                val id = payload["id"]?.jsonPrimitive?.contentOrNull ?: ""
                val up = payload["direction"]?.jsonPrimitive?.contentOrNull != "down"
                catalog.updateWorking { it.movedSeries(id, up) }
            }

            "saveSettings" -> {
                val patch = payload["settings"] as? JsonObject ?: throw IOException("الإعدادات مطلوبة")
                fun apply(site: SiteData): SiteData {
                    val merged = JsonObject(
                        mashhadJson.encodeToJsonElement(SiteSettings.serializer(), site.settings).jsonObject + patch,
                    )
                    return site.copy(settings = mashhadJson.decodeFromJsonElement(merged))
                }
                catalog.updateWorking(::apply)
                catalog.updatePublished(::apply)
            }

            "saveAnnouncement" -> {
                val raw = mashhadJson.decodeFromJsonElement<Announcement>(
                    payload["announcement"] ?: throw IOException("الإشعار مطلوب"),
                )
                catalog.updateWorking {
                    it.copy(announcement = raw.copy(createdAt = nowIso()))
                }
            }

            "launchAnnouncement" -> {
                catalog.updateWorking { site ->
                    site.copy(announcement = site.announcement?.copy(active = true, publishAt = nowIso()))
                }
                catalog.updatePublished { site ->
                    site.copy(announcement = site.announcement?.copy(active = true, publishAt = nowIso()))
                }
            }

            "stopAnnouncement" -> catalog.updateWorking { site ->
                site.copy(announcement = site.announcement?.copy(active = false))
            }

            else -> throw IOException("إجراء غير معروف: $action")
        }
        Unit
    }
}

class Unauthorized : IOException("انتهت جلسة الدخول، سجّل الدخول من جديد")

data class AdminSnapshot(
    val site: SiteData,
    val draft: Boolean,
    val changes: Int,
)
