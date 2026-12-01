package ai.mashhad.app.data

import android.content.Context
import android.content.SharedPreferences
import ai.mashhad.app.BuildConfig
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class CloudException(message: String) : Exception(message)

data class CloudSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val displayName: String,
    /** دور الحساب كما يقرأه خادم Supabase: true فقط حين يكون `role = 'admin'`. */
    val isAdmin: Boolean = false,
)

/**
 * حساب Supabase Auth حقيقي: تسجيل ودخول بكلمة مرور أو برمز تحقق، تجديد الجلسة،
 * وقراءة ملف الحساب ومكافأة الترحيب. الجلسة محفوظة في ذاكرة التطبيق الخاصة.
 */
object Cloud {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private var prefs: SharedPreferences? = null

    val configured: Boolean get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()

    var ready by mutableStateOf(false)
        private set

    var session by mutableStateOf<CloudSession?>(null)
        private set

    /** رصيد الحساب السحابي كما يقرأه الخادم (منفصل عن محفظة الجهاز). */
    var cloudCoins by mutableStateOf<Int?>(null)
        private set

    /** مكافأة الترحيب التي منحها الخادم في هذه الجلسة، إن وُجدت. */
    var bonusGranted by mutableStateOf<Int?>(null)
        private set

    /** سبب فشل آخر قراءة لملف الحساب، ليظهر في الواجهة بدل إخفائه. */
    var profileIssue by mutableStateOf<String?>(null)
        private set

    fun attach(context: Context) {
        if (prefs == null) prefs = context.getSharedPreferences("mashhad_cloud", Context.MODE_PRIVATE)
    }

    /** يستعيد الجلسة المحفوظة ويجدّدها إن أمكن. */
    suspend fun restore(context: Context) {
        attach(context)
        if (session != null) {
            ready = true
            return
        }
        val saved = readSession()
        if (saved == null) {
            ready = true
            return
        }
        session = saved
        runCatching { refreshTokens() }
        ready = true
        if (session != null) {
            runCatching {
                refreshProfile()
                claimWelcomeBonus()
            }
        }
    }

    suspend fun signIn(email: String, password: String) {
        val response = callObject(
            "/auth/v1/token?grant_type=password",
            buildJsonObject {
                put("email", email.trim())
                put("password", password)
            },
        )
        saveSession(sessionFrom(response) ?: throw CloudException("استجابة غير مفهومة من الخادم"))
        afterAuth()
    }

    /** يعيد true إن فُتحت الجلسة فورًا، وfalse إن كان الحساب ينتظر تأكيد البريد. */
    suspend fun signUp(email: String, password: String, displayName: String): Boolean {
        val response = callObject(
            "/auth/v1/signup",
            buildJsonObject {
                put("email", email.trim())
                put("password", password)
                put(
                    "data",
                    buildJsonObject {
                        if (displayName.isNotBlank()) put("display_name", displayName.trim())
                    },
                )
            },
        )
        val next = sessionFrom(response) ?: return false
        saveSession(next)
        afterAuth()
        return true
    }

    suspend fun sendEmailOtp(email: String) {
        callObject(
            "/auth/v1/otp",
            buildJsonObject {
                put("email", email.trim())
                put("create_user", true)
            },
        )
    }

    suspend fun verifyEmailOtp(email: String, token: String) {
        val response = callObject(
            "/auth/v1/verify",
            buildJsonObject {
                put("type", "email")
                put("email", email.trim())
                put("token", token.trim())
            },
        )
        saveSession(sessionFrom(response) ?: throw CloudException("رمز غير صالح أو منتهي"))
        afterAuth()
    }

    suspend fun recover(email: String) {
        callObject("/auth/v1/recover", buildJsonObject { put("email", email.trim()) })
    }

