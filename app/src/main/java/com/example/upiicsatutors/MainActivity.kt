package com.example.upiicsatutors

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.upiicsatutors.ui.viewmodel.MainViewModel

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
fun AppNavegacion(
    mainViewModel: MainViewModel = viewModel()
) {
    val usuarioActual by mainViewModel.usuarioActual.collectAsState()
    val listaTutores by mainViewModel.tutores.collectAsState()
    val listaAsesorias by mainViewModel.asesorias.collectAsState()
    val cargando by mainViewModel.cargando.collectAsState()
    val errorAuth by mainViewModel.errorAuth.collectAsState()

    var pantallaActual by remember { mutableStateOf("login") }
    var tutorSeleccionado by remember { mutableStateOf<TutorInfo?>(null) }

    // Si hay sesión activa guardada al abrir la app, entra directo
    LaunchedEffect(usuarioActual) {
        if (usuarioActual != null && pantallaActual == "login") {
            pantallaActual = "buscar_tutor"
        }
    }

    when (pantallaActual) {
        "login" -> LoginRegistroScreen(
            cargando = cargando,
            errorExterno = errorAuth,
            onLimpiarError = { mainViewModel.limpiarErrorAuth() },
            onLogin = { boleta, password ->
                mainViewModel.iniciarSesion(boleta, password) { usuario ->
                    pantallaActual = if (usuario.esTutor && usuario.materias.isEmpty()) {
                        "registro_tutor"
                    } else {
                        "buscar_tutor"
                    }
                }
            },
            onRegistro = { usuario, password ->
                mainViewModel.registrarUsuario(usuario, password) { creado ->
                    pantallaActual = if (creado.esTutor) "registro_tutor" else "buscar_tutor"
                }
            }
        )

        "registro_tutor" -> {
            val user = usuarioActual
            if (user != null) {
                RegistroTutorScreen(
                    boleta = user.boleta,
                    onGuardarTutor = { materias, horarios ->
                        mainViewModel.guardarPerfilTutor(materias, horarios) {
                            pantallaActual = "buscar_tutor"
                        }
                    },
                    onVolver = {
                        pantallaActual = if (user.materias.isNotEmpty()) "mi_perfil" else "buscar_tutor"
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
            onCerrarSesion = {
                mainViewModel.cerrarSesion()
                pantallaActual = "login"
            }
        )

        "perfil_tutor" -> {
            val tutorActual = listaTutores.find { it.boleta == tutorSeleccionado?.boleta } ?: tutorSeleccionado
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
                        mainViewModel.agendarAsesoria(tutorActual, nuevaAsesoria) {
                            pantallaActual = "mis_asesorias"
                        }
                    },
                    onVolver = { pantallaActual = "perfil_tutor" }
                )
            }
        }

        "mis_asesorias" -> MisAsesoriasScreen(
            listaAsesorias = listaAsesorias,
            onActualizarEstado = { idAsesoria, nuevoEstado ->
                mainViewModel.actualizarEstadoAsesoria(idAsesoria, nuevoEstado)
            },
            onEnviarCalificacion = { nombreTutor, estrellas, comentario ->
                mainViewModel.enviarCalificacion(nombreTutor, estrellas, comentario)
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
                        mainViewModel.actualizarFotoLocal(nuevaFoto)
                    },
                    onConfigurarTutor = { pantallaActual = "registro_tutor" },
                    onCerrarSesion = {
                        mainViewModel.cerrarSesion()
                        pantallaActual = "login"
                    },
                    onIrInicio = { pantallaActual = "buscar_tutor" },
                    onIrAsesorias = { pantallaActual = "mis_asesorias" }
                )
            }
        }
    }
}