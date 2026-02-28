package com.gama.field.ui.screens.inventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gama.field.ui.components.AppDropdown
import com.gama.field.ui.components.AppTextField
import com.gama.field.utils.createImageFile
import com.gama.field.utils.getUriForFile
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
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showNameDialog by remember { mutableStateOf(false) }
    var currentPhotoName by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            showNameDialog = true
        } else {
            currentPhotoUri = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val photoFile = context.createImageFile()
            val uri = context.getUriForFile(photoFile)
            currentPhotoUri = uri
            cameraLauncher.launch(uri)
        }
    }
    
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            onNavigateBack()
            viewModel.resetSaveSuccess()
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = {
                showNameDialog = false
                currentPhotoUri = null
                currentPhotoName = ""
            },
            title = { Text("Nombre de la foto") },
            text = {
                OutlinedTextField(
                    value = currentPhotoName,
                    onValueChange = { currentPhotoName = it },
                    label = { Text("Ingrese un nombre") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    currentPhotoUri?.let { uri ->
                        val name = currentPhotoName.ifBlank { "Foto ${System.currentTimeMillis()}" }
                        viewModel.addFoto("$name|$uri")
                    }
                    showNameDialog = false
                    currentPhotoName = ""
                    currentPhotoUri = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNameDialog = false
                    currentPhotoUri = null
                    currentPhotoName = ""
                }) { Text("Cancelar") }
            }
        )
    }

    // Auto-save on exit if form is not empty
    DisposableEffect(Unit) {
        onDispose {
            val state = viewModel.formState.value
            if (state.nodo.isNotBlank() || state.estructura.isNotBlank() || state.contrato.isNotBlank()) {
                viewModel.saveInventory(context)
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
            
            AppDropdown(
                value = formState.descripcion,
                onValueChange = { viewModel.updateField("descripcion", it) },
                label = "Descripción (Tipo de elemento)",
                options = listOf(
                    "Apoyo", "Barraje", "Juego cortacircuitos", "Juego cuchillas",
                    "Juego pararrayos", "Pararrayo", "Proteccion_BT", "Reconectador",
                    "Seccionador", "Transformador de Distribución", "Vano de red",
                    "SPT", "Palomilla", "Caja Acometidas"
                )
            )

            AppTextField(
                value = formState.cantidad,
                onValueChange = { viewModel.updateField("cantidad", it) },
                label = "Cantidad (Unidad / Longitud / Vano/Fase)"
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
                label = "Altitud Inicio",
                keyboardType = KeyboardType.Decimal,
                enabled = false
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "GPS Punto Final (opcional)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppTextField(
                    value = formState.latitudFin,
                    onValueChange = { viewModel.updateField("latitudFin", it) },
                    label = "Latitud Fin",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                AppTextField(
                    value = formState.longitudFin,
                    onValueChange = { viewModel.updateField("longitudFin", it) },
                    label = "Longitud Fin",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

            AppTextField(
                value = formState.altitudFin,
                onValueChange = { viewModel.updateField("altitudFin", it) },
                label = "Altitud Fin",
                keyboardType = KeyboardType.Decimal
            )

            Spacer(modifier = Modifier.height(12.dp))

            AppDropdown(
                value = formState.material,
                onValueChange = { viewModel.updateField("material", it) },
                label = "Material",
                options = listOf(
                    "ALUMINIO", "COBRE", "ACERO", "VIDRIO",
                    "CONCRETO", "MADERA", "FIBRA DE VIDRIO", "METALICO"
                )
            )

            AppDropdown(
                value = formState.fasesAlimentacion,
                onValueChange = { viewModel.updateField("fasesAlimentacion", it) },
                label = "Fases de Alimentación",
                options = listOf(
                    "A", "B", "AB", "C", "AC", "BC", "ABC",
                    "AN", "BN", "ABN", "CN", "ACN", "BCN", "ABCN"
                )
            )

            val calibreOptions = listOf(
                "14 AWG", "12 AWG", "10 AWG", "8 AWG", "6 AWG", "4 AWG",
                "2 AWG", "1 AWG", "1/0 AWG", "2/0 AWG", "3/0 AWG", "4/0 AWG",
                "6/0 AWG", "180 kcmil", "250 kcmil", "266 kcmil", "300 kcmil",
                "336 kcmil", "350 kcmil", "397 kcmil", "400 kcmil", "477 kcmil",
                "500 kcmil", "600 kcmil", "605 kcmil", "750 kcmil", "795 kcmil"
            )

            Text(
                text = "Calibre Conductores",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppDropdown(
                    value = formState.calibreConductorR,
                    onValueChange = { viewModel.updateField("calibreConductorR", it) },
                    label = "R",
                    options = calibreOptions,
                    modifier = Modifier.weight(1f)
                )
                AppDropdown(
                    value = formState.calibreConductorS,
                    onValueChange = { viewModel.updateField("calibreConductorS", it) },
                    label = "S",
                    options = calibreOptions,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppDropdown(
                    value = formState.calibreConductorT,
                    onValueChange = { viewModel.updateField("calibreConductorT", it) },
                    label = "T",
                    options = calibreOptions,
                    modifier = Modifier.weight(1f)
                )
                AppDropdown(
                    value = formState.calibreConductorN,
                    onValueChange = { viewModel.updateField("calibreConductorN", it) },
                    label = "N",
                    options = calibreOptions,
                    modifier = Modifier.weight(1f)
                )
            }

            AppDropdown(
                value = formState.tipoConductor,
                onValueChange = { viewModel.updateField("tipoConductor", it) },
                label = "Tipo de Conductor",
                options = listOf("AAAC", "ACAR", "ACSR", "CUAS", "CUDS", "CUTS", "EPR", "semiaislado")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppDropdown(
                    value = formState.sistemaPuestaATierra,
                    onValueChange = { viewModel.updateField("sistemaPuestaATierra", it) },
                    label = "Sistema Puesta a Tierra",
                    options = listOf("SI", "NO"),
                    modifier = Modifier.weight(1f)
                )
                AppDropdown(
                    value = formState.senalizacionSeguridad,
                    onValueChange = { viewModel.updateField("senalizacionSeguridad", it) },
                    label = "Señalización Seguridad",
                    options = listOf("SI", "NO"),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppDropdown(
                    value = formState.alturaApoyo,
                    onValueChange = { viewModel.updateField("alturaApoyo", it) },
                    label = "Altura Apoyo (mts)",
                    options = listOf("8", "10", "12", "14"),
                    modifier = Modifier.weight(1f)
                )
                AppDropdown(
                    value = formState.resistenciaRuptura,
                    onValueChange = { viewModel.updateField("resistenciaRuptura", it) },
                    label = "Resistencia Ruptura (kg-f)",
                    options = listOf("510", "750", "1050", "1350", "2000", "2500"),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppDropdown(
                    value = formState.funcionEstructura,
                    onValueChange = { viewModel.updateField("funcionEstructura", it) },
                    label = "Función de Estructura",
                    options = listOf("RETENCION", "SUSPENSION"),
                    modifier = Modifier.weight(1f)
                )
                AppDropdown(
                    value = formState.tipoConexion,
                    onValueChange = { viewModel.updateField("tipoConexion", it) },
                    label = "Tipo de Conexión",
                    options = listOf("MONOFASICO", "BIFASICO", "TRIFASICO"),
                    modifier = Modifier.weight(1f)
                )
            }

            AppTextField(
                value = formState.serieEquipos,
                onValueChange = { viewModel.updateField("serieEquipos", it) },
                label = "Serie Equipos"
            )

            AppDropdown(
                value = formState.marca,
                onValueChange = { viewModel.updateField("marca", it) },
                label = "Marca (Transformador)",
                options = listOf(
                    "ABB", "ABB-TPL", "AEG", "ALSTHOM", "ANDINA", "AREVA", "ARM",
                    "ARTECHE", "ASEA", "AWA", "BALTEAU", "BBC", "BOWTHORPE.EMP",
                    "CDM", "CEM", "COELME", "COOPER POWER SYSTEMS", "CYBECTEC",
                    "DISICO", "EDEC", "ELSTER", "ENERCELL", "ENSICOM", "FBM",
                    "FYR", "GAMS", "GENERAL ELECTRIC", "GENERICA", "MAGNETRON"
                )
            )

            AppDropdown(
                value = formState.capacidadNominal,
                onValueChange = { viewModel.updateField("capacidadNominal", it) },
                label = "Capacidad Nominal (KVA)",
                options = listOf(
                    "5", "7.5", "10", "15", "20", "25", "30", "37.5",
                    "45", "50", "75", "112.5", "150", "225", "250",
                    "300", "400", "500", "630", "1000"
                )
            )

            AppDropdown(
                value = formState.ubicacionMontaje,
                onValueChange = { viewModel.updateField("ubicacionMontaje", it) },
                label = "Ubicación de Montaje del Transformador",
                options = listOf("Aéreo", "Pedestal", "Subestación")
            )

            AppTextField(
                value = formState.observaciones,
                onValueChange = { viewModel.updateField("observaciones", it) },
                label = "Observaciones",
                singleLine = false,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Evidencia Fotográfica",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val permissionGranted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (permissionGranted) {
                        val photoFile = context.createImageFile()
                        val uri = context.getUriForFile(photoFile)
                        currentPhotoUri = uri
                        cameraLauncher.launch(uri)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Tomar Foto")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tomar Foto")
            }

            if (formState.fotos.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(formState.fotos) { photoData ->
                        val parts = photoData.split("|", limit = 2)
                        val name = parts.getOrNull(0) ?: "Foto"
                        val uriString = parts.getOrNull(1) ?: photoData
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            AsyncImage(
                                model = uriString,
                                contentDescription = name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { viewModel.removeFoto(photoData) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = name,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }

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
                        viewModel.saveInventory(context)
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
