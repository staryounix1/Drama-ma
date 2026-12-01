package ai.mashhad.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

@Serializable
data class HistoryEntry(
    val id: String,
    val ep: Int,
    val progress: Float = 0f,
    val at: Long = 0L,
)

/**
 * حالة المستخدم المحلية: العملات، الحلقات المفتوحة، المفضلة، سجل المشاهدة
 * واشتراك VIP. كل شيء على الجهاز، بلا حساب ولا خادم.
 */
class UserStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("mashhad_user", Context.MODE_PRIVATE)

    var coins by mutableIntStateOf(prefs.getInt("coins", 500))
        private set

    var vipUntil by mutableLongStateOf(prefs.getLong("vip_until", 0L))
        private set

    var unlocked by mutableStateOf(readSet("unlocked"))
        private set

    var favorites by mutableStateOf(readSet("favorites"))
        private set

    var history by mutableStateOf(readHistory())
        private set

    var lastClaimDay by mutableLongStateOf(prefs.getLong("last_claim_day", 0L))
        private set

    var autoNext by mutableStateOf(prefs.getBoolean("auto_next", true))
        private set

    var guestMode by mutableStateOf(prefs.getBoolean("guest_mode", false))
        private set

    fun canClaimDaily(): Boolean = lastClaimDay != todayStamp()

    /** يمنح مكافأة اليوم مرة واحدة فقط؛ يعيد 0 إن كان قد استلمها. */
    fun claimDaily(reward: Int): Int {
        if (!canClaimDaily()) return 0
        lastClaimDay = todayStamp()
        prefs.edit().putLong("last_claim_day", lastClaimDay).apply()
        addCoins(reward.coerceAtLeast(0))
        return reward.coerceAtLeast(0)
    }

    fun setAutoNextEnabled(value: Boolean) {
        autoNext = value
        prefs.edit().putBoolean("auto_next", value).apply()
    }

    private fun todayStamp(): Long {
        val cal = java.util.Calendar.getInstance()
        return cal.get(java.util.Calendar.YEAR) * 1000L + cal.get(java.util.Calendar.DAY_OF_YEAR)
    }

    val vipActive: Boolean get() = vipUntil > System.currentTimeMillis()

    private fun readSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun writeSet(key: String, value: Set<String>) {
        prefs.edit().putStringSet(key, value).apply()
    }

    private fun readHistory(): List<HistoryEntry> {
        val raw = prefs.getString("history", null) ?: return emptyList()
        return runCatching {
            mashhadJson.decodeFromString<List<HistoryEntry>>(raw)
        }.getOrDefault(emptyList())
    }

    private fun persistHistory() {
        prefs.edit().putString("history", mashhadJson.encodeToString(history)).apply()
    }

    fun updateCoins(value: Int) {
        coins = value.coerceAtLeast(0)
        prefs.edit().putInt("coins", coins).apply()
    }

    fun addCoins(delta: Int) = updateCoins(coins + delta)

    fun unlockEpisode(key: String, cost: Int): Boolean {
        if (key in unlocked) return true
        if (coins < cost) return false
        updateCoins(coins - cost)
        unlocked = unlocked + key
        writeSet("unlocked", unlocked)
        return true
    }

    fun isUnlocked(seriesId: String, n: Int): Boolean = "$seriesId:$n" in unlocked

    fun toggleFavorite(seriesId: String) {
        favorites = if (seriesId in favorites) favorites - seriesId else favorites + seriesId
        writeSet("favorites", favorites)
    }

    fun activateVip(days: Int) {
        val base = maxOf(vipUntil, System.currentTimeMillis())
        vipUntil = base + days * 86_400_000L
        prefs.edit().putLong("vip_until", vipUntil).apply()
    }

    fun recordWatch(seriesId: String, episode: Int, progress: Float) {
        val entry = HistoryEntry(seriesId, episode, progress.coerceIn(0f, 1f), System.currentTimeMillis())
        history = (listOf(entry) + history.filterNot { it.id == seriesId }).take(30)
        persistHistory()
    }

    fun lastWatched(seriesId: String): HistoryEntry? = history.firstOrNull { it.id == seriesId }

    fun continueWatching(): List<HistoryEntry> = history.take(12)

    fun clearHistory() {
        history = emptyList()
        persistHistory()
    }

    fun continueAsGuest() {
        guestMode = true
        prefs.edit().putBoolean("guest_mode", true).apply()
    }

    fun leaveGuest() {
        guestMode = false
        prefs.edit().putBoolean("guest_mode", false).apply()
    }
}
