package com.example.upiicsatutors.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UpiicsaTutorsDao {

    // --- ALUMNOS Y TUTORES ---
    @Upsert
    suspend fun upsertAlumno(alumno: AlumnoEntity)

    @Upsert
    suspend fun upsertAlumnos(alumnos: List<AlumnoEntity>)

    @Query("SELECT * FROM alumnos WHERE boleta = :boleta LIMIT 1")
    fun observarAlumnoPorBoleta(boleta: String): Flow<AlumnoEntity?>

    @Query("SELECT * FROM alumnos WHERE firebaseUid = :uid LIMIT 1")
    fun observarAlumnoPorUid(uid: String): Flow<AlumnoEntity?>

    @Query("SELECT * FROM alumnos WHERE firebaseUid = :uid LIMIT 1")
    suspend fun obtenerAlumnoPorUid(uid: String): AlumnoEntity?

    @Query("SELECT * FROM alumnos WHERE esTutor = 1 AND disponible = 1 ORDER BY calificacionPromedio DESC")
    fun observarTutoresDisponibles(): Flow<List<AlumnoEntity>>

    // --- MATERIAS Y RELACIÓN N:M ---
    @Upsert
    suspend fun upsertMaterias(materias: List<MateriaEntity>)

    @Query("SELECT * FROM materias ORDER BY nombre ASC")
    fun observarMaterias(): Flow<List<MateriaEntity>>

    @Upsert
    suspend fun upsertTutorMaterias(relaciones: List<TutorMateriaCrossRef>)

    @Query("DELETE FROM tutor_materia WHERE boletaTutor = :boletaTutor")
    suspend fun limpiarMateriasDeTutor(boletaTutor: String)

    @Query("""
        SELECT m.* FROM materias m
        INNER JOIN tutor_materia tm ON m.idMateria = tm.idMateria
        WHERE tm.boletaTutor = :boletaTutor
    """)
    fun observarMateriasDeTutor(boletaTutor: String): Flow<List<MateriaEntity>>

    @Query("""
        SELECT a.* FROM alumnos a
        INNER JOIN tutor_materia tm ON a.boleta = tm.boletaTutor
        WHERE tm.idMateria = :idMateria AND a.esTutor = 1 AND a.disponible = 1
        ORDER BY a.calificacionPromedio DESC
    """)
    fun observarTutoresPorMateria(idMateria: Int): Flow<List<AlumnoEntity>>

    // --- DISPONIBILIDAD ---
    @Upsert
    suspend fun upsertDisponibilidades(horarios: List<DisponibilidadTutorEntity>)

    @Query("DELETE FROM disponibilidad_tutor WHERE boletaTutor = :boletaTutor")
    suspend fun limpiarDisponibilidadDeTutor(boletaTutor: String)

    @Query("SELECT * FROM disponibilidad_tutor WHERE boletaTutor = :boletaTutor")
    fun observarDisponibilidadTutor(boletaTutor: String): Flow<List<DisponibilidadTutorEntity>>

    // --- ASESORÍAS ---
    @Upsert
    suspend fun upsertAsesoria(asesoria: AsesoriaEntity)

    @Upsert
    suspend fun upsertAsesorias(asesorias: List<AsesoriaEntity>)

    @Query("""
        SELECT * FROM asesorias 
        WHERE boletaTutor = :boleta OR boletaTutorado = :boleta 
        ORDER BY fechaTimestamp DESC
    """)
    fun observarAsesoriasDeUsuario(boleta: String): Flow<List<AsesoriaEntity>>

    // --- RESEÑAS ---
    @Upsert
    suspend fun upsertResena(resena: ResenaEntity)

    @Upsert
    suspend fun upsertResenas(resenas: List<ResenaEntity>)

    @Query("SELECT * FROM resenas WHERE boletaEvaluado = :boletaTutor ORDER BY fechaCreacion DESC")
    fun observarResenasDeTutor(boletaTutor: String): Flow<List<ResenaEntity>>
}