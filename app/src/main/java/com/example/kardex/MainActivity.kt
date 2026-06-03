package com.example.kardex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kardex.ui.navigation.NavGraph
import com.example.kardex.ui.navigation.Screen
import com.example.kardex.ui.viewmodels.AlumnoViewModel
import com.example.kardex.ui.viewmodels.AlumnoViewModelFactory
import com.example.kardex.ui.viewmodels.DashboardViewModel
import com.example.kardex.ui.viewmodels.DashboardViewModelFactory
import com.example.kardex.ui.viewmodels.GrupoViewModel
import com.example.kardex.ui.viewmodels.GrupoViewModelFactory
import com.example.kardex.ui.viewmodels.MateriaViewModel
import com.example.kardex.ui.viewmodels.MateriaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                KardexApp()
            }
        }
    }
}

@Composable
fun KardexApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repository = (context.applicationContext as KardexApplication).repository

    val grupoViewModel: GrupoViewModel = viewModel(factory = GrupoViewModelFactory(repository))
    val alumnoViewModel: AlumnoViewModel = viewModel(factory = AlumnoViewModelFactory(repository))
    val materiaViewModel: MateriaViewModel = viewModel(factory = MateriaViewModelFactory(repository))
    val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModelFactory(repository))

    val items = listOf(
        Screen.Dashboard to Icons.Default.Home,
        Screen.Grupos to Icons.Default.Groups,
        Screen.Alumnos to Icons.Default.Person,
        Screen.Materias to Icons.Default.MenuBook
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { (screen, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            val route = screen.baseRoute
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavGraph(
            navController = navController,
            grupoViewModel = grupoViewModel,
            alumnoViewModel = alumnoViewModel,
            materiaViewModel = materiaViewModel,
            dashboardViewModel = dashboardViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
