package com.example.gamerchatapp.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

// Sealed class to define the main navigation items
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Rooms : Screen("rooms", "Rooms", Icons.Default.Chat)
    object Store : Screen("store", "Store", Icons.Default.Store)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
}

val items = listOf(
    Screen.Rooms,
    Screen.Store,
    Screen.Profile,
)

import com.solana.mobilewalletadapter.clientlib.MobileWalletAdapterClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(walletAddress: String, walletClient: MobileWalletAdapterClient) {
    val navController = rememberNavController()
    val mainContentNavController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) },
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Rooms.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Rooms.route) { RoomListScreen(navController = mainContentNavController, walletAddress = walletAddress) }
            composable(Screen.Store.route) { StoreScreen(walletAddress = walletAddress, walletClient = walletClient) }
            composable(Screen.Profile.route) { ProfileScreen(walletAddress = walletAddress) }
        }
    }
}
