package com.example.kardex.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "calificaciones",
    foreignKeys = [
        ForeignKey(
            entity = AlumnoEntity::class,
            parentColumns = ["id"],
            childColumns = ["alumnoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MateriaEntity::class,
            parentColumns = ["clave"],
            childColumns = ["materiaClave"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CalificacionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alumnoId: Int,
    val materiaClave: String,
    val nota: Double
)
