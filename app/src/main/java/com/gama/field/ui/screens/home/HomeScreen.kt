package com.gama.field.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gama.field.ui.components.ActionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToInventory: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToRecords: () -> Unit,
    viewModel: HomeViewModel
) {
    val inventoryCount by viewModel.inventoryCount.collectAsState()
    val usersCount by viewModel.usersCount.collectAsState()
    val syncing by viewModel.syncing.collectAsState()
    val syncResult by viewModel.syncResult.collectAsState()
    val syncSuccess by viewModel.syncSuccess.collectAsState()
    val syncEmpty by viewModel.syncEmpty.collectAsState()
    val oneDriveEmail by viewModel.oneDriveEmail.collectAsState()
    val oneDriveConnecting by viewModel.oneDriveConnecting.collectAsState()

    val scrollState = rememberScrollState()
    val ctx = LocalContext.current
    val activity = ctx as? android.app.Activity

    // Reset sync result after 8 seconds (longer for reading errors)
    androidx.compose.runtime.LaunchedEffect(syncSuccess, syncEmpty) {
        if (syncSuccess != null || syncEmpty != null) {
            kotlinx.coroutines.delay(8000)
            viewModel.resetSyncResult()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Gestión en Campo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ... (Logo and titles same as before)
            Spacer(modifier = Modifier.height(20.dp))
            
            // Logo Gama
            Image(
                painter = painterResource(id = com.gama.field.R.drawable.logo_gama),
                contentDescription = "Logo Gama",
                modifier = Modifier
                    .width(200.dp)
                    .height(120.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Gestión en Campo",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Gama Diseños e Ingeniería",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.tertiary
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Cards de acciones
            ActionCard(
                title = "Inventario de Red",
                description = "Registro de postes, transformadores y vanos.",
                icon = Icons.Outlined.Build,
                onClick = onNavigateToInventory,
                iconColor = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ActionCard(
                title = "Usuarios",
                description = "Levantamiento de información de clientes.",
                icon = Icons.Outlined.People,
                onClick = onNavigateToUsers,
                iconColor = MaterialTheme.colorScheme.secondary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ActionCard(
                title = "Mis Registros",
                description = "Ver datos guardados en el dispositivo.",
                icon = Icons.Outlined.FolderOpen,
                onClick = onNavigateToRecords,
                iconColor = MaterialTheme.colorScheme.tertiary
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // ── Card conexión OneDrive ──────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (oneDriveEmail != null)
                        androidx.compose.ui.graphics.Color(0xFFE3F2FD)
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (oneDriveEmail != null)
                            Icons.Outlined.CloudDone
                        else
                            Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = if (oneDriveEmail != null)
                            androidx.compose.ui.graphics.Color(0xFF1565C0)
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (oneDriveEmail != null) "OneDrive conectado" else "OneDrive desconectado",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (oneDriveEmail != null) {
                            Text(
                                text = oneDriveEmail!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        } else {
                            Text(
                                text = "Inicia sesión con tu cuenta Microsoft",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (oneDriveEmail != null) {
                        TextButton(onClick = { viewModel.disconnectOneDrive() }) {
                            Text("Desconectar", color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        Button(
                            onClick = { activity?.let { viewModel.connectOneDrive(it) } },
                            enabled = !oneDriveConnecting,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            if (oneDriveConnecting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Conectar", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Feedback de sincronización
            syncEmpty?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFFFFF9C4)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color(0xFFFBC02D)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No existen registros pendientes para sincronizar",
                            color = androidx.compose.ui.graphics.Color(0xFFFBC02D),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            syncSuccess?.let { success ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (success) androidx.compose.ui.graphics.Color(0xFFE8F5E9) else androidx.compose.ui.graphics.Color(0xFFFFEBEE)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (success) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = if (success) androidx.compose.ui.graphics.Color(0xFF2E7D32) else androidx.compose.ui.graphics.Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (success) "Proceso ejecutado con éxito" else (syncResult ?: "Error desconocido"),
                            color = if (success) androidx.compose.ui.graphics.Color(0xFF2E7D32) else androidx.compose.ui.graphics.Color(0xFFC62828),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Botón de sincronización
            Button(
                onClick = { viewModel.onSyncClicked(ctx) },
                enabled = !syncing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (syncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CloudUpload,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sincronizar Datos",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            // Espacio extra al final
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
