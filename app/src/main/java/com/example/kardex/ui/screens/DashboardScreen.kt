package com.example.kardex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kardex.ui.viewmodels.DashboardViewModel

import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val stats by viewModel.stats.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isSeeding by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("Dashboard de Control") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Resumen General",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            val statItems = listOf(
                "Grupos" to stats.totalGrupos.toString(),
                "Alumnos" to stats.totalAlumnos.toString(),
                "Materias" to stats.totalMaterias.toString(),
                "Promedio Gral" to String.format(Locale.getDefault(), "%.2f", stats.promedioGeneral)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(statItems) { (label, value) ->
                    StatCard(label, value)
                }
                item {
                    StatCard("Mejor Alumno", stats.mejorAlumno)
                }
                item {
                    StatCard("Mejor Promedio", String.format(Locale.getDefault(), "%.2f", stats.mejorPromedio))
                }
            }

            if (isSeeding) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                Text("Generando datos...", style = MaterialTheme.typography.bodyMedium)
            } else {
                Button(
                    onClick = {
                        isSeeding = true
                        viewModel.seedTestData {
                            isSeeding = false
                            scope.launch {
                                snackbarHostState.showSnackbar("Datos de prueba generados con éxito")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Text("Insertar Datos de Prueba")
                }
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                )
            )
        }
    }
}
