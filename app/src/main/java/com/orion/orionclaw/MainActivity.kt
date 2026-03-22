package com.orion.orionclaw

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.orion.orionclaw.ui.chat.ChatScreen
import com.orion.orionclaw.ui.onboarding.AccessibilityOnboardingScreen
import com.orion.orionclaw.ui.settings.SettingsScreen
import com.orion.orionclaw.ui.settings.SettingsViewModel
import com.orion.orionclaw.ui.setup.SetupScreen
import com.orion.orionclaw.ui.setup.SetupViewModel
import com.orion.orionclaw.ui.theme.OrionClawTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            OrionClawTheme {
                OrionClawNavigation()
            }
        }
    }
}

sealed class Screen(val route: String, val labelRes: Int) {
    data object Chat : Screen("chat", R.string.nav_chat)
    data object Settings : Screen("settings", R.string.nav_settings)
    data object Setup : Screen("setup", 0)
    data object Onboarding : Screen("onboarding", 0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrionClawNavigation() {
    val navController = rememberNavController()
    val bottomScreens = listOf(Screen.Chat, Screen.Settings)

    val setupViewModel: SetupViewModel = hiltViewModel()
    val isConfigured by setupViewModel.isConfigured.collectAsState()
    val startDestination = if (isConfigured) Screen.Chat.route else Screen.Setup.route

    val hideBottomBarRoutes = setOf(Screen.Setup.route, Screen.Onboarding.route)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            if (currentDestination?.route !in hideBottomBarRoutes) {
                NavigationBar {
                    bottomScreens.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    when (screen) {
                                        Screen.Chat -> Icons.Default.ChatBubble
                                        Screen.Settings -> Icons.Default.Settings
                                        else -> Icons.Default.Settings
                                    },
                                    contentDescription = stringResource(screen.labelRes)
                                )
                            },
                            label = { Text(stringResource(screen.labelRes)) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Chat.route) {
                val settingsVm: SettingsViewModel = hiltViewModel()
                ChatScreen(permissionGate = settingsVm.permissionGate)
            }
            composable(Screen.Settings.route) {
                val settingsVm: SettingsViewModel = hiltViewModel()
                SettingsScreen(
                    onNavigateToSetup = {
                        navController.navigate(Screen.Setup.route)
                    },
                    permissionGate = settingsVm.permissionGate,
                    appWhitelist = settingsVm.appWhitelist,
                    capabilityManager = settingsVm.capabilityManager
                )
            }
            composable(Screen.Setup.route) {
                SetupScreen(
                    onSetupComplete = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.Setup.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Onboarding.route) {
                AccessibilityOnboardingScreen(
                    onSkip = {
                        navController.navigate(Screen.Chat.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    },
                    onContinue = {
                        navController.navigate(Screen.Chat.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
