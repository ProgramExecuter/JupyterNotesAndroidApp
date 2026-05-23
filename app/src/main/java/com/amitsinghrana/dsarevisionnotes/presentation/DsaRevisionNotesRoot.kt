package com.amitsinghrana.dsarevisionnotes.presentation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amitsinghrana.dsarevisionnotes.di.AppContainer
import com.amitsinghrana.dsarevisionnotes.domain.model.AppSettings
import com.amitsinghrana.dsarevisionnotes.presentation.home.HomeScreen
import com.amitsinghrana.dsarevisionnotes.presentation.home.HomeScreen.TopBarActions
import com.amitsinghrana.dsarevisionnotes.presentation.home.HomeViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.problems.ProblemSearchScreen
import com.amitsinghrana.dsarevisionnotes.presentation.problems.ProblemSearchViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.settings.SettingsScreen
import com.amitsinghrana.dsarevisionnotes.presentation.settings.SettingsViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.specific.SpecificFileScreen
import com.amitsinghrana.dsarevisionnotes.presentation.specific.SpecificFileViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.stats.StatsScreen
import com.amitsinghrana.dsarevisionnotes.presentation.stats.StatsViewModel
import com.amitsinghrana.dsarevisionnotes.presentation.util.AppViewModelFactory
import com.amitsinghrana.dsarevisionnotes.ui.theme.DsaRevisionNotesTheme
import kotlinx.coroutines.launch

@Composable
fun DsaRevisionNotesRoot(container: AppContainer) {
    val settings by container.settingsDataStore.settings.collectAsStateWithLifecycle(
        initialValue = AppSettings()
    )
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = AppRoute.fromRoute(backStackEntry?.destination?.route)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    DsaRevisionNotesTheme(darkTheme = settings.darkTheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Text(
                        text = "Notes",
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    AppRoute.entries.forEach { route ->
                        NavigationDrawerItem(
                            selected = currentRoute == route,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigateTopLevel(route)
                            },
                            icon = { Icon(route.icon, contentDescription = null) },
                            label = { Text(route.title) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        ) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = AppViewModelFactory(container)
            )

            Scaffold(
                topBar = {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .height(52.dp)
                                .padding(start = 8.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Outlined.Menu, contentDescription = "Open menu")
                            }
                            if (currentRoute == AppRoute.Notes) {
                                TopBarActions(viewModel = homeViewModel)
                            }
                        }
                    }
                }
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = AppRoute.Notes.route,
                    modifier = Modifier.padding(padding)
                ) {
                    composable(AppRoute.Notes.route) {
                        HomeScreen.Content(viewModel = homeViewModel)
                    }
                    composable(AppRoute.Stats.route) {
                        val statsViewModel: StatsViewModel = viewModel(
                            factory = AppViewModelFactory(container)
                        )
                        StatsScreen(viewModel = statsViewModel)
                    }
                    composable(AppRoute.SpecificFile.route) {
                        val specificFileViewModel: SpecificFileViewModel = viewModel(
                            factory = AppViewModelFactory(container)
                        )
                        SpecificFileScreen(viewModel = specificFileViewModel)
                    }
                    composable(AppRoute.ProblemSearch.route) {
                        val problemSearchViewModel: ProblemSearchViewModel = viewModel(
                            factory = AppViewModelFactory(container)
                        )
                        ProblemSearchScreen(viewModel = problemSearchViewModel)
                    }
                    composable(AppRoute.Settings.route) {
                        val settingsViewModel: SettingsViewModel = viewModel(
                            factory = AppViewModelFactory(container)
                        )
                        SettingsScreen(viewModel = settingsViewModel)
                    }
                }
            }
        }
    }
}

private fun NavHostController.navigateTopLevel(route: AppRoute) {
    navigate(route.route) {
        launchSingleTop = true
        popUpTo(AppRoute.Notes.route) { saveState = true }
        restoreState = true
    }
}

private enum class AppRoute(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Notes("notes", "Notes", Icons.Outlined.Article),
    Stats("stats", "Stats", Icons.Outlined.BarChart),
    SpecificFile("specific_file", "Specific File", Icons.Outlined.InsertDriveFile),
    ProblemSearch("problem_search", "Problem Search", Icons.Outlined.Search),
    Settings("settings", "Settings", Icons.Outlined.Settings);

    companion object {
        fun fromRoute(route: String?): AppRoute =
            entries.firstOrNull { it.route == route } ?: Notes
    }
}
