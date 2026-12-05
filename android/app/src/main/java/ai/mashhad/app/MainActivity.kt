package ai.mashhad.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ai.mashhad.app.data.App
import ai.mashhad.app.data.Cloud
import ai.mashhad.app.data.Episode
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.episodes
import ai.mashhad.app.data.forViewers
import ai.mashhad.app.ui.ContentState
import ai.mashhad.app.ui.theme.Cairo
import ai.mashhad.app.ui.theme.Gold
import ai.mashhad.app.ui.theme.Ink
import ai.mashhad.app.ui.theme.MashhadTheme
import ai.mashhad.app.ui.theme.Muted
import ai.mashhad.app.ui.theme.Rose
import ai.mashhad.app.ui.theme.RoseSoft
import ai.mashhad.app.ui.theme.Surface1
import ai.mashhad.app.ui.theme.Line
import ai.mashhad.app.ui.viewer.AccountScreen
import ai.mashhad.app.ui.viewer.AuthScreen
import ai.mashhad.app.ui.viewer.ExploreScreen
import ai.mashhad.app.ui.viewer.HomeScreen
import ai.mashhad.app.ui.viewer.LibraryScreen
import ai.mashhad.app.ui.viewer.PaywallScreen
import ai.mashhad.app.ui.viewer.RechargeScreen
import ai.mashhad.app.ui.viewer.SearchScreen
import ai.mashhad.app.ui.viewer.SeriesScreen
import ai.mashhad.app.admin.AdminRoot

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        App.init(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MashhadTheme { MashhadApp() }
            }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "الرئيسية", Icons.Filled.Home),
    Tab("explore", "استكشاف", Icons.Filled.GridView),
    Tab("search", "بحث", Icons.Filled.Search),
    Tab("library", "مكتبتي", Icons.Filled.Bookmark),
    Tab("me", "حسابي", Icons.Filled.AccountCircle),
)

fun playEpisode(context: Context, series: Series, episode: Episode) {
    val eps = series.episodes()
    val next = eps.firstOrNull { it.n == episode.n + 1 }
    context.startActivity(
        Intent(context, PlayerActivity::class.java)
            .putExtra(PlayerActivity.EXTRA_URL, episode.clip)
            .putExtra(PlayerActivity.EXTRA_TITLE, episode.title)
            .putExtra(PlayerActivity.EXTRA_EPISODE, episode.n)
            .putExtra(PlayerActivity.EXTRA_SERIES, series.id)
            .putExtra(PlayerActivity.EXTRA_SERIES_TITLE, series.title)
            .putExtra(PlayerActivity.EXTRA_GENRE, series.genres.firstOrNull().orEmpty())
            .putExtra(PlayerActivity.EXTRA_TOTAL, series.episodeCount)
            .putStringArrayListExtra(
                PlayerActivity.EXTRA_TAGS,
                ArrayList(series.tags.ifEmpty { series.genres }.take(3)),
            )
            .putExtra(PlayerActivity.EXTRA_DESC, series.synopsis)
            .putExtra(PlayerActivity.EXTRA_VIP, episode.vip)
            .putExtra(
                PlayerActivity.EXTRA_NEXT_AT,
                series.videos.firstOrNull { it.n == episode.n + 1 }?.publishAt,
            )
            .apply {
                if (next != null) {
                    putExtra(PlayerActivity.EXTRA_NEXT_URL, next.clip)
                    putExtra(PlayerActivity.EXTRA_NEXT_NUMBER, next.n)
                    putExtra(PlayerActivity.EXTRA_NEXT_TITLE, next.title)
                }
            },
    )
}

