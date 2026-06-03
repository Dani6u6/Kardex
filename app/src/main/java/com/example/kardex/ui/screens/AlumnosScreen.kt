package com.example.kardex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kardex.data.local.entities.AlumnoEntity
import com.example.kardex.data.local.entities.GrupoEntity
import com.example.kardex.ui.components.AlumnoCard
import com.example.kardex.ui.components.DeleteConfirmationDialog
import com.example.kardex.ui.components.GenericDropDown
import com.example.kardex.ui.viewmodels.AlumnoViewModel
import com.example.kardex.ui.viewmodels.GrupoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlumnosScreen(
    alumnoViewModel: AlumnoViewModel,
    grupoViewModel: GrupoViewModel,
    initialGrupoId: Int? = null,
    onAlumnoClick: (Int) -> Unit
) {
    val alumnos by alumnoViewModel.allAlumnos.collectAsState()
    val grupos by grupoViewModel.allGrupos.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<AlumnoEntity?>(null) }
    
    var nombreAlumno by remember { mutableStateOf("") }
    var matricula by remember { mutableStateOf("") }
    var selectedGrupo by remember { mutableStateOf<GrupoEntity?>(null) }
    var semestreActual by remember { mutableStateOf("1") }

    var searchQuery by remember { mutableStateOf("") }
    var filterGrupo by remember { mutableStateOf<GrupoEntity?>(null) }
    var alumnoToDelete by remember { mutableStateOf<AlumnoEntity?>(null) }

    // Initialize filter if initialGrupoId is provided or cleared
    LaunchedEffect(grupos, initialGrupoId) {
        if (grupos.isNotEmpty()) {
            filterGrupo = if (initialGrupoId != null) {
                grupos.find { it.id == initialGrupoId }
            } else {
                null
            }
        }
    }

    val filteredAlumnos = remember(searchQuery, filterGrupo, alumnos) {
        alumnos.filter { alumno ->
            val matchesSearch = alumno.nombre.contains(searchQuery, ignoreCase = true) || 
                               alumno.matricula.contains(searchQuery, ignoreCase = true)
            val matchesGrupo = filterGrupo == null || alumno.grupoId == filterGrupo?.id
            matchesSearch && matchesGrupo
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar por nombre o matrícula...") },
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                    )
                })
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GenericDropDown(
                        label = if (filterGrupo == null) "Todos los Grupos" else filterGrupo!!.nombre,
                        items = listOf(null) + grupos,
                        selectedItem = filterGrupo,
                        onItemSelected = { filterGrupo = it },
                        itemToString = { it?.nombre ?: "Todos los Grupos" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Alumno")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(filteredAlumnos) { alumno ->
                AlumnoCard(
                    alumno = alumno,
                    onDelete = { alumnoToDelete = alumno },
                    onEdit = { 
                        showEditDialog = alumno
                        nombreAlumno = alumno.nombre
                    },
                    onPromote = {
                        alumnoViewModel.updateAlumno(alumno.copy(semestreActual = alumno.semestreActual + 1))
                    },
                    onClick = { onAlumnoClick(alumno.id) }
                )
            }
        }

        if (alumnoToDelete != null) {
            DeleteConfirmationDialog(
                onDismissRequest = { alumnoToDelete = null },
                onConfirm = {
                    alumnoToDelete?.let { alumnoViewModel.deleteAlumno(it) }
                    alumnoToDelete = null
                },
                itemName = alumnoToDelete?.nombre ?: ""
            )
        }

        // Add Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Nuevo Alumno") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nombreAlumno,
                            onValueChange = { nombreAlumno = it },
                            label = { Text("Nombre Completo") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = matricula,
                            onValueChange = { matricula = it },
                            label = { Text("Matrícula") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = semestreActual,
                            onValueChange = { if (it.all { c -> c.isDigit() }) semestreActual = it },
                            label = { Text("Semestre Actual") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        GenericDropDown(
                            label = "Seleccionar Grupo",
                            items = grupos,
                            selectedItem = selectedGrupo,
                            onItemSelected = { selectedGrupo = it },
                            itemToString = { it.nombre },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val sem = semestreActual.toIntOrNull() ?: 1
                        if (nombreAlumno.isNotBlank() && matricula.isNotBlank() && selectedGrupo != null) {
                            alumnoViewModel.insertAlumno(nombreAlumno, matricula, selectedGrupo!!.id, sem)
                            nombreAlumno = ""
                            matricula = ""
                            semestreActual = "1"
                            selectedGrupo = null
                            showAddDialog = false
                        }
                    }) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Edit Name Dialog
        if (showEditDialog != null) {
            AlertDialog(
                onDismissRequest = { showEditDialog = null },
                title = { Text("Editar Alumno") },
                text = {
                    OutlinedTextField(
                        value = nombreAlumno,
                        onValueChange = { nombreAlumno = it },
                        label = { Text("Nombre Completo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        showEditDialog?.let {
                            alumnoViewModel.updateAlumno(it.copy(nombre = nombreAlumno))
                        }
                        showEditDialog = null
                        nombreAlumno = ""
                    }) {
                        Text("Actualizar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
