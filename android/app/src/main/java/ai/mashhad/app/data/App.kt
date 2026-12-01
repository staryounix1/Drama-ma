package ai.mashhad.app.data

import android.content.Context

object App {
    lateinit var site: SiteRepository
        private set
    lateinit var session: Session
        private set
    lateinit var store: UserStore
        private set

    fun init(context: Context) {
        if (::site.isInitialized) return
        val app = context.applicationContext
        site = SiteRepository(app.filesDir) {
            runCatching {
                app.assets.open("site.json").bufferedReader().use { it.readText() }
            }.getOrNull()
        }
        session = Session(site, app)
        store = UserStore(app)
    }
}
