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
        site = SiteRepository(app)
        session = Session(app)
        store = UserStore(app)
    }
}
