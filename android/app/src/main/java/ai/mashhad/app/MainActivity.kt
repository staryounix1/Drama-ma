package ai.mashhad.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.Network
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * يفتح موقع مشهد داخل WebView ويحوّل تشغيل الحلقات إلى مشغّل ExoPlayer الأصلي
 * عبر الجسر window.MashhadNative.
 *
 * الشاشة لا تبقى سوداء أبدًا: أثناء التحميل تظهر شاشة انتظار، وإذا فشل عنوان
 * الموقع أو لم يكن مضبوطًا تظهر شاشة خطأ فيها حقل لإدخال الرابط وحفظه.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var loadingView: View
    private lateinit var errorView: View
    private lateinit var errorMessage: TextView
    private lateinit var urlField: EditText
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private var pageLoaded = false
    private var loadFailed = false
    private var loadToken = 0
    private var currentHost: String? = null

    private val prefs by lazy { getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = buildWebView()
        loadingView = buildLoadingView()
        errorView = buildErrorView()

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        root.addView(webView)
        root.addView(loadingView)
        root.addView(errorView)
        setContentView(root)

        val startUrl = savedUrl()
        if (startUrl.isBlank()) {
            showError("اختر رابط موقع «مشهد» ليُفتح داخل التطبيق. لن تحتاج لإدخاله مرة أخرى بعد ذلك.")
        } else {
            openSite(startUrl)
        }
        watchConnectivity()
    }

    // ---------------------------------------------------------------- الواجهة

    @SuppressLint("SetJavaScriptEnabled")
    private fun buildWebView(): WebView = WebView(this).apply {
        layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        setBackgroundColor(Color.BLACK)
        visibility = View.GONE
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            userAgentString = "$userAgentString MashhadApp/1.0"
        }
        addJavascriptInterface(NativeBridge(), "MashhadNative")
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url
                if (url.host != null && url.host == currentHost) return false
                return openExternally(url)
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError,
            ) {
                if (!request.isForMainFrame) return
                loadFailed = true
                showError("تعذّر الوصول إلى الموقع. تحقّق من الرابط أو من اتصال الإنترنت.")
            }

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                errorResponse: WebResourceResponse,
            ) {
                if (!request.isForMainFrame) return
                loadFailed = true
                showError("الموقع أعاد خطأ ${errorResponse.statusCode}. تحقّق من الرابط.")
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (loadFailed) return
                pageLoaded = true
                showWebView()
            }
        }
    }

    private fun buildLoadingView(): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }
        box.addView(TextView(this).apply {
            text = "مشهد"
            setTextColor(Color.parseColor("#E5484D"))
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        box.addView(ProgressBar(this).apply {
            indeterminateTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E5484D"))
            val params = LinearLayout.LayoutParams(dp(32), dp(32))
            params.topMargin = dp(24)
            layoutParams = params
        })
        box.addView(TextView(this).apply {
            text = "جارٍ التحميل…"
            setTextColor(Color.parseColor("#9A9AA8"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, 0)
        })
        return box
    }

    private fun buildErrorView(): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#08080B"))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setPadding(dp(28), dp(28), dp(28), dp(28))
            visibility = View.GONE
        }
        box.addView(TextView(this).apply {
            text = "مشهد"
            setTextColor(Color.parseColor("#E5484D"))
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        errorMessage = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(20))
        }
        box.addView(errorMessage)
        urlField = EditText(this).apply {
            hint = "https://example.com"
            setHintTextColor(Color.parseColor("#6E6E7A"))
            setTextColor(Color.WHITE)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            maxLines = 1
            setSingleLine(true)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141419"))
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.parseColor("#3A3A46"))
            }
        }
        box.addView(urlField, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))
        box.addView(Button(this).apply {
            text = "فتح الموقع"
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E5484D"))
                cornerRadius = dp(12).toFloat()
            }
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            params.topMargin = dp(16)
            layoutParams = params
            setOnClickListener {
                val typed = urlField.text.toString()
                val url = normalizeUrl(typed)
                if (url == null) {
                    errorMessage.text = "الرابط غير صالح. اكتب رابطًا يبدأ بـ https://"
                } else {
                    openSite(url)
                }
            }
        })
        box.addView(TextView(this).apply {
            text = "يُحفظ الرابط في التطبيق، ويفتح تلقائيًا في كل مرة."
            setTextColor(Color.parseColor("#6E6E7A"))
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, 0)
        })
        return box
    }

    private fun showLoading() {
        errorView.visibility = View.GONE
        webView.visibility = View.GONE
        loadingView.visibility = View.VISIBLE
    }

    private fun showWebView() {
        loadingView.visibility = View.GONE
        errorView.visibility = View.GONE
        webView.visibility = View.VISIBLE
    }

    private fun showError(message: String) {
        errorMessage.text = message
        if (urlField.text.isNullOrBlank()) urlField.setText(savedUrl())
        urlField.setSelection(urlField.text.length)
        loadingView.visibility = View.GONE
        webView.visibility = View.GONE
        errorView.visibility = View.VISIBLE
    }

    // ---------------------------------------------------------------- التحميل

    private fun openSite(url: String) {
        prefs.edit().putString(KEY_SITE_URL, url).apply()
        currentHost = Uri.parse(url).host
        pageLoaded = false
        loadFailed = false
        showLoading()
        webView.loadUrl(url)
        startWatchdog()
    }

    private fun startWatchdog() {
        val token = ++loadToken
        webView.postDelayed({
            if (token == loadToken && !pageLoaded && !loadFailed) {
                loadFailed = true
                showError("تأخر تحميل الموقع. تحقّق من الرابط واتصال الإنترنت ثم أعد المحاولة.")
            }
        }, LOAD_TIMEOUT_MS)
    }

    private fun savedUrl(): String =
        prefs.getString(KEY_SITE_URL, null)?.trim().orEmpty()
            .ifBlank { BuildConfig.SITE_URL.trim() }

    private fun normalizeUrl(raw: String): String? {
        var value = raw.trim()
        if (value.isEmpty()) return null
        if (!value.startsWith("http://") && !value.startsWith("https://")) {
            value = "https://$value"
        }
        val parsed = runCatching { Uri.parse(value) }.getOrNull() ?: return null
        val host = parsed.host ?: return null
        val scheme = parsed.scheme ?: return null
        if (scheme != "http" && scheme != "https") return null
        if (host.isBlank()) return null
        return value
    }

    private fun openExternally(uri: Uri): Boolean {
        val scheme = uri.scheme ?: return false
        if (scheme != "http" && scheme != "https") return false
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
        return true
    }

    private fun watchConnectivity() {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) = runOnUiThread {
                if (!pageLoaded) showError("لا يوجد اتصال بالإنترنت. سيُعاد المحاولة عند عودة الشبكة.")
            }

            override fun onAvailable(network: Network) = runOnUiThread {
                if (pageLoaded || loadingView.visibility == View.VISIBLE) return@runOnUiThread
                val url = savedUrl()
                if (url.isNotBlank()) openSite(url)
            }
        }
        networkCallback = callback
        runCatching { cm.registerDefaultNetworkCallback(callback) }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onBackPressed() {
        if (webView.visibility == View.VISIBLE && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        networkCallback?.let { callback ->
            getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(callback)
        }
        webView.destroy()
        super.onDestroy()
    }

    inner class NativeBridge {
        @JavascriptInterface
        fun isNative(): Boolean = true

        @JavascriptInterface
        fun play(url: String, title: String, episode: Int) {
            if (!isPlayableUrl(url)) return
            runOnUiThread {
                startActivity(
                    Intent(this@MainActivity, PlayerActivity::class.java).apply {
                        putExtra(PlayerActivity.EXTRA_URL, url)
                        putExtra(PlayerActivity.EXTRA_TITLE, title)
                        putExtra(PlayerActivity.EXTRA_EPISODE, episode)
                    },
                )
            }
        }

        @JavascriptInterface
        fun prefetch(url: String) {
            if (!isPlayableUrl(url)) return
            EpisodePrefetch.enqueue(this@MainActivity, url)
        }

        private fun isPlayableUrl(url: String): Boolean {
            val isHttp = url.startsWith("https://") ||
                (url.startsWith("http://") && BuildConfig.DEBUG)
            val hasVideoExtension = url.substringBefore('?').let { path ->
                path.endsWith(".mp4") || path.endsWith(".webm") || path.endsWith(".m3u8") ||
                    path.endsWith(".mpd")
            }
            return isHttp && hasVideoExtension
        }
    }

    companion object {
        private const val PREFS_NAME = "mashhad"
        private const val KEY_SITE_URL = "site_url"
        private const val LOAD_TIMEOUT_MS = 15_000L
    }
}
