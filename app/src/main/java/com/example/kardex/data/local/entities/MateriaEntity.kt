package com.example.kardex.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materias")
data class MateriaEntity(
    @PrimaryKey val clave: String,
    val nombre: String,
    val semestre: Int
)
