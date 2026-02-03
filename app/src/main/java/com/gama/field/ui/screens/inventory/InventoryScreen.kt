package com.gama.field.ui.screens.inventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gama.field.ui.components.AppTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: InventoryViewModel
) {
    val formState by viewModel.formState.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val scrollState = rememberScrollState()
    
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            onNavigateBack()
            viewModel.resetSaveSuccess()
        }
    }

    Scaffold(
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
                .fillMaxSize()
                .padding(paddingValues)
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
                    onValueChange = { viewModel.updateField("latitud", it) },
                    label = "Latitud",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                
                AppTextField(
                    value = formState.longitud,
                    onValueChange = { viewModel.updateField("longitud", it) },
                    label = "Longitud",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }
            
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
            
            Button(
                onClick = { viewModel.saveInventory() },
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
