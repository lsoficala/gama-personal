package com.gama.field.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.gama.field.ui.screens.records.RecordsScreen
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gama.field.ui.screens.home.HomeScreen
import com.gama.field.ui.screens.home.HomeViewModel
import com.gama.field.ui.screens.inventory.InventoryScreen
import com.gama.field.ui.screens.inventory.InventoryViewModel
import com.gama.field.ui.screens.splash.SplashScreen
import com.gama.field.ui.screens.users.UsersScreen
import com.gama.field.ui.screens.users.UsersViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    inventoryViewModel: InventoryViewModel,
    usersViewModel: UsersViewModel,
    showSplash: Boolean = true
) {
    NavHost(
        navController = navController,
        startDestination = if (showSplash) Screen.Splash.route else Screen.Home.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToInventory = {
                    navController.navigate(Screen.Inventory.route)
                },
                onNavigateToUsers = {
                    navController.navigate(Screen.Users.route)
                },
                onNavigateToRecords = {
                    navController.navigate(Screen.Records.route)
                },
                viewModel = homeViewModel
            )
        }
        
        composable(Screen.Inventory.route) {
            InventoryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                viewModel = inventoryViewModel
            )
        }
        
        composable(Screen.Users.route) {
            UsersScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                viewModel = usersViewModel
            )
        }
        
        composable(Screen.Records.route) {
            val inventoryItems by inventoryViewModel.allInventory.collectAsState()
            val users by usersViewModel.allUsers.collectAsState()
            RecordsScreen(
                inventoryItems = inventoryItems,
                users = users,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
