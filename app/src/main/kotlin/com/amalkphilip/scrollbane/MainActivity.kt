package com.amalkphilip.scrollbane

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.AppPermission
import com.amalkphilip.scrollbane.core.domain.model.AuthState
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.repository.AuthRepository
import com.amalkphilip.scrollbane.core.domain.repository.InstalledAppRepository
import com.amalkphilip.scrollbane.core.domain.repository.PermissionRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import com.amalkphilip.scrollbane.feature.home.HomeRoute
import com.amalkphilip.scrollbane.feature.leaderboard.LeaderboardRoute
import com.amalkphilip.scrollbane.feature.onboarding.AppPickerScreen
import com.amalkphilip.scrollbane.feature.onboarding.AppPickerUiState
import com.amalkphilip.scrollbane.feature.onboarding.AuthRoute
import com.amalkphilip.scrollbane.feature.onboarding.BackgroundSettingsScreen
import com.amalkphilip.scrollbane.feature.onboarding.OnboardingRoute
import com.amalkphilip.scrollbane.feature.schedules.SchedulesRoute
import com.amalkphilip.scrollbane.feature.screentime.ScreenTimeRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data object OnboardingNavRoute

@Serializable
data object HomeNavRoute

@Serializable
data object SchedulesNavRoute

@Serializable
data object LeaderboardNavRoute

@Serializable
data object ScreenTimeNavRoute

@Serializable
data object AppPickerNavRoute

@Serializable
data object BackgroundSettingsNavRoute

@Serializable
data object AuthNavRoute

private data class TopTab(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var installedAppRepository: InstalledAppRepository

    @Inject
    lateinit var permissionRepository: PermissionRepository

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleAuthDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            val onboardingDone by remember {
                userPreferencesRepository.preferences.map { it.onboardingCompleted }
            }.collectAsStateWithLifecycle(initialValue = null)
            val authState by authRepository.authState.collectAsStateWithLifecycle(initialValue = AuthState.SignedOut)

            ScrollbaneTheme(darkTheme = systemDark) {
                val done = onboardingDone ?: return@ScrollbaneTheme
                ScrollbaneRootNav(
                    onboardingDone = done,
                    authState = authState,
                    userPreferencesRepository = userPreferencesRepository,
                    installedAppRepository = installedAppRepository,
                    permissionRepository = permissionRepository,
                )
            }
        }
        DebugJankTracker.attach(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthDeepLink(intent)
    }

    private fun handleAuthDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "scrollbane" && data.host == "auth-callback") {
            val rawUri = data.toString()
            lifecycleScope.launch {
                authRepository.handleAuthRedirect(rawUri)
            }
        }
    }
}

private fun needsHandlePrompt(
    onboardingDone: Boolean,
    authState: AuthState,
): Boolean {
    if (!onboardingDone) return false
    return authState is AuthState.SignedIn && authState.user.username.isNullOrBlank()
}

@Composable
private fun ScrollbaneBottomBar(
    tabs: List<TopTab>,
    currentDest: androidx.navigation.NavDestination?,
    onSelectTab: (TopTab) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Column {
        HorizontalDivider(thickness = 1.dp, color = colors.border.copy(alpha = 0.65f))
        NavigationBar(
            containerColor = colors.card,
            tonalElevation = 0.dp,
        ) {
            tabs.forEach { tab ->
                val selected = currentDest?.hasRoute(tab.route::class) == true
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                        )
                    },
                    label = { Text(tab.label) },
                    colors =
                        NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            unselectedIconColor = colors.textSecondary,
                            unselectedTextColor = colors.textSecondary,
                            indicatorColor = Color.Transparent,
                        ),
                )
            }
        }
    }
}

