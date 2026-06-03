package com.example.kardex.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kardex.data.local.dao.AlumnoDao
import com.example.kardex.data.local.dao.GrupoDao
import com.example.kardex.data.local.dao.KardexDao
import com.example.kardex.data.local.dao.MateriaDao
import com.example.kardex.data.local.entities.AlumnoEntity
import com.example.kardex.data.local.entities.CalificacionEntity
import com.example.kardex.data.local.entities.GrupoEntity
import com.example.kardex.data.local.entities.MateriaEntity

@Database(
    entities = [GrupoEntity::class, AlumnoEntity::class, MateriaEntity::class, CalificacionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun grupoDao(): GrupoDao
    abstract fun alumnoDao(): AlumnoDao
    abstract fun materiaDao(): MateriaDao
    abstract fun kardexDao(): KardexDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kardex_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
