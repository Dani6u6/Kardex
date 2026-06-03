package com.example.kardex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kardex.ui.screens.AlumnosScreen
import com.example.kardex.ui.screens.DashboardScreen
import com.example.kardex.ui.screens.DetailKardexScreen
import com.example.kardex.ui.screens.GruposScreen
import com.example.kardex.ui.screens.MateriasScreen
import com.example.kardex.ui.viewmodels.AlumnoViewModel
import com.example.kardex.ui.viewmodels.DashboardViewModel
import com.example.kardex.ui.viewmodels.GrupoViewModel
import com.example.kardex.ui.viewmodels.MateriaViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    grupoViewModel: GrupoViewModel,
    alumnoViewModel: AlumnoViewModel,
    materiaViewModel: MateriaViewModel,
    dashboardViewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(viewModel = dashboardViewModel)
        }
        composable(Screen.Grupos.route) {
            GruposScreen(
                viewModel = grupoViewModel,
                onGrupoClick = { grupoId ->
                    navController.navigate(Screen.Alumnos.createRoute(grupoId))
                }
            )
        }
        composable(
            route = Screen.Alumnos.route,
            arguments = listOf(navArgument("grupoId") { 
                type = NavType.IntType
                defaultValue = -1 
            })
        ) { backStackEntry ->
            val grupoId = backStackEntry.arguments?.getInt("grupoId") ?: -1
            AlumnosScreen(
                alumnoViewModel = alumnoViewModel,
                grupoViewModel = grupoViewModel,
                initialGrupoId = if (grupoId == -1) null else grupoId,
                onAlumnoClick = { alumnoId ->
                    navController.navigate(Screen.Kardex.createRoute(alumnoId))
                }
            )
        }
        composable(Screen.Materias.route) {
            MateriasScreen(viewModel = materiaViewModel)
        }
        composable(
            route = Screen.Kardex.route,
            arguments = listOf(navArgument("alumnoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val alumnoId = backStackEntry.arguments?.getInt("alumnoId") ?: 0
            DetailKardexScreen(
                alumnoId = alumnoId,
                materiaViewModel = materiaViewModel
            )
        }
    }
}
