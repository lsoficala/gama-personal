package com.gama.field.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Inventory : Screen("inventory")
    object Users : Screen("users")
    object Records : Screen("records")
}
