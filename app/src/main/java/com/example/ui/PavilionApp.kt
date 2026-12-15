package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.Localization
import com.example.firebase.CricketRepository
import com.example.firebase.GeminiAiService
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.match.MatchSetup
import com.example.match.MatchViewModel
import com.example.model.AppLanguage
import com.example.model.CareerProfile
import com.example.model.CompetitionCategory
import com.example.model.DifficultyLevel
import com.example.model.TournamentSave
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.MatchScreen
import com.example.ui.screens.QuickPlaySetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.TrainingNetsScreen
import com.example.ui.screens.TrophyCabinetScreen
import com.example.ui.theme.BroadcastSlate
import com.example.ui.theme.StadiumNightBg
import com.example.ui.theme.PavilionTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private object PavilionRoutes {
    const val HUB = "hub"
    const val LEAGUES = "leagues"
    const val CAREER = "career"
    const val NETS = "nets"
    const val TROPHIES = "trophies"
    const val QUICK_PLAY = "quick_play"
    const val SETTINGS = "settings"
    const val MATCH = "match"
}

private data class TopNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String,
)

@Composable
fun PavilionRoot() {
    val context = LocalContext.current
    val credentialManager = remember { CredentialManager.create(context) }
    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )
    var guestLanguage by remember { mutableStateOf(AppLanguage.EN) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = this,
        )
    }

    val user = currentUser
    if (user == null) {
        PavilionTheme(isHindi = guestLanguage == AppLanguage.HI) {
            AuthScreen(
                language = guestLanguage,
                onLanguageChange = { guestLanguage = it },
                onAuthSuccess = {},
            )
        }
    } else {
        key(user.uid) {
            PavilionAuthenticatedApp(
                currentUserId = user.uid,
                fallbackLanguage = guestLanguage,
            )
        }
    }
}

