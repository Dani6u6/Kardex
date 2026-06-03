package com.example.kardex.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kardex.data.local.entities.AlumnoEntity
import com.example.kardex.data.local.entities.CalificacionEntity
import com.example.kardex.data.local.entities.GrupoEntity
import com.example.kardex.data.local.entities.MateriaEntity
import com.example.kardex.data.repository.MainRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class DashboardStats(
    val totalGrupos: Int = 0,
    val totalAlumnos: Int = 0,
    val totalMaterias: Int = 0,
    val promedioGeneral: Double = 0.0,
    val mejorPromedio: Double = 0.0,
    val mejorAlumno: String = "N/A"
)

class DashboardViewModel(private val repository: MainRepository) : ViewModel() {

    val stats: StateFlow<DashboardStats> = combine(
        repository.allGrupos,
        repository.allAlumnos,
        repository.allMaterias,
        repository.allCalificaciones
    ) { grupos, alumnos, materias, calificaciones ->
        val promGen = if (calificaciones.isEmpty()) 0.0 else calificaciones.map { it.nota }.average()

        val promedioPorAlumno = calificaciones.groupBy { it.alumnoId }
            .mapValues { it.value.map { c -> c.nota }.average() }

        val mejorEntry = promedioPorAlumno.maxByOrNull { it.value }
        val mejorPromedio = mejorEntry?.value ?: 0.0
        val mejorAlumnoId = mejorEntry?.key

        DashboardStats(
            totalGrupos = grupos.size,
            totalAlumnos = alumnos.size,
            totalMaterias = materias.size,
            promedioGeneral = promGen,
            mejorPromedio = mejorPromedio,
            mejorAlumno = if (mejorAlumnoId != null) {
                // Since we don't have a direct sync way to get the name from ID in this Flow easily without another collect
                // we'll just show "ID: $id" for now or the UI will handle it if we improve this.
                // Alternatively, we can use the 'alumnos' list we already have here!
                alumnos.find { it.id == mejorAlumnoId }?.nombre ?: "N/A"
            } else "N/A"
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    fun seedTestData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val gen = "2021-2025"

                // Comprehensive list of subjects by semester for both careers
                val lisiSubjects = mapOf(
                    1 to listOf("Introducción a la Programación", "Álgebra Lineal", "Fundamentos de TI", "Inglés I", "Desarrollo Humano"),
                    2 to listOf("Cálculo Integral", "Programación Orientada a Objetos", "Estructuras de Datos", "Circuitos Lógicos", "Ética Profesional"),
                    3 to listOf("Cálculo Multivariado", "Probabilidad y Estadística", "Sistemas Digitales", "Inglés II", "Administración"),
                    4 to listOf("Análisis de Algoritmos", "Bases de Datos Avanzadas", "Sistemas Operativos", "Redes de Computadoras", "Ingeniería de Software I"),
                    5 to listOf("Lenguajes Formales", "Graficación", "Metodologías de Desarrollo", "Redes Inalámbricas", "Economía"),
                    6 to listOf("Compiladores", "Sistemas Distribuidos", "Arquitectura de Software", "Calidad de Software", "Ingeniería de Software II"),
                    7 to listOf("Inteligencia Artificial", "Cómputo Móvil", "Taller de Investigación I", "Seguridad en Redes", "Sistemas Embebidos"),
                    8 to listOf("Robótica", "Ciencia de Datos", "Taller de Investigación II", "Auditoría de Sistemas", "Residencia")
                )

                val liSubjects = mapOf(
                    1 to listOf("Fundamentos de Computación", "Matemáticas Discretas", "Algoritmos", "Comunicación", "Contabilidad"),
                    2 to listOf("Bases de Datos I", "Arquitectura de Computadoras", "Programación Visual", "Inglés Técnico", "Derecho Informático"),
                    3 to listOf("Análisis de Sistemas", "Redes de Área Local", "Investigación de Operaciones", "Finanzas", "Mercadotecnia"),
                    4 to listOf("Diseño de Interfaces", "Programación Web", "Sistemas Gestores de BD", "Telecomunicaciones", "Sistemas de Información"),
                    5 to listOf("Comercio Electrónico", "Multimedia", "Administración de Proyectos", "Sistemas de Decisión", "Legislación"),
                    6 to listOf("Administración de Servidores", "Seguridad Informática", "Desarrollo Web Fullstack", "Gestión de Proyectos TI", "Auditoría de Sistemas"),
                    7 to listOf("Consultoría de TI", "Planeación Estratégica", "Emprendimiento", "Calidad en TI", "Tópicos de LI 1"),
                    8 to listOf("Inteligencia de Negocios", "Minería de Datos", "Computación en la Nube", "Tópicos de LI 2", "Seminario de Titulación")
                )

                val groupsToCreate = listOf(
                    Triple("LISI-2", 2, lisiSubjects),
                    Triple("LISI-4", 4, lisiSubjects),
                    Triple("LI-6", 6, liSubjects),
                    Triple("LI-8", 8, liSubjects)
                )

                val studentNames = listOf(
                    "Juan Pérez", "María García", "Carlos López", "Ana Torres", "Luis Rodriguez",
                    "Elena Sánchez", "Roberto Gomez", "Lucía Díaz", "Fernando Ruiz", "Sofía Morales",
                    "Diego Ortega", "Valentina Cruz", "Javier Hernandez", "Camila Flores", "Andrés Romero",
                    "Gabriela Vargas", "Ricardo Mendoza", "Isabella Castro", "Manuel Solis", "Victoria Rios"
                )

                var studentIdx = 0

                groupsToCreate.forEach { (grupoNombre, semestreActual, careerSubjects) ->
                    val grupoId = repository.insertGrupo(GrupoEntity(nombre = grupoNombre, generacion = gen)).toInt()

                    // Ensure all subjects up to current semester are in the database
                    val prefix = grupoNombre.takeWhile { it.isLetter() }
                    for (s in 1..semestreActual) {
                        careerSubjects[s]?.forEachIndexed { i, name ->
                            val clave = "${prefix}${s}${i + 1}"
                            repository.insertMateria(MateriaEntity(clave = clave, nombre = name, semestre = s))
                        }
                    }

                    // Insert 5 students for each group
                    repeat(5) {
                        if (studentIdx < studentNames.size) {
                            val nombre = studentNames[studentIdx]
                            val matricula = "${semestreActual}024${Random.nextInt(1000, 9999)}"
                            val alumnoId = repository.insertAlumno(AlumnoEntity(
                                nombre = nombre,
                                matricula = matricula,
                                grupoId = grupoId,
                                semestreActual = semestreActual
                            )).toInt()

                            // Assign grades for ALL subjects from semester 1 up to current
                            for (s in 1..semestreActual) {
                                careerSubjects[s]?.forEachIndexed { i, _ ->
                                    val clave = "${prefix}${s}${i + 1}"
                                    repository.insertCalificacion(CalificacionEntity(
                                        alumnoId = alumnoId,
                                        materiaClave = clave,
                                        nota = Random.nextInt(7, 11).toDouble()
                                    ))
                                }
                            }
                            studentIdx++
                        }
                    }
                }
                onComplete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

class DashboardViewModelFactory(private val repository: MainRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
