package com.example.kardex.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kardex.data.local.entities.MateriaEntity
import com.example.kardex.ui.components.DeleteConfirmationDialog
import com.example.kardex.ui.components.MateriaCard
import com.example.kardex.ui.viewmodels.MateriaViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MateriasScreen(viewModel: MateriaViewModel) {
    val materias by viewModel.allMaterias.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var claveMateria by remember { mutableStateOf("") }
    var nombreMateria by remember { mutableStateOf("") }
    var semestreMateria by remember { mutableStateOf("1") }
    
    var searchQuery by remember { mutableStateOf("") }
    var materiaToDelete by remember { mutableStateOf<MateriaEntity?>(null) }
    
    // State for expanded/collapsed semesters
    val expandedSemesters = remember { mutableStateMapOf<Int, Boolean>() }

    val filteredMaterias = remember(searchQuery, materias) {
        val filtered = if (searchQuery.isEmpty()) materias
        else materias.filter { 
            it.nombre.contains(searchQuery, ignoreCase = true) || 
            it.clave.contains(searchQuery, ignoreCase = true) 
        }
        filtered.groupBy { it.semestre }.toSortedMap()
    }

    // Initialize expanded semesters if searching
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotEmpty()) {
            filteredMaterias.keys.forEach { expandedSemesters[it] = true }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filtrar materias...") },
                    modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                )
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Materia")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            filteredMaterias.forEach { (semestre, list) ->
                val isExpanded = expandedSemesters[semestre] ?: true
                
                stickyHeader {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { expandedSemesters[semestre] = !isExpanded }
                            .padding(16.dp, 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Semestre $semestre (${list.size} materias)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Colapsar" else "Expandir"
                        )
                    }
                }
                
                if (isExpanded) {
                    items(list) { materia ->
                        MateriaCard(
                            materia = materia,
                            onDelete = { materiaToDelete = materia }
                        )
                    }
                }
            }
        }

        if (materiaToDelete != null) {
            DeleteConfirmationDialog(
                onDismissRequest = { materiaToDelete = null },
                onConfirm = {
                    materiaToDelete?.let { viewModel.deleteMateria(it) }
                    materiaToDelete = null
                },
                itemName = materiaToDelete?.nombre ?: ""
            )
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Nueva Materia") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = claveMateria,
                            onValueChange = { claveMateria = it },
                            label = { Text("Clave (ej. PROG101)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = nombreMateria,
                            onValueChange = { nombreMateria = it },
                            label = { Text("Nombre de la Materia") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = semestreMateria,
                            onValueChange = { if (it.all { char -> char.isDigit() }) semestreMateria = it },
                            label = { Text("Semestre (1-10)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val sem = semestreMateria.toIntOrNull() ?: 1
                        if (claveMateria.isNotBlank() && nombreMateria.isNotBlank()) {
                            viewModel.insertMateria(claveMateria, nombreMateria, sem)
                            claveMateria = ""
                            nombreMateria = ""
                            semestreMateria = "1"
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
