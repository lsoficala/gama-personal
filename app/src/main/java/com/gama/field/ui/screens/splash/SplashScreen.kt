package com.gama.field.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gama.field.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.CircularProgressIndicator
import com.gama.field.ui.screens.splash.DeviceAuthViewModel
import com.gama.field.ui.screens.splash.DeviceAuthState

@Composable
fun SplashScreen(
    viewModel: DeviceAuthViewModel,
    onSplashFinished: () -> Unit
) {
    val topGradientHeight = remember { Animatable(0f) }
    val bottomGradientHeight = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(key1 = true) {
        viewModel.checkDeviceAuthorization()
        // Animación de degradados brotando
        launch {
            topGradientHeight.animateTo(
                targetValue = 0.35f,
                animationSpec = tween(
                    durationMillis = 1800,
                    easing = FastOutSlowInEasing
                )
            )
        }
        launch {
            bottomGradientHeight.animateTo(
                targetValue = 0.35f,
                animationSpec = tween(
                    durationMillis = 1800,
                    easing = FastOutSlowInEasing
                )
            )
        }
        
        // Esperar un poco y mostrar el texto
        delay(700)
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1000
            )
        )
    }

    LaunchedEffect(authState) {
        if (authState == DeviceAuthState.AUTHORIZED) {
            delay(1200) // Small delay for aesthetic purposes when authorized
            onSplashFinished()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        // Degradado superior (azul a blanco) - brota desde arriba
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(topGradientHeight.value)
                .align(Alignment.TopCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A699D), // Azul Gama
                            Color.White
                        )
                    )
                )
        )
        
        // Degradado inferior (blanco a verde) - brota desde abajo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(bottomGradientHeight.value)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFF78B23F)  // Verde Gama
                        )
                    )
                )
        )
        
        // Contenido central
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.align(Alignment.Center)
        ) {
            // Logo sin animación (quieto)
            Image(
                painter = painterResource(id = R.drawable.logo_gama),
                contentDescription = "Logo Gama",
                modifier = Modifier
                    .width(250.dp)
                    .height(150.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Texto con animación de opacidad
            Text(
                text = "GAMA",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A699D), // Azul Gama para contraste
                modifier = Modifier.alpha(alpha.value)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Diseños e Ingeniería",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF78B23F), // Verde Gama para contraste
                modifier = Modifier.alpha(alpha.value)
            )

            if (com.gama.field.BuildConfig.DEBUG) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "VERSIÓN DE PRUEBA",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Red,
                    modifier = Modifier.alpha(alpha.value)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (authState == DeviceAuthState.LOADING) {
                CircularProgressIndicator(color = Color(0xFF1A699D))
            } else if (authState == DeviceAuthState.UNAUTHORIZED) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Dispositivo no autorizado",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
            }
        }
    }
}