@Composable
fun MashhadApp() {
    val nav = rememberNavController()
    val content: ContentState = viewModel()
    val context = LocalContext.current
    val store = App.store
    val site = content.site?.forViewers()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "home"
    val showTabs = route in tabs.map { it.route }

    LaunchedEffect(Unit) { Cloud.restore(context) }

    if (!Cloud.ready) {
        Box(Modifier.fillMaxSize().background(Ink), contentAlignment = Alignment.Center) {
            ai.mashhad.app.ui.LoadingState()
        }
        return
    }
    if (Cloud.configured && Cloud.session == null && !store.guestMode) {
        AuthScreen(
            onSignedIn = { store.leaveGuest() },
            onGuest = { store.continueAsGuest() },
        )
        return
    }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            if (showTabs) BottomTabs(nav, route)
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(bottom = if (showTabs) padding.calculateBottomPadding() else 0.dp)) {
            when {
                site == null && content.loading -> ai.mashhad.app.ui.LoadingState()
                site == null -> ai.mashhad.app.ui.ErrorState(
                    message = content.error ?: "لا يوجد اتصال",
                    onRetry = { content.load(true) },
                )
                else -> NavHost(navController = nav, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            site = site,
                            store = store,
                            onOpenSeries = { nav.navigate("series/$it") },
                            onPlay = { series, ep ->
                                if (ep.locked && !store.isUnlocked(series.id, ep.n) && !store.vipActive) {
                                    nav.navigate("paywall/${series.id}/${ep.n}")
                                } else {
                                    playEpisode(context, series, ep)
                                }
                            },
                            onExplore = { nav.navigate("explore") },
                            onRecharge = { nav.navigate("recharge") },
                            onSearch = { nav.navigate("search") },
                        )
                    }
                    composable("series/{id}") { entry ->
                        val id = entry.arguments?.getString("id").orEmpty()
                        val series = site.series.firstOrNull { it.id == id }
                        if (series == null) {
                            ai.mashhad.app.ui.ErrorState("لم نجد هذا المسلسل", onRetry = { nav.popBackStack() })
                        } else {
                            SeriesScreen(
                                series = series,
                                store = store,
                                onBack = { nav.popBackStack() },
                                onPlay = { ep ->
                                    if (ep.locked && !store.isUnlocked(series.id, ep.n) && !store.vipActive) {
                                        nav.navigate("paywall/${series.id}/${ep.n}")
                                    } else {
                                        playEpisode(context, series, ep)
                                    }
                                },
                                onVip = { nav.navigate("recharge") },
                                onRecharge = { nav.navigate("recharge") },
                                allSeries = site.series,
                                onOpenSeries = { nav.navigate("series/$it") },
                            )
                        }
                    }
                    composable("explore") {
                        ExploreScreen(
                            series = site.series,
                            onOpen = { nav.navigate("series/$it") },
                            onSearch = { nav.navigate("search") },
                            coin = store.coins,
                            vip = store.vipActive,
                            onRecharge = { nav.navigate("recharge") },
                        )
                    }
                    composable("search") {
                        SearchScreen(
                            series = site.series,
                            onOpen = { nav.navigate("series/$it") },
                            onBack = { nav.popBackStack() },
                            showBack = false,
                        )
                    }
                    composable("recharge") {
                        RechargeScreen(
                            store = store,
                            site = site,
                            onBack = { nav.popBackStack() },
                        )
                    }
                    composable("paywall/{id}/{n}") { entry ->
                        val id = entry.arguments?.getString("id").orEmpty()
                        val n = entry.arguments?.getString("n")?.toIntOrNull() ?: 1
                        val series = site.series.firstOrNull { it.id == id }
                        val ep = series?.episodes()?.firstOrNull { it.n == n }
                        if (series == null || ep == null) {
                            ai.mashhad.app.ui.ErrorState("الحلقة غير متوفرة", onRetry = { nav.popBackStack() })
                        } else {
                            PaywallScreen(
                                series = series,
                                episode = ep,
                                store = store,
                                onBack = { nav.popBackStack() },
                                onUnlocked = { playEpisode(context, series, ep) },
                                onVip = { nav.navigate("recharge") },
                            )
                        }
                    }
                    composable("me") {
                        val scope = rememberCoroutineScope()
                        LaunchedEffect(Unit) { Cloud.refreshProfile() }
                        AccountScreen(
                            store = store,
                            site = site,
                            onLibrary = { nav.navigate("library") },
                            onRecharge = { nav.navigate("recharge") },
                            onAdmin = { nav.navigate("admin") },
                            isAdmin = Cloud.session?.isAdmin == true,
                            accountEmail = Cloud.session?.email,
                            cloudCoins = Cloud.cloudCoins,
                            bonusGranted = Cloud.bonusGranted,
                            profileIssue = Cloud.profileIssue,
                            onSignIn = { store.leaveGuest() },
                            onSignOut = { Cloud.signOut() },
                            onRetryProfile = { scope.launch { Cloud.refreshProfile() } },
                        )
                    }
                    composable("library") {
                        LibraryScreen(
                            site = site,
                            store = store,
                            onOpen = { nav.navigate("series/$it") },
                            onPlay = { series, ep -> playEpisode(context, series, ep) },
                            onExplore = { nav.navigate("explore") },
                        )
                    }
                    composable("admin") {
                        AdminRoot(
                            site = content.site!!,
                            onBack = { nav.popBackStack() },
                            onSiteChanged = { content.load(true) },
                            isAdmin = Cloud.session?.isAdmin == true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomTabs(nav: NavHostController, current: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Surface1.copy(alpha = 0.97f))
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            val selected = current == tab.route
            Column(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .clickable {
                        if (!selected) nav.navigate(tab.route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    tab.icon,
                    tab.label,
                    tint = if (selected) Rose else Muted,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    tab.label,
                    fontFamily = Cairo,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) RoseSoft else Muted,
                )
            }
        }
    }
}