@Composable
private fun ScrollbaneRootNav(
    onboardingDone: Boolean,
    authState: AuthState,
    userPreferencesRepository: UserPreferencesRepository,
    installedAppRepository: InstalledAppRepository,
    permissionRepository: PermissionRepository,
) {
    val colors = ScrollbaneTheme.colors
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    androidx.compose.runtime.LaunchedEffect(authState, onboardingDone) {
        if (needsHandlePrompt(onboardingDone, authState) && currentDest?.hasRoute<AuthNavRoute>() != true) {
            navController.navigate(AuthNavRoute) {
                launchSingleTop = true
            }
        }
    }

    val tabs =
        remember {
            listOf(
                TopTab(HomeNavRoute, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
                TopTab(SchedulesNavRoute, "Schedules", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
                TopTab(LeaderboardNavRoute, "Leaderboard", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
                TopTab(ScreenTimeNavRoute, "Screen Time", Icons.Rounded.HourglassBottom, Icons.Outlined.HourglassEmpty),
            )
        }

    val showBottomBar = tabs.any { tab -> currentDest?.hasRoute(tab.route::class) == true }

    Scaffold(
        containerColor = colors.surface,
        bottomBar = {
            if (showBottomBar) {
                ScrollbaneBottomBar(
                    tabs = tabs,
                    currentDest = currentDest,
                    onSelectTab = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        val startDestination = remember { if (onboardingDone) HomeNavRoute else OnboardingNavRoute }
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<OnboardingNavRoute> {
                OnboardingRoute(
                    onFinished = {
                        if (navController.currentDestination?.hasRoute<OnboardingNavRoute>() == true) {
                            navController.navigate(HomeNavRoute) {
                                popUpTo(OnboardingNavRoute) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            composable<HomeNavRoute> {
                HomeRoute(
                    onOpenAppPicker = { navController.navigate(AppPickerNavRoute) },
                    onOpenBackgroundSettings = { navController.navigate(BackgroundSettingsNavRoute) },
                    onOpenAuth = { navController.navigate(AuthNavRoute) },
                )
            }
            composable<SchedulesNavRoute> {
                SchedulesRoute(
                    onOpenBlockedApps = { navController.navigate(AppPickerNavRoute) },
                )
            }
            composable<LeaderboardNavRoute> {
                LeaderboardRoute(
                    onOpenAuth = { navController.navigate(AuthNavRoute) },
                )
            }
            composable<ScreenTimeNavRoute> {
                ScreenTimeRoute()
            }
            composable<AppPickerNavRoute> {
                AppPickerEditRoute(
                    userPreferencesRepository = userPreferencesRepository,
                    installedAppRepository = installedAppRepository,
                    onDone = { navController.popBackStack() },
                )
            }
            composable<BackgroundSettingsNavRoute> {
                BackgroundSettingsScreen(
                    onBack = { navController.popBackStack() },
                    onRequestBatteryExemption = {
                        permissionRepository.openPermissionSettings(AppPermission.BATTERY_OPTIMIZATION)
                    },
                )
            }
            composable<AuthNavRoute> {
                AuthRoute(
                    onAuthenticated = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun AppPickerEditRoute(
    userPreferencesRepository: UserPreferencesRepository,
    installedAppRepository: InstalledAppRepository,
    onDone: () -> Unit,
) {
    val prefs by userPreferencesRepository.preferences.collectAsStateWithLifecycle(initialValue = null)
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var selected by remember(prefs?.blockedPackages) {
        mutableStateOf(prefs?.blockedPackages ?: emptySet())
    }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        apps = installedAppRepository.getLaunchableApps(includeSystemApps = false)
        loading = false
    }

    val filtered =
        remember(apps, search) {
            if (search.isBlank()) {
                apps
            } else {
                val q = search.trim().lowercase()
                apps.filter { it.label.lowercase().contains(q) }
            }
        }

    AppPickerScreen(
        state =
            AppPickerUiState(
                title = "Blocked Apps",
                apps = filtered,
                selectedPackages = selected,
                searchQuery = search,
                isLoading = loading,
                ctaText = "Save (${selected.size} apps)",
            ),
        onSearchQueryChange = { search = it },
        onTogglePackage = { pkg ->
            selected = if (pkg in selected) selected - pkg else selected + pkg
        },
        onSelectAll = { selected = selected + filtered.map { it.packageName } },
        onClearAll = { selected = emptySet() },
        onConfirm = {
            scope.launch {
                userPreferencesRepository.setBlockedPackages(selected)
                onDone()
            }
        },
    )
}
