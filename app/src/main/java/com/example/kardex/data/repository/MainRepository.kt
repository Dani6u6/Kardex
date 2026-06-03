package com.example.kardex.data.repository

import com.example.kardex.data.local.dao.AlumnoDao
import com.example.kardex.data.local.dao.GrupoDao
import com.example.kardex.data.local.dao.KardexDao
import com.example.kardex.data.local.dao.MateriaDao
import com.example.kardex.data.local.entities.AlumnoEntity
import com.example.kardex.data.local.entities.CalificacionEntity
import com.example.kardex.data.local.entities.GrupoEntity
import com.example.kardex.data.local.entities.MateriaEntity
import kotlinx.coroutines.flow.Flow

class MainRepository(
    private val grupoDao: GrupoDao,
    private val alumnoDao: AlumnoDao,
    private val materiaDao: MateriaDao,
    private val kardexDao: KardexDao
) {
    // Grupos
    val allGrupos = grupoDao.getAllGrupos()
    suspend fun insertGrupo(grupo: GrupoEntity): Long = grupoDao.insertGrupo(grupo)
    suspend fun deleteGrupo(grupo: GrupoEntity) = grupoDao.deleteGrupo(grupo)

    // Alumnos
    val allAlumnos = alumnoDao.getAllAlumnos()
    fun getAlumnosByGrupo(grupoId: Int) = alumnoDao.getAlumnosByGrupo(grupoId)
    fun getAlumnoById(id: Int) = alumnoDao.getAlumnoById(id)
    suspend fun insertAlumno(alumno: AlumnoEntity): Long = alumnoDao.insertAlumno(alumno)
    suspend fun updateAlumno(alumno: AlumnoEntity) = alumnoDao.updateAlumno(alumno)
    suspend fun deleteAlumno(alumno: AlumnoEntity) = alumnoDao.deleteAlumno(alumno)

    // Materias
    val allMaterias = materiaDao.getAllMaterias()
    suspend fun insertMateria(materia: MateriaEntity): Long = materiaDao.insertMateria(materia)
    suspend fun deleteMateria(materia: MateriaEntity) = materiaDao.deleteMateria(materia)

    // Kardex
    fun getKardexByAlumno(alumnoId: Int) = kardexDao.getKardexByAlumno(alumnoId)
    val allCalificaciones = kardexDao.getAllCalificaciones()
    suspend fun insertCalificacion(calificacion: CalificacionEntity) = kardexDao.insertCalificacion(calificacion)
    suspend fun deleteCalificacion(calificacion: CalificacionEntity) = kardexDao.deleteCalificacion(calificacion)
}
