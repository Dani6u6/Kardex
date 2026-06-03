package com.example.kardex.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.example.kardex.data.local.entities.MateriaEntity
import com.example.kardex.ui.components.GenericDropDown
import com.example.kardex.ui.viewmodels.MateriaViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DetailKardexScreen(
    alumnoId: Int,
    materiaViewModel: MateriaViewModel
) {
    val alumnoFlow = remember(alumnoId) { materiaViewModel.getAlumnoById(alumnoId) }
    val kardexFlow = remember(alumnoId) { materiaViewModel.getKardexByAlumno(alumnoId) }

    val alumno by alumnoFlow.collectAsState(initial = null)
    val kardex by kardexFlow.collectAsState(initial = emptyList())
    val materias by materiaViewModel.allMaterias.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var selectedMateria by remember { mutableStateOf<MateriaEntity?>(null) }
    var nota by remember { mutableStateOf("") }

    val promedioGeneral = remember(kardex) {
        if (kardex.isEmpty()) 0.0 else kardex.map { it.nota }.average()
    }

    val kardexPorSemestre = remember(kardex) {
        kardex.groupBy { it.semestre }.toSortedMap()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Kardex del Alumno") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Calificación")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                alumno?.let {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = it.nombre,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Matrícula: ${it.matricula}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Semestre Actual: ${it.semestreActual}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Promedio General:",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "%.2f", promedioGeneral),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            kardexPorSemestre.forEach { (semestre, calificaciones) ->
                val promedioSemestre = calificaciones.map { it.nota }.average()

                stickyHeader {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(16.dp, 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Semestre $semestre",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Promedio: ${String.format(Locale.getDefault(), "%.2f", promedioSemestre)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                items(calificaciones) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = item.materiaNombre, style = MaterialTheme.typography.titleMedium)
                                Text(text = "Clave: ${item.materiaClave}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = item.nota.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Registrar Calificación") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GenericDropDown(
                            label = "Materia",
                            items = materias,
                            selectedItem = selectedMateria,
                            onItemSelected = { selectedMateria = it },
                            itemToString = { "${it.nombre} (Sem ${it.semestre})" },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = nota,
                            onValueChange = { nota = it },
                            label = { Text("Nota (0.0 - 10.0)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val notaDouble = nota.toDoubleOrNull()
                        if (selectedMateria != null && notaDouble != null) {
                            materiaViewModel.insertCalificacion(alumnoId, selectedMateria!!.clave, notaDouble)
                            nota = ""
                            selectedMateria = null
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
