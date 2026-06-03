package com.example.kardex.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kardex.data.local.entities.AlumnoEntity
import com.example.kardex.data.repository.MainRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlumnoViewModel(private val repository: MainRepository) : ViewModel() {

    val allAlumnos: StateFlow<List<AlumnoEntity>> = repository.allAlumnos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertAlumno(nombre: String, matricula: String, grupoId: Int, semestre: Int = 1) {
        viewModelScope.launch {
            repository.insertAlumno(AlumnoEntity(
                nombre = nombre, 
                matricula = matricula, 
                grupoId = grupoId,
                semestreActual = semestre
            ))
        }
    }

    fun updateAlumno(alumno: AlumnoEntity) {
        viewModelScope.launch {
            repository.updateAlumno(alumno)
        }
    }

    fun deleteAlumno(alumno: AlumnoEntity) {
        viewModelScope.launch {
            repository.deleteAlumno(alumno)
        }
    }
}

class AlumnoViewModelFactory(private val repository: MainRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AlumnoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AlumnoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
