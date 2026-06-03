package com.example.kardex.data.local.dao

import androidx.room.*
import com.example.kardex.data.local.entities.MateriaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MateriaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMateria(materia: MateriaEntity): Long

    @Query("SELECT * FROM materias ORDER BY nombre ASC")
    fun getAllMaterias(): Flow<List<MateriaEntity>>

    @Delete
    suspend fun deleteMateria(materia: MateriaEntity)
}
