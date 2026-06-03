package com.example.kardex.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kardex.data.local.dao.KardexResult
import com.example.kardex.data.local.entities.AlumnoEntity
import com.example.kardex.data.local.entities.CalificacionEntity
import com.example.kardex.data.local.entities.MateriaEntity
import com.example.kardex.data.repository.MainRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MateriaViewModel(private val repository: MainRepository) : ViewModel() {

    val allMaterias: StateFlow<List<MateriaEntity>> = repository.allMaterias
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertMateria(clave: String, nombre: String, semestre: Int) {
        viewModelScope.launch {
            repository.insertMateria(MateriaEntity(clave = clave, nombre = nombre, semestre = semestre))
        }
    }

    fun deleteMateria(materia: MateriaEntity) {
        viewModelScope.launch {
            repository.deleteMateria(materia)
        }
    }

    fun getKardexByAlumno(alumnoId: Int): Flow<List<KardexResult>> {
        return repository.getKardexByAlumno(alumnoId)
    }

    fun getAlumnoById(alumnoId: Int): Flow<AlumnoEntity?> {
        return repository.getAlumnoById(alumnoId)
    }

    fun insertCalificacion(alumnoId: Int, materiaClave: String, nota: Double) {
        viewModelScope.launch {
            repository.insertCalificacion(
                CalificacionEntity(alumnoId = alumnoId, materiaClave = materiaClave, nota = nota)
            )
        }
    }
}

class MateriaViewModelFactory(private val repository: MainRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MateriaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MateriaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
