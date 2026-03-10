package com.gama.field.ui.screens.records

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gama.field.data.model.InventoryItem
import com.gama.field.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    inventoryItems: List<InventoryItem>,
    users: List<User>,
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Inventario (${inventoryItems.size})", "Usuarios (${users.size})")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Registros") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Volver")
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
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                        icon = {
                            Icon(
                                imageVector = if (index == 0) Icons.Outlined.Build else Icons.Outlined.People,
                                contentDescription = null
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> InventoryList(inventoryItems)
                1 -> UsersList(users)
            }
        }
    }
}

@Composable
private fun InventoryList(items: List<InventoryItem>) {
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No hay registros de inventario guardados",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items) { item ->
            InventoryCard(item)
        }
    }
}

@Composable
private fun InventoryCard(item: InventoryItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nodo: ${item.nodo.ifBlank { "-" }}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.fecha.ifBlank { "-" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (item.estructura.isNotBlank()) {
                RecordField("Estructura", item.estructura)
            }
            if (item.descripcion.isNotBlank()) {
                RecordField("Descripción", item.descripcion)
            }
            RecordField("Municipio", item.municipio.ifBlank { "-" })
            RecordField("Sector", item.sector.ifBlank { "-" })
            if (item.subestacion.isNotBlank()) {
                RecordField("Subestación", item.subestacion)
            }
            if (item.latitud.isNotBlank() && item.longitud.isNotBlank()) {
                RecordField("GPS", "${item.latitud}, ${item.longitud}")
            }
            if (item.fotos.isNotEmpty()) {
                RecordField("Fotos", "${item.fotos.size} foto(s)")
            }
        }
    }
}

@Composable
private fun UsersList(users: List<User>) {
    if (users.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No hay registros de usuarios guardados",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(users) { user ->
            UserCard(user)
        }
    }
}

@Composable
private fun UserCard(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Transformador: ${user.transformador.ifBlank { "-" }}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            RecordField("Dirección", user.direccion.ifBlank { "-" })
            if (user.contador.isNotBlank()) RecordField("Contador", user.contador)
            if (user.marca.isNotBlank()) RecordField("Marca", user.marca)
            if (user.codigoNodo.isNotBlank()) RecordField("Cód. Nodo", user.codigoNodo)
            if (user.acometida.isNotBlank()) RecordField("Acometida", user.acometida)
            if (user.fases.isNotEmpty()) RecordField("Fases", user.fases.joinToString(", "))
            if (user.carga.isNotBlank()) RecordField("Carga Inst.", "${user.carga} KW")
            if (user.tipoServicio.isNotBlank()) RecordField("Tipo Servicio", user.tipoServicio)
        }
    }
}

@Composable
private fun RecordField(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 1.dp)) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
