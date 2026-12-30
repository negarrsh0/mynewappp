package ir.negar.donyayeminoo_khordsalan.presentation.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ir.negar.donyayeminoo_khordsalan.R
import ir.negar.donyayeminoo_khordsalan.presentation.chest.StarChestScreen
import ir.negar.donyayeminoo_khordsalan.presentation.home.HomeScreen
import ir.negar.donyayeminoo_khordsalan.presentation.home.HomeViewModel
import ir.negar.donyayeminoo_khordsalan.presentation.stage.StagePlayScreen
import ir.negar.donyayeminoo_khordsalan.presentation.stage.StagePlayViewModel
import kotlinx.serialization.Serializable
import androidx.hilt.navigation.compose.hiltViewModel
@Serializable
data object HomeRoute

@Serializable
data object StarChestRoute

@Serializable
data class StagePlayRoute(val stageId: String)

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = destination?.hasRoute<StagePlayRoute>() != true

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    windowInsets = WindowInsets.navigationBars,
                ) {
                    val homeSelected = destination?.hasRoute<HomeRoute>() == true
                    val chestSelected = destination?.hasRoute<StarChestRoute>() == true

                    NavigationBarItem(
                        selected = homeSelected,
                        onClick = {
                            navController.navigate(HomeRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = stringResource(R.string.nav_home)) },
                        label = { Text(stringResource(R.string.nav_home)) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("nav_home"),
                    )

                    NavigationBarItem(
                        selected = chestSelected,
                        onClick = {
                            navController.navigate(StarChestRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Rounded.CardGiftcard,
                                contentDescription = stringResource(R.string.nav_chest),
                            )
                        },
                        label = { Text(stringResource(R.string.nav_chest)) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        modifier = Modifier.testTag("nav_chest"),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeRoute> {
                val homeViewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    viewModel = homeViewModel,
                    onStageSelected = { stageId ->
                        navController.navigate(StagePlayRoute(stageId))
                    },
                    onOpenChestTab = {
                        navController.navigate(StarChestRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }

            composable<StarChestRoute> {
                val homeViewModel: HomeViewModel = hiltViewModel()
                StarChestScreen(viewModel = homeViewModel)
            }

            composable<StagePlayRoute> {
                val stageViewModel: StagePlayViewModel = hiltViewModel()
                StagePlayScreen(
                    viewModel = stageViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToStage = { nextStageId ->
                        navController.navigate(StagePlayRoute(nextStageId)) {
                            popUpTo<StagePlayRoute> { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}
