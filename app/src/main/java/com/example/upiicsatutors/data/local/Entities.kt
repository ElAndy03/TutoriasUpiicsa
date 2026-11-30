package com.example.upiicsatutors.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "alumnos",
    indices = [
        Index(value = ["firebaseUid"], unique = true),
        Index(value = ["correoInstitucional"], unique = true)
    ]
)
data class AlumnoEntity(
    @PrimaryKey val boleta: String,
    val firebaseUid: String,
    val nombre: String,
    val apellidos: String,
    val correoInstitucional: String,
    val telefono: String,
    val carrera: String,
    val semestre: Int,
    val promedio: Double,
    val fotoUrl: String? = null,
    val esTutor: Boolean = false,
    val disponible: Boolean = true,
    val calificacionPromedio: Double = 0.0,
    val totalResenas: Int = 0
)

@Entity(
    tableName = "materias",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class MateriaEntity(
    @PrimaryKey(autoGenerate = true) val idMateria: Int = 0,
    val nombre: String,
    val academia: String,
    val carrera: String? = null
)

@Entity(
    tableName = "tutor_materia",
    primaryKeys = ["boletaTutor", "idMateria"],
    foreignKeys = [
        ForeignKey(
            entity = AlumnoEntity::class,
            parentColumns = ["boleta"],
            childColumns = ["boletaTutor"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MateriaEntity::class,
            parentColumns = ["idMateria"],
            childColumns = ["idMateria"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idMateria"])]
)
data class TutorMateriaCrossRef(
    val boletaTutor: String,
    val idMateria: Int
)

@Entity(
    tableName = "disponibilidad_tutor",
    foreignKeys = [
        ForeignKey(
            entity = AlumnoEntity::class,
            parentColumns = ["boleta"],
            childColumns = ["boletaTutor"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["boletaTutor"])]
)
data class DisponibilidadTutorEntity(
    @PrimaryKey(autoGenerate = true) val idHorario: Int = 0,
    val boletaTutor: String,
    val diaSemana: String,
    val horaInicio: String,
    val horaFin: String
)

@Entity(
    tableName = "asesorias",
    indices = [
        Index(value = ["boletaTutor"]),
        Index(value = ["boletaTutorado"]),
        Index(value = ["idMateria"])
    ]
)
data class AsesoriaEntity(
    @PrimaryKey val idAsesoria: String,
    val boletaTutor: String,
    val boletaTutorado: String,
    val idMateria: Int,
    val fechaTimestamp: Long,
    val hora: String,
    val puntoReunion: String,
    val estado: String // PENDIENTE, CONFIRMADA, COMPLETADA, CANCELADA
)

@Entity(
    tableName = "resenas",
    indices = [
        Index(value = ["idAsesoria"]),
        Index(value = ["boletaEvaluador"]),
        Index(value = ["boletaEvaluado"])
    ]
)
data class ResenaEntity(
    @PrimaryKey val idResena: String,
    val idAsesoria: String,
    val boletaEvaluador: String,
    val boletaEvaluado: String,
    val puntuacion: Int,
    val comentario: String,
    val fechaCreacion: Long
)