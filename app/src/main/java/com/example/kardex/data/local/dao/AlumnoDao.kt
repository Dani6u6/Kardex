package com.example.kardex.data.local.dao

import androidx.room.*
import com.example.kardex.data.local.entities.AlumnoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlumnoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlumno(alumno: AlumnoEntity): Long

    @Query("SELECT * FROM alumnos WHERE grupoId = :grupoId ORDER BY nombre ASC")
    fun getAlumnosByGrupo(grupoId: Int): Flow<List<AlumnoEntity>>

    @Query("SELECT * FROM alumnos ORDER BY nombre ASC")
    fun getAllAlumnos(): Flow<List<AlumnoEntity>>

    @Query("SELECT * FROM alumnos WHERE id = :id")
    fun getAlumnoById(id: Int): Flow<AlumnoEntity?>

    @Update
    suspend fun updateAlumno(alumno: AlumnoEntity)

    @Delete
    suspend fun deleteAlumno(alumno: AlumnoEntity)
}
