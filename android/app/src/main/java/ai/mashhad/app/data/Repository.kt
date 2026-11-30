package ai.mashhad.app.data

import android.content.Context
import ai.mashhad.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

val mashhadJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
    encodeDefaults = true
}

class SiteRepository(private val context: Context) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    @Volatile
    var cached: SiteData? = null
        private set

    private val cacheFile = File(context.filesDir, "site-cache.json")

    fun loadLocal(): SiteData? {
        cached?.let { return it }
        if (!cacheFile.exists()) return null
        return runCatching {
            mashhadJson.decodeFromString<SiteData>(cacheFile.readText()).also { cached = it }
        }.getOrNull()
    }

    suspend fun fetch(force: Boolean = false): SiteData = withContext(Dispatchers.IO) {
        if (!force) cached?.let { return@withContext it }
        try {
            val request = Request.Builder()
                .url("${BuildConfig.SITE_URL}/api/site")
                .header("Accept", "application/json")
                .build()
            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) throw IOException("empty body")
                val data = mashhadJson.decodeFromString<SiteData>(body)
                cached = data
                runCatching { cacheFile.writeText(body) }
                data
            }
        } catch (e: Exception) {
            loadLocal() ?: throw e
        }
    }
}

class Session(private val context: Context) {
    private val prefs = context.getSharedPreferences("mashhad_admin", Context.MODE_PRIVATE)
    private val http = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    var cookie: String?
        get() = prefs.getString("cookie", null)
        private set(value) {
            prefs.edit().putString("cookie", value).apply()
        }

    val signedIn: Boolean get() = cookie != null

    suspend fun login(password: String): String? = withContext(Dispatchers.IO) {
        val body = kotlinx.serialization.json.buildJsonObject {
            put("password", kotlinx.serialization.json.JsonPrimitive(password))
        }.toString()
        val request = Request.Builder()
            .url("${BuildConfig.SITE_URL}/api/admin/login")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
        try {
            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val text = response.body?.string().orEmpty()
                    return@withContext runCatching {
                        mashhadJson.parseToJsonElement(text).let { el ->
                            (el as? kotlinx.serialization.json.JsonObject)
                                ?.get("error")?.toString()?.trim('"')
                        }
                    }.getOrNull() ?: "كلمة المرور غير صحيحة"
                }
                val raw = response.header("Set-Cookie").orEmpty()
                val pair = raw.substringBefore(';').trim()
                if (pair.startsWith("mashhad_admin=")) cookie = pair
                null
            }
        } catch (e: Exception) {
            "تعذّر الوصول إلى الخادم: ${e.message ?: "خطأ في الشبكة"}"
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${BuildConfig.SITE_URL}/api/admin/logout")
                .apply { cookie?.let { header("Cookie", it) } }
                .post(ByteArray(0).toRequestBody(null))
                .build()
            http.newCall(request).execute().close()
        }
        cookie = null
    }

    suspend fun snapshot(): AdminSnapshot = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${BuildConfig.SITE_URL}/api/admin/site")
            .apply { cookie?.let { header("Cookie", it) } }
            .build()
        http.newCall(request).execute().use { response ->
            if (response.code == 401) throw Unauthorized()
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            mashhadJson.decodeFromString<AdminSnapshot>(response.body?.string().orEmpty())
        }
    }

    suspend fun action(payload: kotlinx.serialization.json.JsonObject): Unit =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("${BuildConfig.SITE_URL}/api/admin/site")
                .apply { cookie?.let { header("Cookie", it) } }
                .put(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            http.newCall(request).execute().use { response ->
                if (response.code == 401) throw Unauthorized()
                if (!response.isSuccessful) {
                    val text = response.body?.string().orEmpty()
                    val message = runCatching {
                        (mashhadJson.parseToJsonElement(text) as? kotlinx.serialization.json.JsonObject)
                            ?.get("error")?.toString()?.trim('"')
                    }.getOrNull()
                    throw IOException(message ?: "تعذّر الحفظ على الخادم (${response.code})")
                }
            }
        }
}

class Unauthorized : IOException("انتهت جلسة الدخول، سجّل الدخول من جديد")

@kotlinx.serialization.Serializable
data class AdminSnapshot(
    val site: SiteData = SiteData(),
    val draft: Boolean = false,
    val changes: Int = 0,
)
