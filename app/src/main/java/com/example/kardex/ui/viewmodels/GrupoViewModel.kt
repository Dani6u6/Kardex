package com.example.kardex.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kardex.data.local.entities.GrupoEntity
import com.example.kardex.data.repository.MainRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GrupoViewModel(private val repository: MainRepository) : ViewModel() {

    val allGrupos: StateFlow<List<GrupoEntity>> = repository.allGrupos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertGrupo(nombre: String, generacion: String = "") {
        viewModelScope.launch {
            repository.insertGrupo(GrupoEntity(nombre = nombre, generacion = generacion))
        }
    }

    fun deleteGrupo(grupo: GrupoEntity) {
        viewModelScope.launch {
            repository.deleteGrupo(grupo)
        }
    }
}

class GrupoViewModelFactory(private val repository: MainRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GrupoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GrupoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
