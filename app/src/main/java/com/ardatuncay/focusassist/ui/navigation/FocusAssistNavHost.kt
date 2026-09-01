package com.ardatuncay.focusassist.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.ardatuncay.focusassist.ui.focus.FocusScreen
import com.ardatuncay.focusassist.ui.focus.FocusViewModel
import com.ardatuncay.focusassist.ui.tasklist.TaskListScreen
import com.ardatuncay.focusassist.ui.tasklist.TaskListViewModel

private sealed class Destination(val route: String, val label: String) {
    data object Tasks : Destination("tasks", "Görevler")
    data object Focus : Destination("focus", "Odak")
    data object Breakdown : Destination("breakdown/{taskTitle}", "Adımlara böl") {
        fun buildRoute(taskTitle: String) = "breakdown/${Uri.encode(taskTitle)}"
    }
}

private val bottomDestinations = listOf(Destination.Tasks, Destination.Focus)

@Composable
fun FocusAssistNavHost(app: FocusAssistApplication) {
    val navController = rememberNavController()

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
                                if (destination == Destination.Tasks) Icons.Default.CheckCircle else Icons.Default.Timer,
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
                val viewModel: FocusViewModel = viewModel()
                FocusScreen(viewModel)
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
