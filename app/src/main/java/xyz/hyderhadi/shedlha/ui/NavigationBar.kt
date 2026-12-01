package xyz.hyderhadi.shedlha.ui

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import xyz.hyderhadi.shedlha.ui.details.HabitDetailsScreen
import xyz.hyderhadi.shedlha.ui.habits.components.AddHabitAlertDialog
import xyz.hyderhadi.shedlha.ui.util.Destinations
import xyz.hyderhadi.shedlha.ui.util.HabitDetails
import xyz.hyderhadi.shedlha.ui.util.HabitsScreen
import xyz.hyderhadi.shedlha.ui.util.HomeScreen
import xyz.hyderhadi.shedlha.ui.util.SettingsScreen

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("RestrictedApi", "UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = Destinations.entries.any { tab ->
        currentDestination?.hasRoute(tab.route::class) == true
    }

        Scaffold(
            bottomBar = {
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = fadeIn(animationSpec = tween(350)),
                    exit = fadeOut(animationSpec = tween(350))
                ) {
                    NavigationBar(
                        modifier = Modifier
                    ) {
                        Destinations.entries.forEach { tab ->
                            val isSelected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = isSelected,
                                label = { Text(tab.label) },
                                icon = { Icon(tab.icon, tab.label) },
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) {

            NavHost(
                navController = navController,
                startDestination = HomeScreen,
                enterTransition = { fadeIn(animationSpec = tween(350)) },
                exitTransition = { fadeOut(animationSpec = tween(350)) },
                popEnterTransition = { fadeIn(animationSpec = tween(350)) },
                popExitTransition = { fadeOut(animationSpec = tween(350)) }
            ) {
                composable<HomeScreen> {
                    xyz.hyderhadi.shedlha.ui.home.HomeScreen()
                }
                composable<HabitsScreen> {
                    xyz.hyderhadi.shedlha.ui.habits.HabitsScreen(
                        onDetailsClick = { id ->
                            navController.navigate(HabitDetails(habitId = id))
                        }
                    )
                }
                composable<SettingsScreen> {
                    xyz.hyderhadi.shedlha.ui.settings.SettingsScreen()
                }
                composable<HabitDetails> {
                    HabitDetailsScreen(
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }