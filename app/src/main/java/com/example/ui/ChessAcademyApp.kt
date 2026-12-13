package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.StringsProvider
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OpeningDetailScreen
import com.example.ui.screens.OpeningsListScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TrapDetailScreen
import com.example.ui.screens.TrapPracticeMode
import com.example.ui.screens.TrapsListScreen
import com.example.ui.theme.ChessAcademyTheme
import kotlinx.coroutines.launch

object AcademyRoutes {
    const val HOME = "home"
    const val OPENINGS = "openings"
    const val TRAPS = "traps"
    const val PRACTICE = "practice"
    const val FAVORITES = "favorites"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val OPENING_DETAIL = "opening/{openingId}"
    const val TRAP_DETAIL = "trap/{trapId}?mode={mode}"

    fun openingDetail(id: String) = "opening/$id"
    fun trapDetail(id: String, mode: TrapPracticeMode = TrapPracticeMode.STUDY) =
        "trap/$id?mode=${mode.name}"
}

private data class NavSectionItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChessAcademyApp(viewModel: ChessAcademyViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isPersian = state.settings.language == AppLanguage.PERSIAN
    val strings = StringsProvider.get(state.settings.language)
    val layoutDir = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        ChessAcademyTheme(
            darkTheme = state.settings.darkTheme,
            isPersian = isPersian
        ) {
            val navController = rememberNavController()
            val backStack by navController.currentBackStackEntryAsState()
            val currentRoute = backStack?.destination?.route ?: AcademyRoutes.HOME
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            val allSections = listOf(
                NavSectionItem(AcademyRoutes.HOME, strings.navHome, Icons.Default.Home, "nav_home"),
                NavSectionItem(AcademyRoutes.OPENINGS, strings.navOpenings, Icons.AutoMirrored.Filled.MenuBook, "nav_openings"),
                NavSectionItem(AcademyRoutes.TRAPS, strings.navTraps, Icons.Default.Bolt, "nav_traps"),
                NavSectionItem(AcademyRoutes.PRACTICE, strings.navPractice, Icons.Default.School, "nav_practice"),
                NavSectionItem(AcademyRoutes.FAVORITES, strings.navFavorites, Icons.Default.Favorite, "nav_favorites"),
                NavSectionItem(AcademyRoutes.PROGRESS, strings.navProgress, Icons.Default.BarChart, "nav_progress"),
                NavSectionItem(AcademyRoutes.SETTINGS, strings.navSettings, Icons.Default.Settings, "nav_settings")
            )

            val bottomTabs = allSections.take(5)

            fun navigateToTopLevel(route: String) {
                navController.navigate(route) {
                    popUpTo(AcademyRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            val isDetailScreen = currentRoute.startsWith("opening/") || currentRoute.startsWith("trap/")

            val topTitle = when {
                currentRoute == AcademyRoutes.HOME -> strings.appTitle
                currentRoute == AcademyRoutes.OPENINGS -> strings.navOpenings
                currentRoute == AcademyRoutes.TRAPS -> strings.navTraps
                currentRoute == AcademyRoutes.PRACTICE -> strings.navPractice
                currentRoute == AcademyRoutes.FAVORITES -> strings.navFavorites
                currentRoute == AcademyRoutes.PROGRESS -> strings.navProgress
                currentRoute == AcademyRoutes.SETTINGS -> strings.navSettings
                else -> strings.appTitle
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                        )
                        allSections.forEach { item ->
                            NavigationDrawerItem(
                                label = { Text(item.label) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                selected = currentRoute == item.route,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navigateToTopLevel(item.route)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWide = maxWidth >= 700.dp

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        topBar = {
                            if (!isDetailScreen) {
                                CenterAlignedTopAppBar(
                                    title = {
                                        Text(
                                            text = topTitle,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("menu_drawer_button")
                                        ) {
                                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                                        }
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { navigateToTopLevel(AcademyRoutes.PROGRESS) },
                                            modifier = Modifier.testTag("top_progress_button")
                                        ) {
                                            Icon(Icons.Default.BarChart, contentDescription = strings.navProgress)
                                        }
                                        IconButton(
                                            onClick = { navigateToTopLevel(AcademyRoutes.SETTINGS) },
                                            modifier = Modifier.testTag("top_settings_button")
                                        ) {
                                            Icon(Icons.Default.Settings, contentDescription = strings.navSettings)
                                        }
                                    },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.background
                                    )
                                )
                            }
                        },
                        bottomBar = {
                            if (!isWide && !isDetailScreen) {
                                NavigationBar {
                                    bottomTabs.forEach { item ->
                                        NavigationBarItem(
                                            selected = currentRoute == item.route,
                                            onClick = { navigateToTopLevel(item.route) },
                                            icon = { Icon(item.icon, contentDescription = item.label) },
                                            label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            if (isWide && !isDetailScreen) {
                                NavigationRail {
                                    allSections.forEach { item ->
                                        NavigationRailItem(
                                            selected = currentRoute == item.route,
                                            onClick = { navigateToTopLevel(item.route) },
                                            icon = { Icon(item.icon, contentDescription = item.label) },
                                            label = { Text(item.label, maxLines = 1) },
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }

                            if (!state.isReady) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            } else {
                                NavHost(
                                    navController = navController,
                                    startDestination = AcademyRoutes.HOME,
                                    modifier = Modifier.weight(1f).fillMaxSize()
                                ) {
                                    composable(AcademyRoutes.HOME) {
                                        HomeScreen(
                                            state = state,
                                            strings = strings,
                                            onOpenOpening = { id -> navController.navigate(AcademyRoutes.openingDetail(id)) },
                                            onOpenTrap = { id -> navController.navigate(AcademyRoutes.trapDetail(id)) },
                                            onNavigateOpenings = { navigateToTopLevel(AcademyRoutes.OPENINGS) },
                                            onNavigateTraps = { navigateToTopLevel(AcademyRoutes.TRAPS) },
                                            onNavigatePractice = { navigateToTopLevel(AcademyRoutes.PRACTICE) },
                                            onNavigateProgress = { navigateToTopLevel(AcademyRoutes.PROGRESS) }
                                        )
                                    }

                                    composable(AcademyRoutes.OPENINGS) {
                                        OpeningsListScreen(
                                            state = state,
                                            strings = strings,
                                            onSelectOpening = { id -> navController.navigate(AcademyRoutes.openingDetail(id)) },
                                            onToggleFavorite = viewModel::toggleFavoriteOpening
                                        )
                                    }

                                    composable(AcademyRoutes.TRAPS) {
                                        TrapsListScreen(
                                            state = state,
                                            strings = strings,
                                            onSelectTrap = { id -> navController.navigate(AcademyRoutes.trapDetail(id)) },
                                            onToggleFavorite = viewModel::toggleFavoriteTrap
                                        )
                                    }

                                    composable(AcademyRoutes.PRACTICE) {
                                        PracticeHubScreen(
                                            state = state,
                                            strings = strings,
                                            onOpenTrapPractice = { id, mode ->
                                                navController.navigate(AcademyRoutes.trapDetail(id, mode))
                                            },
                                            onOpenOpening = { id ->
                                                navController.navigate(AcademyRoutes.openingDetail(id))
                                            },
                                            onRecordQuizAnswer = viewModel::recordQuizAnswer
                                        )
                                    }

                                    composable(AcademyRoutes.FAVORITES) {
                                        FavoritesScreen(
                                            state = state,
                                            strings = strings,
                                            onOpenOpening = { id -> navController.navigate(AcademyRoutes.openingDetail(id)) },
                                            onOpenTrap = { id -> navController.navigate(AcademyRoutes.trapDetail(id)) },
                                            onRemoveFavoriteOpening = viewModel::toggleFavoriteOpening,
                                            onRemoveFavoriteTrap = viewModel::toggleFavoriteTrap
                                        )
                                    }

                                    composable(AcademyRoutes.PROGRESS) {
                                        ProgressScreen(
                                            state = state,
                                            strings = strings,
                                            onOpenOpening = { id -> navController.navigate(AcademyRoutes.openingDetail(id)) },
                                            onOpenTrap = { id -> navController.navigate(AcademyRoutes.trapDetail(id)) }
                                        )
                                    }

                                    composable(AcademyRoutes.SETTINGS) {
                                        SettingsScreen(
                                            state = state,
                                            strings = strings,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectBoardTheme = viewModel::setBoardTheme,
                                            onSelectPieceStyle = viewModel::setPieceStyle,
                                            onToggleSound = viewModel::setSoundEnabled,
                                            onToggleAnimations = viewModel::setAnimationsEnabled,
                                            onToggleDarkTheme = viewModel::setDarkTheme,
                                            onResetProgress = viewModel::resetProgress
                                        )
                                    }

                                    composable(
                                        route = AcademyRoutes.OPENING_DETAIL,
                                        arguments = listOf(navArgument("openingId") { type = NavType.StringType })
                                    ) { entry ->
                                        val openingId = entry.arguments?.getString("openingId") ?: return@composable
                                        val opening = state.openings.firstOrNull { it.entity.id == openingId }
                                        if (opening != null) {
                                            OpeningDetailScreen(
                                                opening = opening,
                                                allTraps = state.traps,
                                                state = state,
                                                strings = strings,
                                                onBack = { navController.popBackStack() },
                                                onToggleFavorite = { viewModel.toggleFavoriteOpening(openingId) },
                                                onRecordStep = { step, done -> viewModel.recordOpeningStep(opening, step, done) },
                                                onOpenTrap = { tid -> navController.navigate(AcademyRoutes.trapDetail(tid)) }
                                            )
                                        }
                                    }

                                    composable(
                                        route = AcademyRoutes.TRAP_DETAIL,
                                        arguments = listOf(
                                            navArgument("trapId") { type = NavType.StringType },
                                            navArgument("mode") {
                                                type = NavType.StringType
                                                defaultValue = TrapPracticeMode.STUDY.name
                                            }
                                        )
                                    ) { entry ->
                                        val trapId = entry.arguments?.getString("trapId") ?: return@composable
                                        val modeStr = entry.arguments?.getString("mode") ?: TrapPracticeMode.STUDY.name
                                        val initialMode = runCatching { TrapPracticeMode.valueOf(modeStr) }
                                            .getOrDefault(TrapPracticeMode.STUDY)
                                        val trap = state.traps.firstOrNull { it.entity.id == trapId }
                                        if (trap != null) {
                                            TrapDetailScreen(
                                                trap = trap,
                                                state = state,
                                                strings = strings,
                                                initialMode = initialMode,
                                                onBack = { navController.popBackStack() },
                                                onToggleFavorite = { viewModel.toggleFavoriteTrap(trapId) },
                                                onRecordTrapSolved = { solved, step -> viewModel.recordTrapSolved(trap, solved, step) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
