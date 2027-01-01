package br.com.eleoterio.dota2heroacademy

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import br.com.eleoterio.dota2heroacademy.ui.screens.TeamsScreen
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaHeroAcademyTheme

private sealed class AppRoute {
    data object Home : AppRoute()
    data object Heroes : AppRoute()
    data class HeroDetail(val heroName: String) : AppRoute()
    data class History(val heroName: String) : AppRoute()
    data object Meta : AppRoute()
    data object Teams : AppRoute()
    data object Builder : AppRoute()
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

                val navigateTab: (Int) -> Unit = { tab ->
                    route = when (tab) {
                        0 -> AppRoute.Home
                        1 -> AppRoute.Heroes
                        2 -> AppRoute.Teams
                        else -> AppRoute.Builder
                    }
                }

                BackHandler(enabled = !showOpening && route != AppRoute.Home) {
                    route = when (val current = route) {
                        is AppRoute.History -> AppRoute.HeroDetail(current.heroName)
                        is AppRoute.HeroDetail -> AppRoute.Heroes
                        is AppRoute.Analysis -> AppRoute.Builder
                        AppRoute.Builder -> AppRoute.Teams
                        else -> AppRoute.Home
                    }
                }

                Crossfade(
                    targetState = showOpening,
                    animationSpec = tween(durationMillis = 450),
                    label = "opening_to_app"
                ) { isOpening ->
                    if (isOpening) {
                        OpeningScreen(onFinished = { showOpening = false })
                    } else {
                        Crossfade(
                            targetState = route,
                            animationSpec = tween(durationMillis = 220),
                            label = "route_transition"
                        ) { current ->
                            when (current) {
                                AppRoute.Home -> HomeScreen(
                                    onOpenHeroes = { route = AppRoute.Heroes },
                                    onOpenMeta = { route = AppRoute.Meta },
                                    onOpenHero = { name -> route = AppRoute.HeroDetail(name) },
                                    onNavigateTab = navigateTab,
                                    heroes = dotaState.snapshot.heroes
                                )
                                AppRoute.Heroes -> HeroesScreen(
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name) },
                                    onNavigateTab = navigateTab,
                                    heroes = dotaState.snapshot.heroes,
                                    isLoading = dotaState.isRefreshing,
                                    errorMessage = dotaState.errorMessage
                                )
                                is AppRoute.HeroDetail -> HeroDetailScreen(
                                    heroName = current.heroName,
                                    onBack = { route = AppRoute.Heroes },
                                    onOpenHistory = { name -> route = AppRoute.History(name) },
                                    onNavigateTab = navigateTab,
                                    profile = dotaState.snapshot.heroes.firstOrNull {
                                        it.name.equals(current.heroName, ignoreCase = true)
                                    }
                                )
                                is AppRoute.History -> HistoryScreen(
                                    heroName = current.heroName,
                                    onBack = { route = AppRoute.HeroDetail(current.heroName) },
                                    onSelectHero = { name -> route = AppRoute.HeroDetail(name) },
                                    onNavigateTab = navigateTab,
                                    profile = dotaState.snapshot.heroes.firstOrNull {
                                        it.name.equals(current.heroName, ignoreCase = true)
                                    }
                                )
                                AppRoute.Meta -> MetaScreen(
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name) },
                                    onNavigateTab = navigateTab,
                                    heroes = dotaState.snapshot.heroes
                                )
                                AppRoute.Teams -> TeamsScreen(
                                    onOpenBuilder = { route = AppRoute.Builder },
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name) },
                                    onNavigateTab = navigateTab,
                                    liveTeams = dotaState.snapshot.teams,
                                    proPlayers = dotaState.snapshot.proPlayers
                                )
                                AppRoute.Builder -> BuilderScreen(
                                    onAnalyze = { teamA, teamB -> route = AppRoute.Analysis(teamA, teamB) },
                                    onNavigateTab = navigateTab,
                                    snapshot = dotaState.snapshot,
                                    matchups = dotaState.matchups,
                                    onRefreshMatchups = dotaViewModel::refreshMatchups
                                )
                                is AppRoute.Analysis -> AnalysisScreen(
                                    onBackToBuilder = { route = AppRoute.Builder },
                                    onHeroClick = { name -> route = AppRoute.HeroDetail(name) },
                                    onNavigateTab = navigateTab,
                                    teamAIds = current.teamAIds,
                                    teamBIds = current.teamBIds,
                                    heroes = dotaState.snapshot.heroes,
                                    matchups = dotaState.matchups
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
