package com.example.kardex.data.local.dao

import androidx.room.*
import com.example.kardex.data.local.entities.GrupoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GrupoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrupo(grupo: GrupoEntity): Long

    @Query("SELECT * FROM grupos ORDER BY nombre ASC")
    fun getAllGrupos(): Flow<List<GrupoEntity>>

    @Delete
    suspend fun deleteGrupo(grupo: GrupoEntity)
}
