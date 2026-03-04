package com.gama.field.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object Inventory : Screen("inventory")
    object Users : Screen("users")
    object Records : Screen("records")
}
