package ai.mashhad.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class EpisodeVideo(
    val n: Int = 0,
    val src: String = "",
    val title: String? = null,
    val duration: Int? = null,
    val hook: String? = null,
    val poster: String? = null,
    val height: Int? = null,
    val publishAt: String? = null,
    val vipAccess: Boolean = false,
    val draft: Boolean = false,
    val hookAt: Int? = null,
    val autoNext: Boolean = true,
    val subtitles: List<SubtitleCue> = emptyList(),
)

@Serializable
data class SubtitleCue(
    val start: Double = 0.0,
    val end: Double = 0.0,
    val text: String = "",
)

@Serializable
data class Series(
    val id: String = "",
    val title: String = "",
    val tagline: String = "",
    val synopsis: String = "",
    val genres: List<String> = emptyList(),
    val mood: Int = 1,
    val episodeCount: Int = 1,
    val freeEpisodes: Int = 5,
    val unlockCost: Int = 50,
    val rating: Double = 0.0,
    val views: Long = 0,
    val year: Int = 2026,
    val status: String = "",
    val cast: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val specialEpisodes: Map<String, String> = emptyMap(),
    val hot: Boolean = false,
    @SerialName("isNew") val isNew: Boolean = false,
    val published: Boolean? = null,
    val order: Int? = null,
    val videos: List<EpisodeVideo> = emptyList(),
    val defaultVideo: String? = null,
    val poster: String? = null,
    val aiSubtitles: Boolean = false,
    val audioNormalize: Boolean = false,
)

data class Episode(
    val n: Int,
    val title: String,
    val duration: Int,
    val locked: Boolean,
    val cost: Int,
    val clip: String,
    val vip: Boolean = false,
) {
    val key: String get() = "$n"
}

fun Series.episodes(includeUnpublished: Boolean = false): List<Episode> {
    val custom = videos.associateBy { it.n }
    val fallback = defaultVideo?.trim().orEmpty()
    return (1..episodeCount).mapNotNull { n ->
        val video = custom[n]
        if (!includeUnpublished && video != null &&
            (video.draft == true || isScheduled(video.publishAt))
        ) {
            return@mapNotNull null
        }
        Episode(
            n = n,
            title = video?.title?.trim()?.takeIf { it.isNotEmpty() }
                ?: specialEpisodes[n.toString()]
                ?: "الحلقة $n",
            duration = video?.duration ?: (65 + ((n * 17 + mood * 11) % 95)),
            locked = n > freeEpisodes,
            cost = unlockCost,
            clip = video?.src?.trim()?.takeIf { it.isNotEmpty() }
                ?: fallback
                ?: "asset:///demo/clip-$mood.mp4",
            vip = video?.vipAccess == true,
        )
    }
}

/** موعد النشر يُدخل محليًا بصيغة yyyy-MM-ddTHH:mm، والمقارنة نصية آمنة بنفس الصيغة. */
private fun isScheduled(raw: String?): Boolean {
    val stamp = raw?.trim()?.take(16) ?: return false
    if (stamp.length < 16) return false
    val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).format(Date())
    return stamp > now
}

@Serializable
data class SiteSettings(
    val brandName: String = "مشهد",
    val brandBadge: String = "دراما",
    val tagline: String = "دراما قصيرة عمودية في جيبك",
    val announcement: String = "",
    val startingCoins: Int = 500,
    val dailyReward: Int = 50,
    val adReward: Int = 20,
    val adSeconds: Int = 5,
    val maintenance: Boolean = false,
    val featuredId: String? = null,
    val rechargeEnabled: Boolean = true,
    val vipEnabled: Boolean = true,
    val freeEpisodesDefault: Int = 5,
    val unlockCostDefault: Int = 50,
)

@Serializable
data class CoinPack(
    val id: String = "",
    val coins: Int = 0,
    val bonus: Int = 0,
    val price: Double = 0.0,
)

@Serializable
data class VipPlan(
    val id: String = "",
    val days: Int = 0,
    val label: String = "",
    val note: String = "",
    val price: Double = 0.0,
    val best: Boolean = false,
)

@Serializable
data class MessageTemplate(
    val id: String = "",
    val title: String = "",
    val body: String = "",
)

@Serializable
data class Announcement(
    val title: String = "",
    val body: String = "",
    val seriesId: String = "",
    val episode: Int = 1,
    val channel: String = "banner",
    val vipOnly: Boolean = false,
    val active: Boolean = false,
    val publishAt: String? = null,
    val createdAt: String = "",
)

@Serializable
data class SiteData(
    val series: List<Series> = emptyList(),
    val settings: SiteSettings = SiteSettings(),
    val packs: List<CoinPack> = emptyList(),
    val plans: List<VipPlan> = emptyList(),
    val announcement: Announcement? = null,
    val templates: List<MessageTemplate> = emptyList(),
    val updatedAt: String = "",
)

/** نسخة الزائر: تُخفي المسلسلات غير المنشورة وتُفرّغ التثبيت إن أشار إلى مسلسل مخفي. */
fun SiteData.forViewers(): SiteData {
    val visible = series.filter { it.published != false }
    val pinned = settings.featuredId?.takeIf { id -> visible.any { it.id == id } }
    return copy(series = visible, settings = settings.copy(featuredId = pinned))
}

fun formatViews(n: Long): String = when {
    n >= 1_000_000 -> String.format("%.1fM", n / 1_000_000.0)
    n >= 1_000 -> "${Math.round(n / 1_000.0)}K"
    else -> n.toString()
}

fun formatPrice(p: Double): String =
    if (p == 0.0) "مجانًا" else "$${String.format("%.2f", p)}"

fun formatClock(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
