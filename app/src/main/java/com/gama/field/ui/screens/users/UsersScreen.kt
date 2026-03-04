package com.gama.field.ui.screens.users

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import coil.compose.AsyncImage
import com.gama.field.ui.components.AppTextField
import com.gama.field.ui.components.CheckboxGroup
import com.gama.field.ui.components.RadioButtonGroup
import com.gama.field.utils.createImageFile
import com.gama.field.utils.getUriForFile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    onNavigateBack: () -> Unit,
    viewModel: UsersViewModel
) {
    val formState by viewModel.formState.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            currentPhotoUri?.let { uri ->
                viewModel.addFoto("Foto|${uri}")
                currentPhotoUri = null
            }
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

    // Auto-save on exit if form is not empty
    DisposableEffect(Unit) {
        onDispose {
            val state = viewModel.formState.value
            if (state.codigoUsuario.isNotBlank() || state.direccion.isNotBlank() || state.contador.isNotBlank()) {
                viewModel.saveUser()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Usuarios") },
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
                text = "Datos del Usuario",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            AppTextField(
                value = formState.codigoUsuario,
                onValueChange = { viewModel.updateField("codigoUsuario", it) },
                label = "Código Usuario",
                error = formState.errors["codigoUsuario"],
                enabled = true
            )
            AppTextField(
                value = formState.direccion,
                onValueChange = { viewModel.updateField("direccion", it) },
                label = "Dirección",
                enabled = true
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppTextField(
                    value = formState.contador,
                    onValueChange = { viewModel.updateField("contador", it) },
                    label = "Contador / Serie",
                    modifier = Modifier.weight(1f),
                    enabled = true
                )
                AppTextField(
                    value = formState.marca,
                    onValueChange = { viewModel.updateField("marca", it) },
                    label = "Marca",
                    modifier = Modifier.weight(1f),
                    enabled = true
                )
            }

            AppTextField(
                value = formState.codigoNodo,
                onValueChange = { viewModel.updateField("codigoNodo", it) },
                label = "Código Nodo",
                enabled = true
            )

            RadioButtonGroup(
                label = "Acometida",
                options = listOf("M", "T", "B"),
                selectedOption = formState.acometida,
                onOptionSelected = { viewModel.updateField("acometida", it) }
            )
            
            CheckboxGroup(
                label = "Fases",
                options = listOf("A", "B", "C", "N"),
                selectedOptions = formState.fases,
                onOptionToggle = { viewModel.toggleFase(it) }
            )
            
            AppTextField(
                value = formState.carga,
                onValueChange = { viewModel.updateField("carga", it) },
                label = "Carga Inst. (KW)",
                keyboardType = KeyboardType.Decimal
            )
            
            RadioButtonGroup(
                label = "Tipo Servicio",
                options = listOf("R", "C", "I"),
                selectedOption = formState.tipoServicio,
                onOptionSelected = { viewModel.updateField("tipoServicio", it) }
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
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { viewModel.saveUser(context) },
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
                    text = "Guardar Usuario",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
