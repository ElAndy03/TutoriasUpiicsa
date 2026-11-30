package com.example.upiicsatutors

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White,
                    contentColor = Color.Black
                ) {
                    AppNavegacion()
                }
            }
        }
    }
}

@Composable
fun AppNavegacion() {
    var pantallaActual by remember { mutableStateOf("login") }
    var usuarioActual by remember { mutableStateOf<UsuarioPerfil?>(null) }
    var tutorSeleccionado by remember { mutableStateOf<TutorInfo?>(null) }

    var listaTutores by remember {
        mutableStateOf(
            listOf(
                TutorInfo(
                    boleta = "2024601713",
                    nombre = "Andres Dominguez Morales",
                    carrera = "Ing. en Informática",
                    materias = listOf("Cálculo", "Álgebra Lineal"),
                    calificacion = 5.0f,
                    disponibilidad = "Alta",
                    horarios = "Lunes 14:00 - 16:00, Miércoles 14:00 - 16:00",
                    resenas = emptyList()
                ),
                TutorInfo(
                    boleta = "2024600245",
                    nombre = "Victor Muñoz Jimenez",
                    carrera = "Ing. en Informática",
                    materias = listOf("Cálculo", "Programación"),
                    calificacion = 5.0f,
                    disponibilidad = "Alta",
                    horarios = "Martes 11:00 - 13:00, Jueves 11:00 - 13:00",
                    resenas = emptyList()
                ),
                TutorInfo(
                    boleta = "2024602020",
                    nombre = "Eliel Bello Cortes",
                    carrera = "Ing. en Informática",
                    materias = listOf("Física", "Bases de Datos"),
                    calificacion = 5.0f,
                    disponibilidad = "Media",
                    horarios = "Viernes 10:00 - 12:00, Viernes 12:00 - 14:00",
                    resenas = emptyList()
                )
            )
        )
    }

    var listaAsesorias by remember {
        mutableStateOf(listOf<AsesoriaItem>())
    }

    when (pantallaActual) {
        "login" -> LoginRegistroScreen(
            onAccesoExitoso = { usuario ->
                usuarioActual = usuario
                pantallaActual = if (usuario.esTutor) "registro_tutor" else "buscar_tutor"
            }
        )
        "registro_tutor" -> {
            val user = usuarioActual
            if (user != null) {
                RegistroTutorScreen(
                    boleta = user.boleta,
                    onGuardarTutor = { materias, horarios ->
                        val usuarioActualizado = user.copy(
                            esTutor = true,
                            materias = materias,
                            horarios = horarios
                        )
                        usuarioActual = usuarioActualizado

                        val nuevoTutor = TutorInfo(
                            boleta = user.boleta,
                            nombre = user.nombre,
                            carrera = user.carrera,
                            materias = materias,
                            calificacion = 5.0f,
                            disponibilidad = "Alta",
                            horarios = horarios,
                            resenas = emptyList(),
                            fotoPerfil = user.fotoPerfil
                        )

                        val yaExistia = listaTutores.any { it.boleta == user.boleta }
                        listaTutores = if (yaExistia) {
                            listaTutores.map { if (it.boleta == user.boleta) nuevoTutor else it }
                        } else {
                            listOf(nuevoTutor) + listaTutores
                        }

                        pantallaActual = "buscar_tutor"
                    },
                    onVolver = {
                        pantallaActual = if (user.materias.isNotEmpty()) "mi_perfil" else "login"
                    }
                )
            }
        }
        "buscar_tutor" -> BuscarTutorScreen(
            listaTutores = listaTutores,
            onSeleccionarTutor = { tutor ->
                tutorSeleccionado = tutor
                pantallaActual = "perfil_tutor"
            },
            onIrAMisAsesorias = { pantallaActual = "mis_asesorias" },
            onIrAMiPerfil = { pantallaActual = "mi_perfil" },
            onCerrarSesion = { pantallaActual = "login" }
        )
        "perfil_tutor" -> {
            val tutorActual = tutorSeleccionado
            if (tutorActual != null) {
                PerfilTutorScreen(
                    tutor = tutorActual,
                    onAgendarAsesoria = { pantallaActual = "agendar_asesoria" },
                    onVolver = { pantallaActual = "buscar_tutor" }
                )
            }
        }
        "agendar_asesoria" -> {
            val tutorActual = tutorSeleccionado
            if (tutorActual != null) {
                AgendarAsesoriaScreen(
                    tutor = tutorActual,
                    onConfirmarSolicitud = { nuevaAsesoria ->
                        listaAsesorias = listOf(nuevaAsesoria) + listaAsesorias
                        pantallaActual = "mis_asesorias"
                    },
                    onVolver = { pantallaActual = "perfil_tutor" }
                )
            }
        }
        "mis_asesorias" -> MisAsesoriasScreen(
            listaAsesorias = listaAsesorias,
            onActualizarEstado = { idAsesoria, nuevoEstado ->
                listaAsesorias = listaAsesorias.map { item ->
                    if (item.id == idAsesoria) item.copy(estado = nuevoEstado) else item
                }
            },
            onEnviarCalificacion = { nombreTutor, estrellas, comentario ->
                listaTutores = listaTutores.map { tutor ->
                    if (tutor.nombre == nombreTutor) {
                        val nuevoPromedio = if (tutor.resenas.isEmpty()) {
                            estrellas.toFloat()
                        } else {
                            (tutor.calificacion + estrellas.toFloat()) / 2f
                        }
                        val promedioRedondeado = (nuevoPromedio * 10).toInt() / 10f
                        tutor.copy(
                            calificacion = promedioRedondeado,
                            resenas = listOf(comentario) + tutor.resenas
                        )
                    } else {
                        tutor
                    }
                }
            },
            onIrInicio = { pantallaActual = "buscar_tutor" },
            onIrPerfil = { pantallaActual = "mi_perfil" }
        )
        "mi_perfil" -> {
            val user = usuarioActual
            if (user != null) {
                MiPerfilScreen(
                    usuario = user,
                    onActualizarFoto = { nuevaFoto ->
                        usuarioActual = user.copy(fotoPerfil = nuevaFoto)
                        listaTutores = listaTutores.map { tutor ->
                            if (tutor.boleta == user.boleta) {
                                tutor.copy(fotoPerfil = nuevaFoto)
                            } else {
                                tutor
                            }
                        }
                    },
                    onConfigurarTutor = { pantallaActual = "registro_tutor" },
                    onCerrarSesion = {
                        usuarioActual = null
                        pantallaActual = "login"
                    },
                    onIrInicio = { pantallaActual = "buscar_tutor" },
                    onIrAsesorias = { pantallaActual = "mis_asesorias" }
                )
            }
        }
    }
}