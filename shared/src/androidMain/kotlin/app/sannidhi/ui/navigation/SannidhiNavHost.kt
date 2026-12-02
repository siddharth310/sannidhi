package app.sannidhi.ui.navigation

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.sannidhi.shared.R
import app.sannidhi.content.ContentRepository
import app.sannidhi.di.AppContainer
import app.sannidhi.ui.home.HomeScreen
import app.sannidhi.ui.calendar.CalendarHomeScreen
import app.sannidhi.ui.calendar.GoodDayScreen
import app.sannidhi.ui.family.FamilyDayPage
import app.sannidhi.ui.family.FamilyListScreen
import app.sannidhi.ui.sankalpam.GroupPageScreen
import app.sannidhi.ui.sankalpam.JoinGroupScreen
import app.sannidhi.ui.sankalpam.WithOthersScreen
import app.sannidhi.ui.calendar.FindNakshatraScreen
import app.sannidhi.ui.puja.NaivedyamScreen
import app.sannidhi.ui.calendar.ObservanceScreen
import app.sannidhi.ui.puja.GodPageScreen
import app.sannidhi.ui.puja.GuidedPujaScreen
import app.sannidhi.ui.puja.PujaHomeScreen
import app.sannidhi.ui.puja.PujaPageScreen
import app.sannidhi.ui.stories.DeityStoriesScreen
import app.sannidhi.ui.stories.StoriesHomeScreen
import app.sannidhi.ui.stories.StoryPlayerScreen
import app.sannidhi.practice.Playback
import app.sannidhi.ui.shloka.ShlokaHomeScreen
import app.sannidhi.ui.sankalpam.CompletedJapamScreen
import app.sannidhi.ui.sankalpam.SankalpamHomeScreen
import app.sannidhi.ui.sankalpam.SankalpamPlayerScreen
import app.sannidhi.ui.sankalpam.StartJapamScreen
import app.sannidhi.ui.onboarding.OnboardingScreen
import app.sannidhi.ui.profile.AboutScreen
import app.sannidhi.ui.profile.LicencesScreen
import app.sannidhi.ui.profile.PrivacyScreen
import app.sannidhi.ui.profile.ProfileScreen
import app.sannidhi.ui.theme.Gold
import app.sannidhi.ui.theme.Ink
import app.sannidhi.ui.theme.Ivory
import app.sannidhi.ui.theme.Maroon
import app.sannidhi.ui.theme.Surface
import androidx.compose.foundation.background
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object OnboardingRoute
@Serializable data object ProfileRoute
@Serializable data object AboutRoute
@Serializable data object LicencesRoute
@Serializable data object PrivacyRoute
@Serializable data object PujaRoute
@Serializable data class PujaGodRoute(val deity: String)
@Serializable data class FestivalRoute(val festivalId: String)
@Serializable data object GoodDayRoute
@Serializable data class FamilyRoute(val birthPersonId: String = "")
@Serializable data class FamilyDayRoute(val dayId: String)
@Serializable data object WithOthersRoute
@Serializable data object JoinGroupRoute
@Serializable data class GroupPageRoute(val groupId: String)
@Serializable data class PujaIdRoute(val pujaId: String)
@Serializable data class PujaGuidedRoute(val pujaId: String)
@Serializable data object CalendarRoute
@Serializable data class FindNakshatraRoute(val fromMasam: Boolean = false)
@Serializable data class CalendarObsRoute(val obsId: String)
@Serializable data class NaivedyamRoute(val itemId: String)
@Serializable data object ShlokaRoute
@Serializable data object SankalpamRoute
@Serializable data class SankalpamNewRoute(val textId: String = "", val goal: Int = -1, val days: Int = -1)
@Serializable data class SankalpamPlayRoute(val id: String)
@Serializable data class SankalpamDoneRoute(val id: String)
@Serializable data object StoriesRoute
@Serializable data class StoriesGodRoute(val deity: String)
@Serializable data class StoryRoute(
    val storyId: String,
    val series: String = "",
    val part: Int = 0,
    val beat: Int = 0,
    val origin: String = "",
)

