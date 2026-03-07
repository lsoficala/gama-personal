package com.gama.field.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.LaunchedEffect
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
import com.gama.field.ui.screens.login.LoginScreen
import com.gama.field.ui.screens.login.LoginViewModel
import com.gama.field.ui.screens.splash.SplashScreen
import com.gama.field.ui.screens.users.UsersScreen
import com.gama.field.ui.screens.users.UsersViewModel
import com.gama.field.ui.screens.splash.DeviceAuthViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    inventoryViewModel: InventoryViewModel,
    usersViewModel: UsersViewModel,
    loginViewModel: LoginViewModel,
    deviceAuthViewModel: DeviceAuthViewModel,
    showSplash: Boolean = true
) {
    val initialDestination = if (showSplash) {
        Screen.Splash.route
    } else if (loginViewModel.canAccessWithStoredSession()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                viewModel = deviceAuthViewModel,
                onSplashFinished = {
                    val destination = if (loginViewModel.canAccessWithStoredSession()) {
                        Screen.Home.route
                    } else {
                        Screen.Login.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            val loginUiState by loginViewModel.uiState.collectAsState()
            val loginCompleted by loginViewModel.loginCompleted.collectAsState()

            LaunchedEffect(loginCompleted) {
                if (loginCompleted) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                    loginViewModel.consumeLoginCompleted()
                }
            }

            LoginScreen(
                uiState = loginUiState,
                onUsernameChange = loginViewModel::updateUsername,
                onPasswordChange = loginViewModel::updatePassword,
                onLoginClick = loginViewModel::submitLogin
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
                onLogout = {
                    loginViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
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