    /**
     * رمز وصول صالح لطلبات الخدمات الأخرى (مثل عامل رفع R2).
     * [renew] يجدّد الرمز قسرًا بعد 401 من الخدمة.
     */
    suspend fun validAccessToken(renew: Boolean = false): String? {
        val current = session ?: return null
        if (!renew) return current.accessToken
        refreshTokens()
        return session?.accessToken
    }

    suspend fun refreshProfile() {
        if (session == null) return
        val first = runCatching { loadProfile() }
        if (first.isSuccess) return
        // رمز الوصول قد يكون منتهيًا أو مبطلًا: جدّده مرة واحدة ثم أعد المحاولة.
        refreshTokens()
        if (session == null) return
        runCatching { loadProfile() }
            .onFailure { profileIssue = it.message ?: "تعذّر قراءة بيانات الحساب" }
    }

    private suspend fun loadProfile() {
        val current = session ?: return
        val rows = call(
            "/rest/v1/mashhad_profiles?select=coins,display_name,role&id=eq.${current.userId}",
            null,
            token = current.accessToken,
            method = "GET",
        ).jsonArray
        val first = rows.firstOrNull()?.jsonObject
            ?: throw CloudException("لا يوجد ملف لهذا الحساب على الخادم")
        cloudCoins = first["coins"]?.jsonPrimitive?.contentOrNull?.toIntOrNull()
        val name = first["display_name"]?.jsonPrimitive?.contentOrNull
        val isAdmin = first["role"]?.jsonPrimitive?.contentOrNull.equals("admin", ignoreCase = true)
        val nextName = if (!name.isNullOrBlank()) name else current.displayName
        profileIssue = null
        if (nextName != current.displayName || isAdmin != current.isAdmin) {
            saveSession(current.copy(displayName = nextName, isAdmin = isAdmin))
        }
    }

