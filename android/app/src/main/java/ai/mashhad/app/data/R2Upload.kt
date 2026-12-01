package ai.mashhad.app.data

import ai.mashhad.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSink
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** رابط رفع موقّع قصير العمر يعيده عامل R2 بعد التحقق من أن الحساب مشرف. */
data class R2SignedUpload(
    val key: String,
    val uploadUrl: String,
    val publicUrl: String,
    val contentType: String,
    val expiresAt: Long,
)

/**
 * رفع الحلقات إلى Cloudflare R2 عبر عامل يوقّع الروابط.
 * المفتاح السري لا يوجد في التطبيق: العامل يحمله ويتحقق من دور المشرف.
 */
object R2Upload {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.MINUTES)
        .build()

    /** عنوان العامل كما ضُبط في البناء؛ فارغ يعني أن الرفع غير مفعّل بعد. */
    val endpoint: String get() = BuildConfig.R2_UPLOAD_ENDPOINT.trim().trimEnd('/')

    val configured: Boolean get() = endpoint.isNotBlank()

    /** نوع المحتوى من امتداد الملف؛ null يعني امتدادًا غير مدعوم. */
    fun contentTypeFor(fileName: String): String? = when (fileName.substringAfterLast('.', "").lowercase()) {
        "mp4", "m4v" -> "video/mp4"
        "mov" -> "video/quicktime"
        "mkv" -> "video/x-matroska"
        "webm" -> "video/webm"
        else -> null
    }

    /** يقرأ رد العامل ويصفّي الحقول المطلوبة قبل لمس الشبكة. */
    fun parseSigned(text: String): R2SignedUpload {
        val obj = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull()
            ?: throw CloudException("استجابة غير مفهومة من خدمة الرفع")
        val uploadUrl = obj["uploadUrl"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val publicUrl = obj["publicUrl"]?.jsonPrimitive?.contentOrNull.orEmpty()
        if (!uploadUrl.startsWith("https://") || !publicUrl.startsWith("https://")) {
            throw CloudException("خدمة الرفع لم تُرجع رابطًا صالحًا")
        }
        return R2SignedUpload(
            key = obj["key"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            uploadUrl = uploadUrl,
            publicUrl = publicUrl,
            contentType = obj["contentType"]?.jsonPrimitive?.contentOrNull ?: "video/mp4",
            expiresAt = obj["expiresAt"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 0L,
        )
    }

    /**
     * يرفع الملف ويعيد رابطه العام.
     * [onProgress] نسبة من 0 إلى 1، و[isCancelled] تُفحص بين الكتل لإيقاف الرفع.
     */
    suspend fun upload(
        file: File,
        seriesId: String,
        episodeNumber: Int,
        onProgress: (Float) -> Unit,
        isCancelled: () -> Boolean = { false },
    ): String {
        if (!configured) throw CloudException("خدمة الرفع غير مضبوطة في هذا الإصدار")
        if (!file.exists() || file.length() <= 0L) throw CloudException("ملف الفيديو فارغ أو غير موجود")
        val contentType = contentTypeFor(file.name)
            ?: throw CloudException("صيغة غير مدعومة: استخدم MP4 أو MKV أو WEBM أو MOV")

        var token = Cloud.validAccessToken()
            ?: throw Unauthorized()
        var signed = sign(token, file, seriesId, episodeNumber, contentType)

        repeat(2) {
            when (val code = put(signed, file, onProgress, isCancelled)) {
                null -> return signed.publicUrl
                401, 403 -> {
                    // الرابط أو الجلسة انتهت: جدّد الاثنين وأعد المحاولة مرة واحدة.
                    token = Cloud.validAccessToken(renew = true) ?: throw Unauthorized()
                    signed = sign(token, file, seriesId, episodeNumber, contentType)
                }
                else -> throw CloudException(describeUploadFailure(code))
            }
        }
        throw CloudException("تعذّر رفع الملف إلى R2 بعد محاولتين")
    }

    private suspend fun sign(
        token: String,
        file: File,
        seriesId: String,
        episodeNumber: Int,
        contentType: String,
    ): R2SignedUpload = withContext(Dispatchers.IO) {
        val body = buildJsonObject {
            put("seriesId", seriesId)
            put("n", episodeNumber)
            put("filename", file.name)
            put("size", file.length())
            put("contentType", contentType)
        }.toString().toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("$endpoint/sign")
            .header("Authorization", "Bearer $token")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            when {
                response.code == 401 -> throw Unauthorized()
                response.code == 403 -> throw CloudException(
                    errorText(text) ?: "هذا الحساب ليس مشرفًا",
                )
                !response.isSuccessful -> throw CloudException(
                    errorText(text) ?: "تعذّر تجهيز رابط الرفع (${response.code})",
                )
            }
            parseSigned(text)
        }
    }

    /** يعيد رمز HTTP عند الفشل، أو null عند النجاح. */
    private suspend fun put(
        signed: R2SignedUpload,
        file: File,
        onProgress: (Float) -> Unit,
        isCancelled: () -> Boolean,
    ): Int? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(signed.uploadUrl)
            .put(ProgressBody(file, signed.contentType.toMediaType(), onProgress, isCancelled))
            .build()
        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) null else response.code
        }
    }

    private fun describeUploadFailure(code: Int): String = when (code) {
        404 -> "مساحة التخزين غير موجودة — راجع إعدادات R2"
        413 -> "الملف أكبر من الحد المسموح في التخزين"
        in 500..599 -> "خدمة التخزين غير متاحة الآن ($code) — أعد المحاولة"
        else -> "تعذّر الرفع (HTTP $code)"
    }

    private fun errorText(text: String): String? {
        if (text.isBlank()) return null
        val obj = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull()
        return obj?.get("error")?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
    }
}

/** جسم طلب يقرأ الملف من القرص ويرسل التقدّم بين الكتل. */
private class ProgressBody(
    private val file: File,
    private val type: MediaType?,
    private val onProgress: (Float) -> Unit,
    private val isCancelled: () -> Boolean,
) : RequestBody() {
    override fun contentType(): MediaType? = type

    override fun contentLength(): Long = file.length()

    override fun writeTo(sink: BufferedSink) {
        val total = file.length().coerceAtLeast(1L)
        val buffer = ByteArray(256 * 1024)
        var sent = 0L
        var lastReported = 0f
        file.inputStream().use { input ->
            while (true) {
                if (isCancelled()) throw IOException("أُلغي الرفع")
                val read = input.read(buffer)
                if (read <= 0) break
                sink.write(buffer, 0, read)
                sent += read
                val progress = (sent.toFloat() / total).coerceIn(0f, 1f)
                if (progress - lastReported >= 0.005f) {
                    lastReported = progress
                    onProgress(progress)
                }
            }
        }
        onProgress(1f)
    }
}
