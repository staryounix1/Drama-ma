package ai.mashhad.app

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.Network
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * يفتح موقع مشهد داخل WebView ويحوّل تشغيل الحلقات إلى مشغّل ExoPlayer الأصلي
 * عبر الجسر window.MashhadNative.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var offlineView: View
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }

        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setBackgroundColor(Color.BLACK)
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
                    val url = request.url.toString()
                    if (url.startsWith(BuildConfig.SITE_URL) || url.startsWith("about:")) return false
                    runCatching { startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                    return true
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError,
                ) {
                    if (!request.isForMainFrame) return
                    showOffline()
                }

                override fun onPageFinished(view: WebView, url: String) {
                    offlineView.visibility = View.GONE
                    webView.visibility = View.VISIBLE
                }
            }
        }

        offlineView = buildOfflineView()
        root.addView(webView)
        root.addView(offlineView)
        setContentView(root)

        webView.loadUrl(BuildConfig.SITE_URL)
        watchConnectivity()
    }

    private fun buildOfflineView(): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#08080B"))
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setPadding(48, 48, 48, 48)
        }
        box.addView(TextView(this).apply {
            text = "لا يوجد اتصال بالإنترنت"
            setTextColor(Color.WHITE)
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        box.addView(TextView(this).apply {
            text = "تحقق من الشبكة ثم أعد المحاولة. المحتوى المشاهَد سابقًا يبقى في الذاكرة المؤقتة."
            setTextColor(Color.parseColor("#9A9AA8"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 24)
        })
        box.addView(Button(this).apply {
            text = "إعادة المحاولة"
            setOnClickListener {
                offlineView.visibility = View.GONE
                webView.visibility = View.VISIBLE
                webView.reload()
            }
        })
        return box
    }

    private fun showOffline() {
        offlineView.visibility = View.VISIBLE
        webView.visibility = View.GONE
    }

    private fun watchConnectivity() {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) = runOnUiThread { showOffline() }

            override fun onAvailable(network: Network) = runOnUiThread {
                if (offlineView.visibility != View.VISIBLE) return@runOnUiThread
                offlineView.visibility = View.GONE
                webView.visibility = View.VISIBLE
                webView.reload()
            }
        }
        networkCallback = callback
        runCatching { cm.registerDefaultNetworkCallback(callback) }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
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
}