    /** يدعو دالة الخادم التي تمنح 50 عملة مرة واحدة لكل حساب. */
    suspend fun claimWelcomeBonus() {
        val current = session ?: return
        val result = runCatching {
            callObject(
                "/rest/v1/rpc/mashhad_claim_welcome_bonus",
                buildJsonObject { },
                token = current.accessToken,
            )
        }.getOrNull() ?: return
        val granted = result["granted"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
        result["coins"]?.jsonPrimitive?.contentOrNull?.toIntOrNull()?.let { cloudCoins = it }
        if (granted > 0) bonusGranted = granted
    }

    fun signOut() {
        prefs?.edit()?.clear()?.apply()
        session = null
        cloudCoins = null
        bonusGranted = null
        profileIssue = null
    }

    private suspend fun afterAuth() {
        runCatching { refreshProfile() }
        runCatching { claimWelcomeBonus() }
    }

    private suspend fun refreshTokens() {
        val current = session ?: return
        if (current.refreshToken.isBlank()) return
        val response = runCatching {
            callObject(
                "/auth/v1/token?grant_type=refresh_token",
                buildJsonObject { put("refresh_token", current.refreshToken) },
            )
        }.getOrNull()
        val next = response?.let { sessionFrom(it, current) }
        if (next == null) signOut() else saveSession(next)
    }

    private fun sessionFrom(payload: JsonObject, fallback: CloudSession? = null): CloudSession? {
        val access = payload["access_token"]?.jsonPrimitive?.contentOrNull ?: return null
        val refresh = payload["refresh_token"]?.jsonPrimitive?.contentOrNull
            ?: fallback?.refreshToken
            ?: ""
        val user = payload["user"]?.jsonObject
        val id = user?.get("id")?.jsonPrimitive?.contentOrNull ?: fallback?.userId ?: return null
        val email = user?.get("email")?.jsonPrimitive?.contentOrNull ?: fallback?.email.orEmpty()
        val metadataName = user?.get("user_metadata")?.jsonObject?.get("display_name")?.jsonPrimitive?.contentOrNull
        val name = metadataName ?: fallback?.displayName ?: email.substringBefore('@')
        return CloudSession(access, refresh, id, email, name, fallback?.isAdmin ?: false)
    }

    private fun readSession(): CloudSession? {
        val p = prefs ?: return null
        val access = p.getString("access", null) ?: return null
        val id = p.getString("user_id", null) ?: return null
        return CloudSession(
            accessToken = access,
            refreshToken = p.getString("refresh", "").orEmpty(),
            userId = id,
            email = p.getString("email", "").orEmpty(),
            displayName = p.getString("name", "").orEmpty(),
            isAdmin = p.getBoolean("is_admin", false),
        )
    }

    private fun saveSession(next: CloudSession) {
        session = next
        prefs?.edit()
            ?.putString("access", next.accessToken)
            ?.putString("refresh", next.refreshToken)
            ?.putString("user_id", next.userId)
            ?.putString("email", next.email)
            ?.putString("name", next.displayName)
            ?.putBoolean("is_admin", next.isAdmin)
            ?.apply()
    }

    private suspend fun callObject(
        path: String,
        body: JsonObject?,
        token: String? = null,
    ): JsonObject = call(path, body, token).jsonObject

    private suspend fun call(
        path: String,
        body: JsonObject?,
        token: String? = null,
        method: String = "POST",
    ): JsonElement = withContext(Dispatchers.IO) {
        val url = BuildConfig.SUPABASE_URL.trimEnd('/') + path
        val builder = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            .header("Accept", "application/json")
            .header("Authorization", "Bearer ${token ?: BuildConfig.SUPABASE_PUBLISHABLE_KEY}")
        if (method == "GET") {
            builder.get()
        } else {
            builder.post((body ?: buildJsonObject { }).toString().toRequestBody("application/json".toMediaType()))
        }
        val response = try {
            client.newCall(builder.build()).execute()
        } catch (e: IOException) {
            throw CloudException("تعذّر الاتصال بالخادم — تحقق من الإنترنت.")
        }
        response.use { res ->
            val text = res.body?.string().orEmpty()
            val parsed = runCatching { json.parseToJsonElement(text) }.getOrNull()
            if (!res.isSuccessful) {
                val payload = (parsed as? JsonObject)
                throw CloudException(translateError(payload, res.code))
            }
            parsed ?: throw CloudException("استجابة غير مفهومة من الخادم")
        }
    }

    private fun translateError(payload: JsonObject?, code: Int): String {
        val raw = payload?.let {
            it["error_description"]?.jsonPrimitive?.contentOrNull
                ?: it["msg"]?.jsonPrimitive?.contentOrNull
                ?: it["message"]?.jsonPrimitive?.contentOrNull
                ?: it["error"]?.jsonPrimitive?.contentOrNull
        }.orEmpty()
        return when {
            raw.contains("Invalid login credentials", true) -> "البريد الإلكتروني أو كلمة المرور غير صحيحة."
            raw.contains("Email not confirmed", true) -> "لم يُؤكَّد بريدك بعد — افتح رسالة التأكيد أو استخدم رمز التحقق."
            raw.contains("already registered", true) -> "هذا البريد مسجّل بالفعل — سجّل الدخول بدلًا من إنشاء حساب."
            raw.contains("Password should be", true) -> "كلمة المرور قصيرة — 8 أحرف على الأقل."
            raw.contains("For security purposes", true) || code == 429 -> "محاولات كثيرة — انتظر بضع ثوانٍ ثم أعد المحاولة."
            raw.contains("validate email", true) || raw.contains("invalid format", true) -> "صيغة البريد الإلكتروني غير صحيحة."
            raw.contains("User not found", true) -> "لا يوجد حساب بهذا البريد."
            raw.contains("expired", true) || raw.contains("invalid", true) -> "الرمز غير صالح أو منتهي — اطلب رمزًا جديدًا."
            raw.isNotBlank() -> raw
            else -> "تعذّر إكمال الطلب (رمز $code)."
        }
    }
}
