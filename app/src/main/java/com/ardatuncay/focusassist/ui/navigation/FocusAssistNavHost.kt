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
import androidx.compose.runtime.collectAsState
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
import com.ardatuncay.focusassist.ui.onboarding.OnboardingScreen
import com.ardatuncay.focusassist.ui.onboarding.OnboardingViewModel
import com.ardatuncay.focusassist.ui.onboarding.OnboardingViewModelFactory
import com.ardatuncay.focusassist.ui.paywall.PaywallScreen
import com.ardatuncay.focusassist.ui.paywall.PaywallViewModel
import com.ardatuncay.focusassist.ui.paywall.PaywallViewModelFactory
import com.ardatuncay.focusassist.ui.settings.SettingsScreen
import com.ardatuncay.focusassist.ui.settings.SettingsViewModel
import com.ardatuncay.focusassist.ui.settings.SettingsViewModelFactory
import com.ardatuncay.focusassist.ui.tasklist.TaskListScreen
import com.ardatuncay.focusassist.ui.tasklist.TaskListViewModel

private sealed class Destination(val route: String, val label: String) {
    data object Onboarding : Destination("onboarding", "Karşılama")
    data object Tasks : Destination("tasks", "Görevler")
    data object Focus : Destination("focus", "Odak")
    data object Settings : Destination("settings", "Ayarlar")
    data object Distractors : Destination("distractors", "Dağıtıcı Uygulamalar")
    data object Paywall : Destination("paywall", "Premium")
    data object Breakdown : Destination("breakdown/{taskTitle}", "Adımlara böl") {
        fun buildRoute(taskTitle: String) = "breakdown/${Uri.encode(taskTitle)}"
    }
}

private val bottomDestinations = listOf(Destination.Tasks, Destination.Focus, Destination.Settings)

// Bu ekranlarda alt navigasyon çubuğu gizleniyor — tam ekran akışlar (onboarding, paywall).
private val fullScreenRoutes = setOf(Destination.Onboarding.route, Destination.Paywall.route)

@Composable
fun FocusAssistNavHost(app: FocusAssistApplication, openFocusRequested: MutableState<Boolean> = mutableStateOf(false)) {
    // İlk açılışta onboarding'e mi yoksa doğrudan görev listesine mi gidileceğine karar vermek için
    // Room'dan tek bir okuma bekleniyor (bkz. UserPreferencesEntity.hasCompletedOnboarding, Faz 5).
    val prefs by app.userPreferencesRepository.observe().collectAsState(initial = null)
    val currentPrefs = prefs ?: return

    val navController = rememberNavController()
    val startDestination = if (currentPrefs.hasCompletedOnboarding) Destination.Tasks.route else Destination.Onboarding.route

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
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination
            val hideBottomBar = currentDestination?.hierarchy?.any { it.route in fullScreenRoutes } == true
            if (!hideBottomBar) {
                NavigationBar {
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
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destination.Onboarding.route) {
                val viewModel: OnboardingViewModel = viewModel(
                    factory = OnboardingViewModelFactory(
                        userPreferencesRepository = app.userPreferencesRepository,
                        taskBreakdownRepository = app.taskBreakdownRepository,
                        taskRepository = app.taskRepository
                    )
                )
                OnboardingScreen(
                    viewModel = viewModel,
                    onFinished = {
                        navController.navigate(Destination.Tasks.route) {
                            popUpTo(Destination.Onboarding.route) { inclusive = true }
                        }
                    },
                    onExplorePremium = {
                        navController.navigate(Destination.Paywall.route) {
                            popUpTo(Destination.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Destination.Tasks.route) {
                val viewModel: TaskListViewModel = viewModel(
                    factory = TaskListViewModelFactory(app.taskRepository, app.taskBreakdownRepository)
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
                    factory = SettingsViewModelFactory(app.userPreferencesRepository, app.subscriptionRepository)
                )
                SettingsScreen(
                    viewModel = viewModel,
                    onManageDistractorsClick = { navController.navigate(Destination.Distractors.route) },
                    onManageSubscriptionClick = { navController.navigate(Destination.Paywall.route) }
                )
            }
            composable(Destination.Distractors.route) {
                val viewModel: DistractorAppsViewModel = viewModel(
                    factory = DistractorAppsViewModelFactory(app, app.distractorAppRepository)
                )
                DistractorAppsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Destination.Paywall.route) {
                val viewModel: PaywallViewModel = viewModel(
                    factory = PaywallViewModelFactory(app, app.subscriptionRepository)
                )
                PaywallScreen(
                    viewModel = viewModel,
                    onClose = {
                        // Onboarding'den geldiyse (back stack'te Onboarding yoksa) doğrudan Görevler'e düş.
                        if (!navController.popBackStack()) {
                            navController.navigate(Destination.Tasks.route) {
                                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable(Destination.Breakdown.route) { backStackEntry ->
                val encodedTitle = backStackEntry.arguments?.getString("taskTitle").orEmpty()
                val taskTitle = Uri.decode(encodedTitle)
                val viewModel: TaskBreakdownViewModel = viewModel(
                    key = encodedTitle,
                    factory = TaskBreakdownViewModelFactory(taskTitle, app.taskBreakdownRepository, app.subscriptionRepository)
                )
                TaskBreakdownScreen(
                    taskTitle = taskTitle,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onUpsellClick = { navController.navigate(Destination.Paywall.route) }
                )
            }
        }
    }
}
