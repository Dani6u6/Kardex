package com.example.kardex.data.local.dao

import androidx.room.*
import com.example.kardex.data.local.entities.CalificacionEntity
import kotlinx.coroutines.flow.Flow

data class KardexResult(
    val materiaNombre: String,
    val materiaClave: String,
    val nota: Double,
    val semestre: Int
)

@Dao
interface KardexDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalificacion(calificacion: CalificacionEntity)

    @Query("""
        SELECT m.nombre as materiaNombre, m.clave as materiaClave, c.nota, m.semestre 
        FROM calificaciones c 
        INNER JOIN materias m ON c.materiaClave = m.clave 
        WHERE c.alumnoId = :alumnoId
        ORDER BY m.semestre ASC, m.nombre ASC
    """)
    fun getKardexByAlumno(alumnoId: Int): Flow<List<KardexResult>>

    @Query("SELECT * FROM calificaciones")
    fun getAllCalificaciones(): Flow<List<CalificacionEntity>>
    
    @Delete
    suspend fun deleteCalificacion(calificacion: CalificacionEntity)
}
