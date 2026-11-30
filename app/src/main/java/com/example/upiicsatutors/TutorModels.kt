package com.example.upiicsatutors

import androidx.compose.ui.graphics.ImageBitmap

data class UsuarioPerfil(
    val boleta: String,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val carrera: String,
    val semestre: String,
    val promedio: String,
    val esTutor: Boolean,
    val materias: List<String> = emptyList(),
    val horarios: String = "",
    val fotoPerfil: ImageBitmap? = null
)

data class TutorInfo(
    val boleta: String,
    val nombre: String,
    val carrera: String,
    val materias: List<String>,
    val calificacion: Float,
    val disponibilidad: String,
    val horarios: String,
    val resenas: List<String>,
    val fotoPerfil: ImageBitmap? = null
)

data class AsesoriaItem(
    val id: String,
    val nombreCompanero: String,
    val materia: String,
    val fecha: String,
    val hora: String,
    val puntoReunion: String,
    val estado: String,
    val esSoyTutor: Boolean = false
)