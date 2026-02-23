package com.gama.field

import android.os.Bundle
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.gama.field.data.database.AppDatabase
import com.gama.field.data.repository.InventoryRepository
import com.gama.field.data.repository.UserRepository
import com.gama.field.data.sync.OneDriveAuthManager
import com.gama.field.navigation.AppNavigation
import com.gama.field.ui.screens.home.HomeViewModel
import com.gama.field.ui.screens.inventory.InventoryViewModel
import com.gama.field.ui.screens.users.UsersViewModel
import com.gama.field.ui.theme.GamaFieldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Detectar si es un cold start (primera vez que se abre la app)
        val isColdStart = savedInstanceState == null
        
        // Inicializar base de datos y repositorios
        val database = AppDatabase.getDatabase(applicationContext)
        val inventoryRepository = InventoryRepository(database.inventoryDao())
        val userRepository = UserRepository(database.userDao())
        
        // Crear ViewModels
        val homeViewModel = HomeViewModel(inventoryRepository, userRepository)
        val inventoryViewModel = InventoryViewModel(inventoryRepository)
        val usersViewModel = UsersViewModel(userRepository)

        // Inicializar autenticación Microsoft (OneDrive) y cargar sesión cacheada
        homeViewModel.initOneDrive(applicationContext)
        
        // Quitamos la lógica de acceso directo anclado que generaba múltiples íconos

        setContent {
            GamaFieldTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavigation(
                        navController = navController,
                        homeViewModel = homeViewModel,
                        inventoryViewModel = inventoryViewModel,
                        usersViewModel = usersViewModel,
                        showSplash = isColdStart
                    )
                }
            }
        }
    }
}
