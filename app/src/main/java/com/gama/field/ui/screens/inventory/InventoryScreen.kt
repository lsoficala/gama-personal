package com.gama.field.ui.screens.inventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.Manifest
import android.app.Activity
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gama.field.ui.components.AppTextField
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: InventoryViewModel
) {
    val formState by viewModel.formState.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var locationCaptured by remember { mutableStateOf(false) }
    
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            onNavigateBack()
            viewModel.resetSaveSuccess()
        }
    }

    // Auto-save on exit if form is not empty
    DisposableEffect(Unit) {
        onDispose {
            val state = viewModel.formState.value
            if (state.nodo.isNotBlank() || state.estructura.isNotBlank() || state.contrato.isNotBlank()) {
                viewModel.saveInventory()
            }
        }
    }

    // On first composition try to capture location and populate lat/long/alt
    

    suspend fun fetchLocationOnce(ctx: Context): Location? = suspendCancellableCoroutine { cont ->
        try {
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            var found: Location? = null
            try { found = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (_: Exception) {}
            if (found == null) {
                try { found = lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) } catch (_: Exception) {}
            }

            if (found != null) {
                cont.resume(found)
                return@suspendCancellableCoroutine
            }

            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    try { lm.removeUpdates(this) } catch (_: Exception) {}
                    if (!cont.isCompleted) cont.resume(location)
                }
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
            }

            try {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, listener)
            } catch (_: Exception) {
                try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 0L, 0f, listener) } catch (_: Exception) {}
            }

            cont.invokeOnCancellation {
                try { lm.removeUpdates(listener) } catch (_: Exception) {}
            }
        } catch (e: Exception) {
            if (!cont.isCompleted) cont.resume(null)
        }
    }

    LaunchedEffect(Unit) {
        val activity = context as? Activity
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != android.content.pm.PackageManager.PERMISSION_GRANTED && activity != null) {
            ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
            kotlinx.coroutines.delay(800)
        }
        try {
            val loc = fetchLocationOnce(context)
            loc?.let {
                val lat = String.format(java.util.Locale.US, "%.6f", it.latitude)
                val lon = String.format(java.util.Locale.US, "%.6f", it.longitude)
                val alt = String.format(java.util.Locale.US, "%.2f", if (it.hasAltitude()) it.altitude else 0.0)
                viewModel.updateField("latitud", lat)
                viewModel.updateField("longitud", lon)
                viewModel.updateField("altitud", alt)
            }
        } catch (_: Exception) {}
        // No forzar el teclado, usar el comportamiento por defecto de Compose
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Inventario de Red") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            Text(
                text = "Datos Generales",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppTextField(
                    value = formState.fecha,
                    onValueChange = { viewModel.updateField("fecha", it) },
                    label = "Fecha",
                    modifier = Modifier.weight(1f)
                )
                
                AppTextField(
                    value = formState.nodo,
                    onValueChange = { viewModel.updateField("nodo", it) },
                    label = "Nodo",
                    modifier = Modifier.weight(1f),
                    error = formState.errors["nodo"]
                )
            }
            
            AppTextField(
                value = formState.contrato,
                onValueChange = { viewModel.updateField("contrato", it) },
                label = "Contrato"
            )
            
            AppTextField(
                value = formState.municipio,
                onValueChange = { viewModel.updateField("municipio", it) },
                label = "Municipio"
            )
            
            AppTextField(
                value = formState.sector,
                onValueChange = { viewModel.updateField("sector", it) },
                label = "Sector"
            )
            
            AppTextField(
                value = formState.subestacion,
                onValueChange = { viewModel.updateField("subestacion", it) },
                label = "Subestación"
            )
            
            AppTextField(
                value = formState.codigoLinea,
                onValueChange = { viewModel.updateField("codigoLinea", it) },
                label = "Código Línea"
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Detalle Estructura",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            AppTextField(
                value = formState.estructura,
                onValueChange = { viewModel.updateField("estructura", it) },
                label = "No. Estructura",
                error = formState.errors["estructura"]
            )
            
            AppTextField(
                value = formState.descripcion,
                onValueChange = { viewModel.updateField("descripcion", it) },
                label = "Descripción",
                singleLine = false,
                maxLines = 3
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppTextField(
                    value = formState.latitud,
                    onValueChange = {},
                    label = "Latitud",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                    enabled = false
                )
                AppTextField(
                    value = formState.longitud,
                    onValueChange = {},
                    label = "Longitud",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                    enabled = false
                )
            }
            
            AppTextField(
                value = formState.altitud,
                onValueChange = {},
                label = "Altitud",
                keyboardType = KeyboardType.Decimal,
                enabled = false
            )

            AppTextField(
                value = formState.material,
                onValueChange = { viewModel.updateField("material", it) },
                label = "Material"
            )
            
            AppTextField(
                value = formState.observaciones,
                onValueChange = { viewModel.updateField("observaciones", it) },
                label = "Observaciones",
                singleLine = false,
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            val scope = rememberCoroutineScope()
            Button(
                onClick = {
                    scope.launch {
                        // Ensure we have lat/long before saving; if missing try to fetch once more
                        if (viewModel.formState.value.latitud.isBlank() || viewModel.formState.value.longitud.isBlank()) {
                            try {
                                val loc = fetchLocationOnce(context)
                                loc?.let {
                                    val lat = String.format(java.util.Locale.US, "%.6f", it.latitude)
                                    val lon = String.format(java.util.Locale.US, "%.6f", it.longitude)
                                    val alt = String.format(java.util.Locale.US, "%.2f", if (it.hasAltitude()) it.altitude else 0.0)
                                    viewModel.updateField("latitud", lat)
                                    viewModel.updateField("longitud", lon)
                                    viewModel.updateField("altitud", alt)
                                }
                            } catch (_: Exception) {}
                        }
                        viewModel.saveInventory()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Save,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Guardar Registro",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
