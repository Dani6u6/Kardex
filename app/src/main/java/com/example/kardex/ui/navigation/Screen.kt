package com.example.kardex.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Dashboard : Screen("dashboard", "Inicio")
    object Grupos : Screen("grupos", "Grupos")
    object Alumnos : Screen("alumnos?grupoId={grupoId}", "Alumnos") {
        fun createRoute(grupoId: Int? = null) = if (grupoId != null) "alumnos?grupoId=$grupoId" else "alumnos"
    }
    object Materias : Screen("materias", "Materias")
    object Kardex : Screen("kardex/{alumnoId}", "Kardex") {
        fun createRoute(alumnoId: Int) = "kardex/$alumnoId"
    }

    /**
     * Returns the base route for navigation, stripping parameters if necessary.
     */
    val baseRoute: String
        get() = when (this) {
            is Alumnos -> "alumnos"
            else -> route
        }
}
