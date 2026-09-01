package com.ardatuncay.focusassist.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ardatuncay.focusassist.FocusAssistApplication
import com.ardatuncay.focusassist.ui.breakdown.TaskBreakdownScreen
import com.ardatuncay.focusassist.ui.breakdown.TaskBreakdownViewModel
import com.ardatuncay.focusassist.ui.breakdown.TaskBreakdownViewModelFactory
import com.ardatuncay.focusassist.ui.distractors.DistractorAppsScreen
import com.ardatuncay.focusassist.ui.distractors.DistractorAppsViewModel
import com.ardatuncay.focusassist.ui.distractors.DistractorAppsViewModelFactory
import com.ardatuncay.focusassist.ui.focus.FocusScreen
import com.ardatuncay.focusassist.ui.focus.FocusViewModel
import com.ardatuncay.focusassist.ui.focus.FocusViewModelFactory
import com.ardatuncay.focusassist.ui.settings.SettingsScreen
import com.ardatuncay.focusassist.ui.settings.SettingsViewModel
import com.ardatuncay.focusassist.ui.settings.SettingsViewModelFactory
import com.ardatuncay.focusassist.ui.tasklist.TaskListScreen
import com.ardatuncay.focusassist.ui.tasklist.TaskListViewModel

private sealed class Destination(val route: String, val label: String) {
    data object Tasks : Destination("tasks", "Görevler")
    data object Focus : Destination("focus", "Odak")
    data object Settings : Destination("settings", "Ayarlar")
    data object Distractors : Destination("distractors", "Dağıtıcı Uygulamalar")
    data object Breakdown : Destination("breakdown/{taskTitle}", "Adımlara böl") {
        fun buildRoute(taskTitle: String) = "breakdown/${Uri.encode(taskTitle)}"
    }
}

private val bottomDestinations = listOf(Destination.Tasks, Destination.Focus, Destination.Settings)

@Composable
fun FocusAssistNavHost(app: FocusAssistApplication, openFocusRequested: MutableState<Boolean> = mutableStateOf(false)) {
    val navController = rememberNavController()

    // Bildirimdeki "Göreve dön" tıklandığında (bkz. MainActivity) Odak sekmesine geçer.
    LaunchedEffect(openFocusRequested.value) {
        if (openFocusRequested.value) {
            navController.navigate(Destination.Focus.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
            openFocusRequested.value = false
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                bottomDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                when (destination) {
                                    Destination.Tasks -> Icons.Default.CheckCircle
                                    Destination.Focus -> Icons.Default.Timer
                                    else -> Icons.Default.Settings
                                },
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Tasks.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destination.Tasks.route) {
                val viewModel: TaskListViewModel = viewModel(
                    factory = TaskListViewModelFactory(app.taskRepository)
                )
                TaskListScreen(
                    viewModel = viewModel,
                    onBreakdownClick = { task ->
                        navController.navigate(Destination.Breakdown.buildRoute(task.title))
                    }
                )
            }
            composable(Destination.Focus.route) {
                val viewModel: FocusViewModel = viewModel(
                    factory = FocusViewModelFactory(
                        application = app,
                        focusSessionRepository = app.focusSessionRepository,
                        taskRepository = app.taskRepository,
                        distractorAppRepository = app.distractorAppRepository,
                        userPreferencesRepository = app.userPreferencesRepository,
                        timerStateRepository = app.timerStateRepository
                    )
                )
                FocusScreen(viewModel)
            }
            composable(Destination.Settings.route) {
                val viewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModelFactory(app.userPreferencesRepository)
                )
                SettingsScreen(
                    viewModel = viewModel,
                    onManageDistractorsClick = { navController.navigate(Destination.Distractors.route) }
                )
            }
            composable(Destination.Distractors.route) {
                val viewModel: DistractorAppsViewModel = viewModel(
                    factory = DistractorAppsViewModelFactory(app, app.distractorAppRepository)
                )
                DistractorAppsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Destination.Breakdown.route) { backStackEntry ->
                val encodedTitle = backStackEntry.arguments?.getString("taskTitle").orEmpty()
                val taskTitle = Uri.decode(encodedTitle)
                val viewModel: TaskBreakdownViewModel = viewModel(
                    key = encodedTitle,
                    factory = TaskBreakdownViewModelFactory(taskTitle, app.taskBreakdownRepository)
                )
                TaskBreakdownScreen(
                    taskTitle = taskTitle,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