@Composable
private fun PavilionAuthenticatedApp(
    currentUserId: String,
    fallbackLanguage: AppLanguage,
) {
    val context = LocalContext.current
    val pavilionVm: PavilionViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                PavilionViewModel(
                    repository = CricketRepository(context.applicationContext),
                    aiService = GeminiAiService(),
                    currentUserId = currentUserId,
                )
            }
        },
    )

    val prefsState by pavilionVm.preferencesState.collectAsStateWithLifecycle()
    val careersState by pavilionVm.careersState.collectAsStateWithLifecycle()
    val tournamentsState by pavilionVm.tournamentsState.collectAsStateWithLifecycle()
    val trophiesState by pavilionVm.trophiesState.collectAsStateWithLifecycle()
    val careerAiState by pavilionVm.careerAiState.collectAsStateWithLifecycle()
    val actionError by pavilionVm.actionError.collectAsStateWithLifecycle()

    val savedPrefs = (prefsState as? UiState.Success)?.data
    val language = when {
        savedPrefs != null && savedPrefs.createdAt != null ->
            AppLanguage.entries.firstOrNull { it.code == savedPrefs.language } ?: fallbackLanguage
        else -> fallbackLanguage
    }
    val difficulty = DifficultyLevel.entries.firstOrNull { it.name == savedPrefs?.difficulty }
        ?: DifficultyLevel.PRO
    val aiEnabled = savedPrefs?.aiCommentaryEnabled ?: true

    val strings = Localization.strings(language)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: PavilionRoutes.HUB

    var leagueFilter by remember { mutableStateOf<CompetitionCategory?>(null) }
    var activeMatchSetup by remember { mutableStateOf<MatchSetup?>(null) }
    var activeCareerForMatch by remember { mutableStateOf<CareerProfile?>(null) }
    var activeTournamentForMatch by remember { mutableStateOf<TournamentSave?>(null) }
    var matchSessionSeq by remember { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionError) {
        val msg = actionError
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            pavilionVm.clearActionError()
        }
    }

    val topTabs = listOf(
        TopNavTab(PavilionRoutes.HUB, strings.navHome, Icons.Filled.Home, "nav_hub"),
        TopNavTab(PavilionRoutes.LEAGUES, strings.navLeagues, Icons.Filled.Public, "nav_leagues"),
        TopNavTab(PavilionRoutes.CAREER, strings.navCareer, Icons.Filled.Person, "nav_career"),
        TopNavTab(PavilionRoutes.NETS, strings.navNets, Icons.Filled.FitnessCenter, "nav_nets"),
        TopNavTab(PavilionRoutes.TROPHIES, strings.navTrophies, Icons.Filled.EmojiEvents, "nav_trophies"),
    )
    val showTopChrome = currentRoute in topTabs.map { it.route }

    fun launchMatch(
        setup: MatchSetup,
        career: CareerProfile? = null,
        tournament: TournamentSave? = null,
    ) {
        activeMatchSetup = setup
        activeCareerForMatch = career
        activeTournamentForMatch = tournament
        matchSessionSeq += 1
        navController.navigate(PavilionRoutes.MATCH)
    }

    PavilionTheme(isHindi = language == AppLanguage.HI) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = showTopChrome && maxWidth >= 600.dp

            Scaffold(
                containerColor = StadiumNightBg,
                contentWindowInsets = if (currentRoute == PavilionRoutes.MATCH) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showTopChrome && !useRail) {
                        NavigationBar(
                            containerColor = BroadcastSlate,
                            modifier = Modifier.navigationBarsPadding(),
                        ) {
                            topTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentRoute == tab.route,
                                    onClick = {
                                        if (tab.route == PavilionRoutes.LEAGUES) leagueFilter = null
                                        navController.navigate(tab.route) {
                                            popUpTo(PavilionRoutes.HUB) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = BroadcastSlate) {
                            topTabs.forEach { tab ->
                                NavigationRailItem(
                                    selected = currentRoute == tab.route,
                                    onClick = {
                                        if (tab.route == PavilionRoutes.LEAGUES) leagueFilter = null
                                        navController.navigate(tab.route) {
                                            popUpTo(PavilionRoutes.HUB) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = PavilionRoutes.HUB,
                        modifier = Modifier.weight(1f),
                    ) {
                        composable(PavilionRoutes.HUB) {
                            HubScreen(
                                language = language,
                                careersState = careersState,
                                tournamentsState = tournamentsState,
                                trophiesState = trophiesState,
                                onQuickPlayClick = { navController.navigate(PavilionRoutes.QUICK_PLAY) },
                                onLeaguesClick = { category ->
                                    leagueFilter = category
                                    navController.navigate(PavilionRoutes.LEAGUES) {
                                        popUpTo(PavilionRoutes.HUB) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onCareerClick = {
                                    navController.navigate(PavilionRoutes.CAREER) {
                                        popUpTo(PavilionRoutes.HUB) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onNetsClick = {
                                    navController.navigate(PavilionRoutes.NETS) {
                                        popUpTo(PavilionRoutes.HUB) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onTrophiesClick = {
                                    navController.navigate(PavilionRoutes.TROPHIES) {
                                        popUpTo(PavilionRoutes.HUB) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onSettingsClick = { navController.navigate(PavilionRoutes.SETTINGS) },
                            )
                        }

                        composable(PavilionRoutes.LEAGUES) {
                            TournamentsScreen(
                                language = language,
                                difficulty = difficulty,
                                initialCategory = leagueFilter,
                                tournamentsState = tournamentsState,
                                onStartCampaign = { comp, teamId ->
                                    pavilionVm.startTournament(comp, teamId)
                                },
                                onPlayTournamentMatch = { setup, save ->
                                    launchMatch(setup = setup, tournament = save)
                                },
                                onSimTournamentRound = { save, won ->
                                    pavilionVm.advanceTournamentRound(save, won)
                                },
                            )
                        }

                        composable(PavilionRoutes.CAREER) {
                            CareerScreen(
                                language = language,
                                difficulty = difficulty,
                                careersState = careersState,
                                careerAiState = careerAiState,
                                onCreateCareer = pavilionVm::createCareer,
                                onUpgradeSkill = pavilionVm::upgradeCareerSkill,
                                onTriggerAiEvent = { profile -> pavilionVm.triggerAiCareerEvent(profile, language) },
                                onResolveAiChoice = pavilionVm::resolveAiCareerChoice,
                                onDismissAiEvent = pavilionVm::dismissCareerAiEvent,
                                onPlayCareerMatch = { setup, profile ->
                                    launchMatch(setup = setup, career = profile)
                                },
                            )
                        }

                        composable(PavilionRoutes.NETS) {
                            val activeCareer = (careersState as? UiState.Success)?.data?.firstOrNull()
                            TrainingNetsScreen(
                                language = language,
                                activeCareer = activeCareer,
                                onEarnXp = pavilionVm::rewardNetsXp,
                            )
                        }

                        composable(PavilionRoutes.TROPHIES) {
                            TrophyCabinetScreen(
                                language = language,
                                trophiesState = trophiesState,
                            )
                        }

                        composable(PavilionRoutes.QUICK_PLAY) {
                            QuickPlaySetupScreen(
                                language = language,
                                difficulty = difficulty,
                                onBack = { navController.popBackStack() },
                                onStartMatch = { setup -> launchMatch(setup = setup) },
                            )
                        }

                        composable(PavilionRoutes.SETTINGS) {
                            SettingsScreen(
                                language = language,
                                difficulty = difficulty,
                                aiEnabled = aiEnabled,
                                onSaveSettings = pavilionVm::updateSettings,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(PavilionRoutes.MATCH) {
                            val setup = activeMatchSetup
                            if (setup == null) {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            } else {
                                val matchVm: MatchViewModel = viewModel(
                                    key = "match_$currentUserId-$matchSessionSeq",
                                    factory = viewModelFactory {
                                        initializer {
                                            MatchViewModel(
                                                setup = setup,
                                                aiService = pavilionVm.aiService,
                                                language = language,
                                                aiEnabled = aiEnabled,
                                            )
                                        }
                                    },
                                )
                                LaunchedEffect(language, aiEnabled) {
                                    matchVm.updateLanguageAndAi(language, aiEnabled)
                                }
                                BackHandler {
                                    navController.popBackStack()
                                }
                                MatchScreen(
                                    viewModel = matchVm,
                                    language = language,
                                    onMatchCompleted = { completedState ->
                                        pavilionVm.recordMatchCompletion(
                                            matchState = completedState,
                                            activeCareer = activeCareerForMatch,
                                            activeTournament = activeTournamentForMatch,
                                        )
                                    },
                                    onExitMatch = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
