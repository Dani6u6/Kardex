package com.example.kardex

import android.app.Application
import com.example.kardex.data.local.AppDatabase
import com.example.kardex.data.repository.MainRepository

class KardexApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { 
        MainRepository(
            database.grupoDao(),
            database.alumnoDao(),
            database.materiaDao(),
            database.kardexDao()
        )
    }
}