@Composable
fun SannidhiNavHost(container: AppContainer) {
    val settings by container.settingsStore.settings.collectAsState(initial = null)
    val current = settings
    if (current == null) {
        Box(Modifier.fillMaxSize().background(Ivory))
        return
    }
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val repo: ContentRepository = container.contentRepository
    LaunchedEffect(current.debugToday) {
        runCatching { container.practiceRepository.closeExpired(current.today()) }
    }
    fun home() {
        nav.navigate(HomeRoute) {
            popUpTo(HomeRoute) { inclusive = false }
            launchSingleTop = true
        }
    }
    val context = LocalContext.current
    val now by Playback.now.collectAsState()
    val here by nav.currentBackStackEntryAsState()
    val showBar = now != null && here?.destination?.route?.contains("SankalpamPlay") != true
    Box(Modifier.fillMaxSize()) {
    NavHost(
        navController = nav,
        startDestination = if (current.onboarded) HomeRoute else OnboardingRoute,
        modifier = Modifier.fillMaxSize().padding(bottom = if (showBar) 88.dp else 0.dp),
    ) {
        composable<HomeRoute> {
            HomeScreen(
                store = container.settingsStore,
                settings = current,
                repository = repo,
                practice = container.practiceRepository,
                household = container.household,
                onProfile = { nav.navigate(ProfileRoute) },
                onPuja = { nav.navigate(PujaRoute) },
                onCalendar = { nav.navigate(CalendarRoute) },
                onSankalpam = { nav.navigate(SankalpamRoute) },
                onShloka = { nav.navigate(ShlokaRoute) },
                onStories = { nav.navigate(StoriesRoute) },
                onOpenPuja = { id -> nav.navigate(PujaIdRoute(id)) },
                onOpenFestival = { id -> nav.navigate(FestivalRoute(id)) },
                onFamily = { nav.navigate(FamilyRoute()) },
                onGoodDay = { nav.navigate(GoodDayRoute) },
            )
        }
        composable<OnboardingRoute> {
            OnboardingScreen(
                repository = repo,
                store = container.settingsStore,
                lang = current.lang,
                onFinished = {
                    nav.navigate(HomeRoute) {
                        popUpTo(OnboardingRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(
                settings = current,
                repository = repo,
                store = container.settingsStore,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onDeleted = {
                    scope.launch {
                        container.clearPersonalData()
                        nav.navigate(OnboardingRoute) {
                            popUpTo(HomeRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onFindNakshatra = { nav.navigate(FindNakshatraRoute(fromMasam = false)) },
                onAbout = { nav.navigate(AboutRoute) },
                onLicences = { nav.navigate(LicencesRoute) },
                onPrivacy = { nav.navigate(PrivacyRoute) },
                onFamily = { nav.navigate(FamilyRoute()) },
            )
        }
        composable<AboutRoute> {
            AboutScreen(repo, { nav.popBackStack() }, { home() })
        }
        composable<LicencesRoute> {
            LicencesScreen({ nav.popBackStack() }, { home() })
        }
        composable<PrivacyRoute> {
            PrivacyScreen({ nav.popBackStack() }, { home() })
        }
        composable<FindNakshatraRoute> { entry ->
            val route = entry.toRoute<FindNakshatraRoute>()
            FindNakshatraScreen(
                settings = current,
                store = container.settingsStore,
                repository = repo,
                fromMasam = route.fromMasam,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onSaved = { nav.popBackStack() },
            )
        }
        composable<PujaRoute> {
            PujaHomeScreen(
                settings = current,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onDeity = { deity -> nav.navigate(PujaGodRoute(deity)) },
                onOpenPuja = { id -> nav.navigate(PujaIdRoute(id)) },
                onFestival = { nav.navigate(FestivalRoute(it)) },
            )
        }
        composable<PujaGodRoute> { entry ->
            val route = entry.toRoute<PujaGodRoute>()
            GodPageScreen(
                deityId = route.deity,
                settings = current,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onPuja = { pujaId -> nav.navigate(PujaIdRoute(pujaId)) },
                onStories = { nav.navigate(StoriesGodRoute(route.deity)) },
                onStory = { nav.navigate(StoryRoute(storyId = it)) },
                onFestival = { nav.navigate(FestivalRoute(it)) },
                onChant = { nav.navigate(SankalpamNewRoute(textId = it)) },
                onListen = { nav.navigate(ShlokaRoute) },
            )
        }
        composable<FestivalRoute> { entry ->
            val route = entry.toRoute<FestivalRoute>()
            app.sannidhi.ui.v4.FestivalPage(
                festivalId = route.festivalId,
                settings = current,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onStory = { nav.navigate(StoryRoute(storyId = it)) },
                onStartPuja = { nav.navigate(PujaGuidedRoute(it)) },
            )
        }
        composable<PujaIdRoute> { entry ->
            val route = entry.toRoute<PujaIdRoute>()
            PujaPageScreen(
                pujaId = route.pujaId,
                settings = current,
                store = container.settingsStore,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onGuided = { nav.navigate(PujaGuidedRoute(route.pujaId)) },
                onProfile = { nav.navigate(ProfileRoute) },
                onNaivedyam = { nav.navigate(NaivedyamRoute(it)) },
                onKatha = { ids, part, beat -> openKatha(nav, ids, part, beat, "puja") },
                onKathaHandsFree = { ids, part, beat -> openKatha(nav, ids, part, beat, "puja-handsfree") },
            )
        }
        composable<PujaGuidedRoute> { entry ->
            val route = entry.toRoute<PujaGuidedRoute>()
            GuidedPujaScreen(
                pujaId = route.pujaId,
                settings = current,
                store = container.settingsStore,
                repository = repo,
                onClose = { nav.popBackStack() },
                onNaivedyam = { nav.navigate(NaivedyamRoute(it)) },
                onKatha = { ids, part, beat -> openKatha(nav, ids, part, beat, "puja") },
                onKathaHandsFree = { ids, part, beat -> openKatha(nav, ids, part, beat, "puja-handsfree") },
            )
        }
        composable<CalendarRoute> {
            CalendarHomeScreen(
                settings = current,
                store = container.settingsStore,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onObservance = { obsId ->
                    scope.launch {
                        if (repo.festival(obsId) != null) nav.navigate(FestivalRoute(obsId))
                        else nav.navigate(CalendarObsRoute(obsId))
                    }
                },
                onFindNakshatra = { nav.navigate(FindNakshatraRoute(fromMasam = true)) },
                onGoodDay = { nav.navigate(GoodDayRoute) },
                onFamily = { nav.navigate(FamilyRoute()) },
            )
        }
        composable<GoodDayRoute> {
            val people by container.household.people().collectAsState(initial = emptyList())
            GoodDayScreen(
                settings = current,
                repository = repo,
                people = people,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onAddStar = { nav.navigate(FindNakshatraRoute(fromMasam = false)) },
                onOpenBirth = { nav.navigate(FamilyRoute(birthPersonId = it)) },
            )
        }
        composable<FamilyRoute> { entry ->
            val route = entry.toRoute<FamilyRoute>()
            FamilyListScreen(
                settings = current,
                repository = repo,
                household = container.household,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onPerson = {},
                onWish = { nav.navigate(FamilyDayRoute(it)) },
                birthPersonId = route.birthPersonId,
            )
        }
        composable<FamilyDayRoute> { entry ->
            val route = entry.toRoute<FamilyDayRoute>()
            FamilyDayPage(
                dayId = route.dayId,
                settings = current,
                repository = repo,
                household = container.household,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onWish = {},
            )
        }
        composable<WithOthersRoute> {
            WithOthersScreen(
                settings = current,
                store = container.settingsStore,
                repository = repo,
                household = container.household,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onReady = { nav.navigate(GroupPageRoute(it)) },
            )
        }
        composable<JoinGroupRoute> {
            JoinGroupScreen(
                store = container.settingsStore,
                household = container.household,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onOpen = { nav.navigate(GroupPageRoute(it)) },
            )
        }
        composable<GroupPageRoute> { entry ->
            val route = entry.toRoute<GroupPageRoute>()
            GroupPageScreen(
                groupId = route.groupId,
                settings = current,
                household = container.household,
                practice = container.practiceRepository,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onChant = { nav.navigate(SankalpamPlayRoute(it)) },
            )
        }
        composable<CalendarObsRoute> { entry ->
            val route = entry.toRoute<CalendarObsRoute>()
            ObservanceScreen(
                obsId = route.obsId,
                settings = current,
                store = container.settingsStore,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onPuja = { pujaId -> nav.navigate(PujaIdRoute(pujaId)) },
                onStory = { storyId -> nav.navigate(StoryRoute(storyId)) },
                onNaivedyam = { itemId -> nav.navigate(NaivedyamRoute(itemId)) },
                onKatha = { ids, part, beat -> openKatha(nav, ids, part, beat, "observance") },
            )
        }
        composable<NaivedyamRoute> { entry ->
            val route = entry.toRoute<NaivedyamRoute>()
            NaivedyamScreen(
                itemId = route.itemId,
                settings = current,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onObservance = { nav.navigate(CalendarObsRoute(it)) },
                onPuja = { nav.navigate(PujaIdRoute(it)) },
            )
        }
        composable<ShlokaRoute> {
            ShlokaHomeScreen(
                settings = current,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onText = { nav.navigate(SankalpamNewRoute(textId = it)) },
            )
        }
        composable<SankalpamRoute> {
            SankalpamHomeScreen(
                settings = current,
                store = container.settingsStore,
                repository = repo,
                practice = container.practiceRepository,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onPlay = { nav.navigate(SankalpamPlayRoute(it)) },
                onDone = { nav.navigate(SankalpamDoneRoute(it)) },
                onNew = { nav.navigate(SankalpamNewRoute()) },
                onWithOthers = { nav.navigate(WithOthersRoute) },
                onHaveCode = { nav.navigate(JoinGroupRoute) },
            )
        }
        composable<SankalpamNewRoute> { entry ->
            val route = entry.toRoute<SankalpamNewRoute>()
            StartJapamScreen(
                settings = current,
                repository = repo,
                practice = container.practiceRepository,
                prefillTextId = route.textId,
                prefillGoal = route.goal,
                prefillDays = route.days,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onStarted = { id ->
                    nav.navigate(SankalpamPlayRoute(id)) {
                        popUpTo<SankalpamNewRoute> { inclusive = true }
                    }
                },
            )
        }
        composable<SankalpamPlayRoute> { entry ->
            val route = entry.toRoute<SankalpamPlayRoute>()
            SankalpamPlayerScreen(
                id = route.id,
                settings = current,
                repository = repo,
                practice = container.practiceRepository,
                onBack = { nav.popBackStack() },
            )
        }
        composable<SankalpamDoneRoute> { entry ->
            val route = entry.toRoute<SankalpamDoneRoute>()
            CompletedJapamScreen(
                id = route.id,
                settings = current,
                repository = repo,
                practice = container.practiceRepository,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onStartAgain = { textId, goal, days ->
                    nav.navigate(SankalpamNewRoute(textId, goal, days))
                },
            )
        }
        composable<StoriesRoute> {
            StoriesHomeScreen(
                settings = current,
                store = container.settingsStore,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onDeity = { nav.navigate(StoriesGodRoute(it)) },
                onKatha = { ids, part, beat -> openKatha(nav, ids, part, beat, "") },
            )
        }
        composable<StoriesGodRoute> { entry ->
            val route = entry.toRoute<StoriesGodRoute>()
            DeityStoriesScreen(
                deityId = route.deity,
                settings = current,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onStory = { nav.navigate(StoryRoute(it)) },
            )
        }
        composable<StoryRoute> { entry ->
            val route = entry.toRoute<StoryRoute>()
            StoryPlayerScreen(
                storyId = route.storyId,
                settings = current,
                store = container.settingsStore,
                repository = repo,
                onBack = { nav.popBackStack() },
                onHome = { home() },
                onPuja = { nav.navigate(PujaIdRoute(it)) },
                onBackToStories = { deity ->
                    nav.navigate(StoriesGodRoute(deity)) {
                        popUpTo(route) { inclusive = true }
                    }
                },
                series = route.series.split(",").filter { it.isNotBlank() },
                startPart = route.part,
                startBeat = route.beat,
                origin = route.origin,
            )
        }
    }
        val playing = now
        if (showBar && playing != null) {
            NowPlayingBar(
                title = playing.title,
                playing = playing.playing,
                modifier = Modifier.align(Alignment.BottomCenter),
                onOpen = { nav.navigate(SankalpamPlayRoute(playing.sankalpamId)) },
                onToggle = {
                    if (playing.playing) Playback.pause() else Playback.play(context)
                },
            )
        }
    }
}

@Composable
private fun NowPlayingBar(
    title: String,
    playing: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Gold, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            title,
            color = Ink,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Text(
            stringResource(if (playing) R.string.pause_label else R.string.play_label),
            color = Maroon,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .heightIn(min = 56.dp)
                .clickable(onClick = onToggle)
                .padding(vertical = 16.dp),
        )
    }
}

private fun openKatha(
    nav: androidx.navigation.NavHostController,
    ids: List<String>,
    part: Int,
    beat: Int,
    origin: String,
) {
    if (ids.isEmpty()) return
    val safe = part.coerceIn(0, ids.lastIndex)
    nav.navigate(StoryRoute(ids[safe], ids.joinToString(","), safe, beat, origin))
}
