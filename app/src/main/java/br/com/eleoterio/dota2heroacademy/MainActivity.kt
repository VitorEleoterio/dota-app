package br.com.eleoterio.dota2heroacademy

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.eleoterio.dota2heroacademy.ui.DotaViewModel
import br.com.eleoterio.dota2heroacademy.ui.home.HomeScreen
import br.com.eleoterio.dota2heroacademy.ui.opening.OpeningScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.AnalysisScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.BuilderScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.HeroDetailScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.HeroesScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.HistoryScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.MetaScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.ProfileScreen
import br.com.eleoterio.dota2heroacademy.ui.screens.TeamsScreen
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaHeroAcademyTheme
import br.com.eleoterio.dota2heroacademy.domain.model.SavedTeamDraft

private sealed class AppRoute {
    data object Home : AppRoute()
    data object Heroes : AppRoute()
    data class HeroDetail(
        val heroName: String,
        val returnRoute: AppRoute = Heroes
    ) : AppRoute()
    data class History(
        val heroName: String,
        val returnRoute: HeroDetail
    ) : AppRoute()
    data object Meta : AppRoute()
    data object Teams : AppRoute()
    data object Builder : AppRoute()
    data object Profile : AppRoute()
    data class Analysis(val teamAIds: List<Int>, val teamBIds: List<Int>) : AppRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val dotaViewModel: DotaViewModel = viewModel(
                factory = (application as DotaApplication).viewModelFactory
            )
            val dotaState by dotaViewModel.state.collectAsStateWithLifecycle()
            DotaHeroAcademyTheme {
                var showOpening by remember { mutableStateOf(true) }
                var route by remember { mutableStateOf<AppRoute>(AppRoute.Home) }
                var draftToLoad by remember { mutableStateOf<SavedTeamDraft?>(null) }
                val stateHolder = rememberSaveableStateHolder()

                val navigateTab: (Int) -> Unit = { tab ->
                    route = when (tab) {
                        0 -> AppRoute.Home
                        1 -> AppRoute.Heroes
                        2 -> AppRoute.Teams
                        else -> AppRoute.Profile
                    }
                }

                BackHandler(enabled = !showOpening && route != AppRoute.Home) {
                    route = when (val current = route) {
                        is AppRoute.History -> current.returnRoute
                        is AppRoute.HeroDetail -> current.returnRoute
                        is AppRoute.Analysis -> AppRoute.Builder
                        AppRoute.Builder -> AppRoute.Teams
                        else -> AppRoute.Home
                    }
                }

                if (showOpening) {
                    OpeningScreen(onFinished = { showOpening = false })
                } else {
                    AnimatedContent(
                        targetState = route,
                        transitionSpec = {
                            val duration = if (dotaState.userProfile.reducedMotion) 0 else 240
                            (fadeIn(tween(duration)) + slideInHorizontally(tween(duration)) { it / 18 }) togetherWith
                                (fadeOut(tween(duration)) + slideOutHorizontally(tween(duration)) { -it / 24 })
                        },
                        label = "route_transition"
                    ) { current ->
                        stateHolder.SaveableStateProvider(current.saveableKey()) {
                            when (current) {
                                AppRoute.Home -> HomeScreen(
                                    onOpenHeroes = { route = AppRoute.Heroes },
                                    onOpenMeta = { route = AppRoute.Meta },
                                    onOpenHero = { name -> route = AppRoute.HeroDetail(name, AppRoute.Home) },
                                    onNavigateTab = navigateTab,
                                    heroes = dotaState.snapshot.heroes
                                )
                                AppRoute.Heroes -> HeroesScreen(
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name, AppRoute.Heroes) },
                                    onNavigateTab = navigateTab,
                                    heroes = dotaState.snapshot.heroes,
                                    isLoading = dotaState.isRefreshing,
                                    errorMessage = dotaState.errorMessage
                                )
                                is AppRoute.HeroDetail -> {
                                    val hero = dotaState.snapshot.heroes.firstOrNull {
                                        it.name.equals(current.heroName, ignoreCase = true)
                                    }
                                    LaunchedEffect(hero?.id) {
                                        hero?.id?.let(dotaViewModel::loadLocalizedHero)
                                    }
                                    HeroDetailScreen(
                                        heroName = current.heroName,
                                        onBack = { route = current.returnRoute },
                                        onOpenHistory = { name -> route = AppRoute.History(name, current) },
                                        onNavigateTab = navigateTab,
                                        profile = hero,
                                        localizedContent = hero?.id?.let(dotaState.localizedHeroes::get),
                                        isLocalizedContentLoading =
                                            hero?.id?.let { it in dotaState.localizedHeroLoading } == true,
                                        localizedContentError = hero?.id?.let(dotaState.localizedHeroErrors::get),
                                        isFavorite = hero?.id?.let { it in dotaState.userProfile.favoriteHeroIds } == true,
                                        onToggleFavorite = { hero?.id?.let(dotaViewModel::toggleFavoriteHero) }
                                    )
                                }
                                is AppRoute.History -> {
                                    val hero = dotaState.snapshot.heroes.firstOrNull {
                                        it.name.equals(current.heroName, ignoreCase = true)
                                    }
                                    LaunchedEffect(hero?.id) {
                                        hero?.id?.let(dotaViewModel::loadLocalizedHero)
                                    }
                                    HistoryScreen(
                                        heroName = current.heroName,
                                        onBack = { route = current.returnRoute },
                                        onSelectHero = { name -> route = AppRoute.History(name, current.returnRoute) },
                                        onNavigateTab = navigateTab,
                                        profile = hero,
                                        heroes = dotaState.snapshot.heroes,
                                        localizedContent = hero?.id?.let(dotaState.localizedHeroes::get),
                                        isLoading = hero?.id?.let { it in dotaState.localizedHeroLoading } == true,
                                        errorMessage = hero?.id?.let(dotaState.localizedHeroErrors::get)
                                    )
                                }
                                AppRoute.Meta -> MetaScreen(
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name, AppRoute.Meta) },
                                    onNavigateTab = navigateTab,
                                    heroes = dotaState.snapshot.heroes
                                )
                                AppRoute.Teams -> TeamsScreen(
                                    onOpenBuilder = { route = AppRoute.Builder },
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name, AppRoute.Teams) },
                                    onNavigateTab = navigateTab,
                                    liveTeams = dotaState.snapshot.teams,
                                    proPlayers = dotaState.snapshot.proPlayers
                                )
                                AppRoute.Builder -> BuilderScreen(
                                    onAnalyze = { teamA, teamB ->
                                        dotaViewModel.recordAnalysis(teamA, teamB)
                                        route = AppRoute.Analysis(teamA, teamB)
                                    },
                                    onNavigateTab = navigateTab,
                                    snapshot = dotaState.snapshot,
                                    matchups = dotaState.matchups,
                                    onRefreshMatchups = dotaViewModel::refreshMatchups,
                                    initialDraft = draftToLoad,
                                    onDraftLoaded = { draftToLoad = null },
                                    onSaveDraft = dotaViewModel::saveTeamDraft,
                                    onLoadLocalizedHero = dotaViewModel::loadLocalizedHero
                                )
                                is AppRoute.Analysis -> AnalysisScreen(
                                    onBackToBuilder = { route = AppRoute.Builder },
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name, current) },
                                    onNavigateTab = navigateTab,
                                    teamAIds = current.teamAIds,
                                    teamBIds = current.teamBIds,
                                    heroes = dotaState.snapshot.heroes,
                                    matchups = dotaState.matchups
                                )
                                AppRoute.Profile -> ProfileScreen(
                                    profile = dotaState.userProfile,
                                    heroes = dotaState.snapshot.heroes,
                                    onNavigateTab = navigateTab,
                                    onNameChange = dotaViewModel::updateProfileName,
                                    onFavoriteHeroChange = dotaViewModel::setFavoriteHero,
                                    onToggleFavorite = dotaViewModel::toggleFavoriteHero,
                                    onOpenHero = { name -> route = AppRoute.HeroDetail(name, AppRoute.Profile) },
                                    onOpenDraft = { draft ->
                                        draftToLoad = draft
                                        route = AppRoute.Builder
                                    },
                                    onOpenBuilder = { route = AppRoute.Builder },
                                    onOpenAnalysis = { record ->
                                        route = AppRoute.Analysis(record.teamAIds, record.teamBIds)
                                    },
                                    onReducedMotionChange = dotaViewModel::setReducedMotion,
                                    errorMessage = dotaState.errorMessage
                                )
                            }
                        }
                    }
                }
            }

        }
    }
}

private fun AppRoute.saveableKey(): String = when (this) {
    AppRoute.Home -> "home"
    AppRoute.Heroes -> "heroes"
    is AppRoute.HeroDetail -> "hero:${heroName.lowercase()}"
    is AppRoute.History -> "history:${heroName.lowercase()}"
    AppRoute.Meta -> "meta"
    AppRoute.Teams -> "teams"
    AppRoute.Builder -> "builder"
    AppRoute.Profile -> "profile"
    is AppRoute.Analysis -> "analysis:${teamAIds.joinToString("-")}:${teamBIds.joinToString("-")}"
}
