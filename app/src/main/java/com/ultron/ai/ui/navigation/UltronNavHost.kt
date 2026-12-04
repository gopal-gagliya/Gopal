package com.ultron.ai.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ultron.ai.ai.GeminiService
import com.ultron.ai.data.SettingsRepository
import com.ultron.ai.ui.chat.ChatScreen
import com.ultron.ai.ui.coding.CodingLabScreen
import com.ultron.ai.ui.dashboard.DashboardScreen
import com.ultron.ai.ui.phone.PhoneControlScreen
import com.ultron.ai.ui.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val PHONE = "phone"
    const val CODING = "coding"
    const val SETTINGS = "settings"
}

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun UltronNavHost(
    settingsRepository: SettingsRepository,
    geminiService: GeminiService
) {
    val navController = rememberNavController()

    val destinations = listOf(
        BottomDestination(Routes.HOME, "Home", Icons.Filled.Home),
        BottomDestination(Routes.CHAT, "AI Chat", Icons.Filled.Chat),
        BottomDestination(Routes.PHONE, "Phone", Icons.Filled.PhoneAndroid),
        BottomDestination(Routes.CODING, "Coding", Icons.Filled.Code),
        BottomDestination(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
    )

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination

            NavigationBar {
                destinations.forEach { destination ->
                    val selected = currentDestination
                        ?.hierarchy
                        ?.any { it.route == destination.route } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                DashboardScreen(
                    settingsRepository = settingsRepository,
                    onOpenChat = { navController.navigate(Routes.CHAT) },
                    onOpenPhoneControl = { navController.navigate(Routes.PHONE) },
                    onOpenCodingLab = { navController.navigate(Routes.CODING) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }

            composable(Routes.CHAT) {
                ChatScreen(
                    settingsRepository = settingsRepository,
                    geminiService = geminiService
                )
            }

            composable(Routes.PHONE) {
                PhoneControlScreen()
            }

            composable(Routes.CODING) {
                CodingLabScreen(
                    settingsRepository = settingsRepository,
                    geminiService = geminiService
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settingsRepository = settingsRepository,
                    geminiService = geminiService
                )
            }
        }
    }
}
