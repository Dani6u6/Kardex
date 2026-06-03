package com.example.kardex.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kardex.data.local.entities.GrupoEntity
import com.example.kardex.ui.components.DeleteConfirmationDialog
import com.example.kardex.ui.viewmodels.GrupoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GruposScreen(
    viewModel: GrupoViewModel,
    onGrupoClick: (Int) -> Unit
) {
    val grupos by viewModel.allGrupos.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var nombreGrupo by remember { mutableStateOf("") }
    var generacion by remember { mutableStateOf("") }
    
    var searchQuery by remember { mutableStateOf("") }
    var grupoToDelete by remember { mutableStateOf<GrupoEntity?>(null) }

    val filteredGrupos = remember(searchQuery, grupos) {
        if (searchQuery.isEmpty()) grupos
        else grupos.filter { it.nombre.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filtrar grupos...") },
                    modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                )
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Grupo")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(filteredGrupos) { grupo ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { onGrupoClick(grupo.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Grupo: ${grupo.nombre}", style = MaterialTheme.typography.titleMedium)
                            Text(text = "Generación: ${grupo.generacion}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { grupoToDelete = grupo }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            }
        }

        if (grupoToDelete != null) {
            DeleteConfirmationDialog(
                onDismissRequest = { grupoToDelete = null },
                onConfirm = {
                    grupoToDelete?.let { viewModel.deleteGrupo(it) }
                    grupoToDelete = null
                },
                itemName = grupoToDelete?.nombre ?: ""
            )
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Nuevo Grupo") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nombreGrupo,
                            onValueChange = { nombreGrupo = it },
                            label = { Text("Nombre del Grupo (ej. TI-71)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = generacion,
                            onValueChange = { generacion = it },
                            label = { Text("Generación (ej. 2021-2025)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (nombreGrupo.isNotBlank()) {
                            viewModel.insertGrupo(nombreGrupo, generacion)
                            nombreGrupo = ""
                            generacion = ""
                            showDialog = false
                        }
                    }) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
