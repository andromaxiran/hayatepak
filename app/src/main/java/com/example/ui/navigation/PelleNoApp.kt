package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.PelleNoViewModel
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SosScreen
import com.example.ui.screens.StepsGoalsScreen

private const val ROUTE_HOME = "home"
private const val ROUTE_STEPS = "steps"
private const val ROUTE_INSIGHTS = "insights"
private const val ROUTE_SETTINGS = "settings"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainDestinations = listOf(
    NavDestination(ROUTE_HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(ROUTE_STEPS, R.string.nav_steps, Icons.Rounded.Flag, Icons.Outlined.Flag, "nav_steps"),
    NavDestination(ROUTE_INSIGHTS, R.string.nav_insights, Icons.Rounded.Insights, Icons.Outlined.Insights, "nav_insights"),
    NavDestination(ROUTE_SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun PelleNoApp(
    viewModel: PelleNoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSosOverlay by rememberSaveable { mutableStateOf(false) }
    var isBiometricPromptActive by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && !isBiometricPromptActive) {
                viewModel.lockAppIfEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (!state.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    if (!state.profile.onboardingCompleted) {
        OnboardingScreen(
            onComplete = { profile -> viewModel.completeOnboarding(profile) }
        )
        return
    }

    if (state.profile.appLockEnabled && state.profile.pinHash.isNotEmpty() && !isUnlocked) {
        AppLockScreen(
            biometricEnabled = state.profile.biometricEnabled,
            onVerifyPin = { candidate -> viewModel.verifyPinAndUnlock(candidate) },
            onBiometricSuccess = { viewModel.unlockWithBiometric() },
            onBiometricPromptStateChanged = { active -> isBiometricPromptActive = active }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    val navigateTo: (String) -> Unit = { route ->
        if (route != currentRoute) {
            navController.navigate(route) {
                popUpTo(ROUTE_HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            mainDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            mainDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                state = state,
                                onOpenSos = { showSosOverlay = true },
                                onRefreshQuote = { viewModel.nextMotivationalQuote() },
                                onSaveCheckIn = { day, mood, craving, triggers, note ->
                                    viewModel.saveDailyCheckIn(day, mood, craving, triggers, note)
                                },
                                onLogUsage = { amount, note ->
                                    viewModel.logUsage(amount, note)
                                },
                                onNavigateToSteps = { navigateTo(ROUTE_STEPS) },
                                onNavigateToInsights = { navigateTo(ROUTE_INSIGHTS) }
                            )
                        }
                        composable(ROUTE_STEPS) {
                            StepsGoalsScreen(
                                state = state,
                                onAddGoal = { title, cat -> viewModel.addGoal(title, cat) },
                                onUpdateGoal = { goal, title, cat -> viewModel.updateGoal(goal, title, cat) },
                                onToggleGoal = { goal -> viewModel.toggleGoal(goal) },
                                onDeleteGoal = { goal -> viewModel.deleteGoal(goal) },
                                onToggleTaperStep = { step -> viewModel.toggleTaperStep(step) },
                                onAddTaperStep = { title, s, e, maxD, note ->
                                    viewModel.addCustomTaperStep(title, s, e, maxD, note)
                                },
                                onSaveTaperStep = { step -> viewModel.saveTaperStep(step) },
                                onDeleteTaperStep = { step -> viewModel.deleteTaperStep(step) },
                                onRegenerateTaperPlan = {
                                    viewModel.regenerateTaperPlan(
                                        baselineAmount = state.profile.baselineDailyAmount,
                                        weeks = state.profile.taperWeeks,
                                        unitLabel = state.profile.unitLabel
                                    )
                                }
                            )
                        }
                        composable(ROUTE_INSIGHTS) {
                            InsightsScreen(
                                state = state,
                                onSaveCheckIn = { day, mood, craving, triggers, note ->
                                    viewModel.saveDailyCheckIn(day, mood, craving, triggers, note)
                                },
                                onDeleteCheckIn = { day -> viewModel.deleteCheckIn(day) },
                                onDeleteUsageLog = { log -> viewModel.deleteUsageLog(log) }
                            )
                        }
                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                state = state,
                                onUpdateProfile = { updated, rebuild ->
                                    viewModel.updateProfile(updated, rebuild)
                                },
                                onRecordRelapse = { trigger, note ->
                                    viewModel.recordRelapse(trigger, note)
                                },
                                onEnableOrUpdatePin = { pin, biometric ->
                                    viewModel.enableOrUpdatePin(pin, biometric)
                                },
                                onDisableAppLock = { currentPin ->
                                    viewModel.disableAppLock(currentPin)
                                },
                                onToggleBiometric = { enabled ->
                                    viewModel.setBiometricEnabled(enabled)
                                },
                                onWipeAllData = {
                                    viewModel.wipeAllData()
                                },
                                onShowMessage = { msg -> viewModel.emitMessage(msg) }
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSosOverlay,
            enter = fadeIn() + slideInVertically { it / 5 },
            exit = fadeOut() + slideOutVertically { it / 5 }
        ) {
            SosScreen(
                state = state,
                onClose = { showSosOverlay = false }
            )
        }
    }
}
