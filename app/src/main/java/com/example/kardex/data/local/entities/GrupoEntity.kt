package com.example.kardex.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "grupos",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class GrupoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val generacion: String = ""
)
