package com.gama.field

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.gama.field.data.auth.AuthApi
import com.gama.field.data.auth.AuthRepository
import com.gama.field.data.auth.AuthSessionStore
import com.gama.field.data.database.AppDatabase
import com.gama.field.data.repository.InventoryRepository
import com.gama.field.data.repository.PhotoRepository
import com.gama.field.data.repository.UserRepository
import com.gama.field.navigation.AppNavigation
import com.gama.field.ui.screens.home.HomeViewModel
import com.gama.field.ui.screens.inventory.InventoryViewModel
import com.gama.field.ui.screens.login.LoginViewModel
import com.gama.field.ui.screens.users.UsersViewModel
import com.gama.field.ui.screens.splash.DeviceAuthViewModel
import com.gama.field.ui.screens.splash.DeviceAuthViewModelFactory
import com.gama.field.data.auth.DeviceAuthRepository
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
        val authRepository = AuthRepository(
            context = applicationContext,
            authApi = AuthApi(),
            sessionStore = AuthSessionStore(applicationContext)
        )
        val deviceAuthRepository = DeviceAuthRepository(applicationContext)
        val photoRepository = PhotoRepository(database.photoDao())
        
        // Crear ViewModels
        val homeViewModel = HomeViewModel(inventoryRepository, userRepository, photoRepository)
        val inventoryViewModel = InventoryViewModel(inventoryRepository, photoRepository)
        val usersViewModel = UsersViewModel(userRepository, photoRepository)
        val loginViewModel = LoginViewModel(authRepository)
        val deviceAuthViewModel = DeviceAuthViewModelFactory(deviceAuthRepository)
            .create(DeviceAuthViewModel::class.java)
        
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
                        loginViewModel = loginViewModel,
                        deviceAuthViewModel = deviceAuthViewModel,
                        showSplash = isColdStart
                    )
                }
            }
        }
    }
}
