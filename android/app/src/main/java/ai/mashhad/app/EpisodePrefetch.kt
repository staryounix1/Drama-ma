package ai.mashhad.app

import android.content.Context
import android.net.Uri
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/** تحميل مسبق صامت للحلقة التالية في ذاكرة المشغّل نفسها. */
object EpisodePrefetch {
    private val executor = Executors.newSingleThreadExecutor()
    private val running = AtomicInteger(0)

    fun enqueue(context: Context, url: String) {
        if (running.get() >= 2) return
        val appContext = context.applicationContext
        running.incrementAndGet()
        executor.execute {
            var dataSource: CacheDataSource? = null
            try {
                val cache = PlayerCache.get(appContext)
                if (cache.isCached(url, 0, 1)) return@execute

                dataSource = CacheDataSource.Factory()
                    .setCache(cache)
                    .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
                    .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                    .createDataSource()

                CacheWriter(dataSource, DataSpec(Uri.parse(url)), null, null).cache()
            } catch (_: Exception) {
                // التحميل المسبق تحسين اختياري؛ الفشل لا يؤثر على التشغيل.
            } finally {
                runCatching { dataSource?.close() }
                running.decrementAndGet()
            }
        }
    }
}
