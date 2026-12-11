package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.navigation.NamazRoutes
import com.example.ui.screens.ActivityStatsScreen
import com.example.ui.screens.CallProtectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrayerTimeSettingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SilentModeScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportAboutScreen
import com.example.ui.screens.TrustedContactsScreen
import com.example.ui.theme.NamazGuardTheme
import com.example.ui.theme.NamazTheme
import com.example.ui.theme.stringsFor
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }

            NamazGuardTheme(variation = prefs.themeVariation) {
                NamazGuardRoot(viewModel = viewModel)
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun NamazGuardRoot(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val prayerUiState by viewModel.prayerUiState.collectAsStateWithLifecycle()
    val trustedContacts by viewModel.trustedContacts.collectAsStateWithLifecycle()
    val blockedCalls by viewModel.blockedCalls.collectAsStateWithLifecycle()
    val totalBlocked by viewModel.totalBlockedCount.collectAsStateWithLifecycle()
    val todayBlocked by viewModel.todayBlockedCount.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val isUpdatingLocation by viewModel.isUpdatingLocation.collectAsStateWithLifecycle()

    val strings = stringsFor(prefs.language)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomTabs = listOf(
        BottomNavItem(NamazRoutes.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
        BottomNavItem(NamazRoutes.ANALYTICS, strings.navAnalytics, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_analytics"),
        BottomNavItem(NamazRoutes.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
        BottomNavItem(NamazRoutes.MORE, strings.navMore, Icons.Rounded.Menu, Icons.Outlined.Menu, "nav_more")
    )
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NamazTheme.colors.bgDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NamazBottomNavBar(
                    items = bottomTabs,
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(NamazRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = NamazRoutes.SPLASH,
                enterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 12 }
                },
                exitTransition = {
                    fadeOut(tween(180))
                },
                popEnterTransition = {
                    fadeIn(tween(240))
                },
                popExitTransition = {
                    fadeOut(tween(200)) + slideOutHorizontally(tween(220)) { it / 12 }
                }
            ) {
                composable(NamazRoutes.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            val target = if (prefs.onboardingCompleted) {
                                NamazRoutes.HOME
                            } else {
                                NamazRoutes.ONBOARDING
                            }
                            navController.navigate(target) {
                                popUpTo(NamazRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NamazRoutes.ONBOARDING) {
                    val canPop = navController.previousBackStackEntry != null
                    OnboardingScreen(
                        strings = strings,
                        permissions = permissions,
                        showBackButton = canPop,
                        onRefreshPermissions = { viewModel.refreshPermissions() },
                        onBack = { navController.popBackStack() },
                        onGetStarted = {
                            viewModel.completeOnboarding()
                            navController.navigate(NamazRoutes.HOME) {
                                popUpTo(NamazRoutes.ONBOARDING) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(NamazRoutes.HOME) {
                    HomeScreen(
                        strings = strings,
                        language = prefs.language,
                        protectionActive = prefs.protectionActive,
                        prayerUiState = prayerUiState,
                        onToggleProtection = { viewModel.setProtectionActive(it) },
                        onTogglePrayer = { type, enabled -> viewModel.setPrayerEnabled(type, enabled) },
                        onOpenMenu = {
                            navController.navigate(NamazRoutes.MORE) {
                                popUpTo(NamazRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(NamazRoutes.SETTINGS)
                        },
                        onSeeAllPrayers = {
                            navController.navigate(NamazRoutes.PRAYER_TIME_SETTINGS)
                        }
                    )
                }

                composable(NamazRoutes.ANALYTICS) {
                    val canPop = navController.previousBackStackEntry?.destination?.route != NamazRoutes.HOME &&
                        navController.previousBackStackEntry != null
                    ActivityStatsScreen(
                        strings = strings,
                        totalBlocked = totalBlocked,
                        todayBlocked = todayBlocked,
                        blockedCalls = blockedCalls,
                        showBackButton = canPop,
                        onBack = { navController.popBackStack() },
                        onClearHistory = { viewModel.clearBlockedHistory() },
                        onTrustNumber = { num, cb -> viewModel.addTrustedContact(num, "Trusted", cb) },
                        onShowMessage = ::showMessage
                    )
                }

                composable(NamazRoutes.SETTINGS) {
                    val isTopTab = navController.previousBackStackEntry == null
                    SettingsScreen(
                        strings = strings,
                        prefs = prefs,
                        showBackButton = !isTopTab,
                        onBack = { navController.popBackStack() },
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onSelectTheme = { viewModel.setThemeVariation(it) },
                        onToggleSilentMode = { viewModel.setSilentModeEnabled(it) },
                        onOpenPrayerTimeSettings = { navController.navigate(NamazRoutes.PRAYER_TIME_SETTINGS) },
                        onOpenCallProtection = { navController.navigate(NamazRoutes.CALL_PROTECTION) },
                        onOpenSilentMode = { navController.navigate(NamazRoutes.SILENT_MODE) },
                        onOpenTrustedContacts = { navController.navigate(NamazRoutes.TRUSTED_CONTACTS) },
                        onOpenSupportAbout = { navController.navigate(NamazRoutes.SUPPORT_ABOUT) }
                    )
                }

                composable(NamazRoutes.MORE) {
                    MoreScreen(
                        strings = strings,
                        prefs = prefs,
                        onOpenCallProtection = { navController.navigate(NamazRoutes.CALL_PROTECTION) },
                        onOpenSilentMode = { navController.navigate(NamazRoutes.SILENT_MODE) },
                        onOpenTrustedContacts = { navController.navigate(NamazRoutes.TRUSTED_CONTACTS) },
                        onOpenPrayerTimeSettings = { navController.navigate(NamazRoutes.PRAYER_TIME_SETTINGS) },
                        onOpenSetupWizard = { navController.navigate(NamazRoutes.ONBOARDING) },
                        onOpenSupportAbout = { navController.navigate(NamazRoutes.SUPPORT_ABOUT) },
                        onSelectTheme = { viewModel.setThemeVariation(it) }
                    )
                }

                composable(NamazRoutes.PRAYER_TIME_SETTINGS) {
                    PrayerTimeSettingsScreen(
                        strings = strings,
                        prefs = prefs,
                        schedule = prayerUiState.schedule,
                        isUpdatingLocation = isUpdatingLocation,
                        onBack = { navController.popBackStack() },
                        onSelectMode = { viewModel.setPrayerTimeMode(it) },
                        onSelectCity = { viewModel.selectCityLocation(it) },
                        onFetchGpsLocation = {
                            viewModel.fetchDeviceLocation { ok, msg ->
                                showMessage(if (ok) "Location updated: $msg" else msg)
                            }
                        },
                        onSetManualPrayerTime = { type, mins -> viewModel.setManualPrayerTime(type, mins) },
                        onShowMessage = ::showMessage
                    )
                }

                composable(NamazRoutes.CALL_PROTECTION) {
                    CallProtectionScreen(
                        strings = strings,
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                        onSelectDuration = { viewModel.setRejectionDuration(it) },
                        onToggleBlockUnknown = { viewModel.setBlockUnknownCalls(it) },
                        onToggleBlockPrivate = { viewModel.setBlockPrivateNumbers(it) },
                        onToggleAllowRepeated = { viewModel.setAllowRepeatedCalls(it) },
                        onOpenTrustedContacts = { navController.navigate(NamazRoutes.TRUSTED_CONTACTS) }
                    )
                }

                composable(NamazRoutes.SILENT_MODE) {
                    SilentModeScreen(
                        strings = strings,
                        prefs = prefs,
                        permissions = permissions,
                        onBack = { navController.popBackStack() },
                        onToggleSilentMode = { viewModel.setSilentModeEnabled(it) },
                        onToggleVibration = { viewModel.setVibrateDuringSilent(it) },
                        onSetPrePrayerMinutes = { viewModel.setSilentPrePrayerMinutes(it) },
                        onRefreshPermissions = { viewModel.refreshPermissions() }
                    )
                }

                composable(NamazRoutes.TRUSTED_CONTACTS) {
                    TrustedContactsScreen(
                        strings = strings,
                        contacts = trustedContacts,
                        onBack = { navController.popBackStack() },
                        onAddContact = { num, label, cb -> viewModel.addTrustedContact(num, label, cb) },
                        onRemoveContact = { viewModel.removeTrustedContact(it) },
                        onShowMessage = ::showMessage
                    )
                }

                composable(NamazRoutes.SUPPORT_ABOUT) {
                    SupportAboutScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onShowMessage = ::showMessage
                    )
                }
            }
        }
    }
}

@Composable
private fun NamazBottomNavBar(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val colors = NamazTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.navBarBg)
            .border(
                width = 0.8.dp,
                color = colors.glassBorder.copy(alpha = 0.55f),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            )
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                val tint = if (selected) colors.accentPrimary else colors.textSecondary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(item.route) }
                        .padding(vertical = 6.dp)
                        .testTag(item.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(23.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
