package com.example.upiicsatutors.ui.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.upiicsatutors.AsesoriaItem
import com.example.upiicsatutors.TutorInfo
import com.example.upiicsatutors.UsuarioPerfil
import com.example.upiicsatutors.data.local.AppDatabase
import com.example.upiicsatutors.data.repository.UpiicsaTutorsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UpiicsaTutorsRepository(
        dao = AppDatabase.getDatabase(application).dao()
    )

    val tutores: StateFlow<List<TutorInfo>> = repository.tutores
    val asesorias: StateFlow<List<AsesoriaItem>> = repository.asesorias

    private val _usuarioActual = MutableStateFlow<UsuarioPerfil?>(null)
    val usuarioActual: StateFlow<UsuarioPerfil?> = _usuarioActual.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _errorAuth = MutableStateFlow("")
    val errorAuth: StateFlow<String> = _errorAuth.asStateFlow()

    init {
        viewModelScope.launch {
            val sesionPrevia = repository.restaurarSesion()
            if (sesionPrevia != null) {
                _usuarioActual.value = sesionPrevia
                repository.iniciarSincronizacion(sesionPrevia.boleta)
            }
        }
    }

    fun limpiarErrorAuth() {
        _errorAuth.value = ""
    }

    fun iniciarSesion(boleta: String, password: String, onExito: (UsuarioPerfil) -> Unit) {
        viewModelScope.launch {
            _cargando.value = true
            _errorAuth.value = ""
            repository.iniciarSesion(boleta, password)
                .onSuccess { perfil ->
                    _usuarioActual.value = perfil
                    repository.iniciarSincronizacion(perfil.boleta)
                    onExito(perfil)
                }
                .onFailure { e ->
                    _errorAuth.value = traducirErrorFirebase(e)
                }
            _cargando.value = false
        }
    }

    fun registrarUsuario(
        perfil: UsuarioPerfil,
        password: String,
        onExito: (UsuarioPerfil) -> Unit
    ) {
        viewModelScope.launch {
            _cargando.value = true
            _errorAuth.value = ""
            repository.registrarUsuario(perfil, password)
                .onSuccess { creado ->
                    _usuarioActual.value = creado
                    repository.iniciarSincronizacion(creado.boleta)
                    onExito(creado)
                }
                .onFailure { e ->
                    _errorAuth.value = traducirErrorFirebase(e)
                }
            _cargando.value = false
        }
    }

    fun guardarPerfilTutor(
        materias: List<String>,
        horarios: String,
        onExito: () -> Unit
    ) {
        val user = _usuarioActual.value ?: return
        viewModelScope.launch {
            _cargando.value = true
            repository.guardarPerfilTutor(user, materias, horarios)
                .onSuccess { actualizado ->
                    _usuarioActual.value = actualizado.copy(fotoPerfil = user.fotoPerfil)
                    onExito()
                }
            _cargando.value = false
        }
    }

    fun agendarAsesoria(tutor: TutorInfo, item: AsesoriaItem, onExito: () -> Unit) {
        val tutorado = _usuarioActual.value ?: return
        viewModelScope.launch {
            repository.agendarAsesoria(tutor, tutorado, item)
                .onSuccess { onExito() }
        }
    }

    fun actualizarEstadoAsesoria(idAsesoria: String, nuevoEstado: String) {
        viewModelScope.launch {
            repository.actualizarEstadoAsesoria(idAsesoria, nuevoEstado)
        }
    }

    fun enviarCalificacion(nombreTutor: String, estrellas: Int, comentario: String) {
        val evaluador = _usuarioActual.value?.boleta ?: return
        viewModelScope.launch {
            repository.enviarCalificacion(nombreTutor, evaluador, estrellas, comentario)
        }
    }

    fun actualizarFotoLocal(foto: ImageBitmap?) {
        val actual = _usuarioActual.value ?: return
        _usuarioActual.value = actual.copy(fotoPerfil = foto)
    }

    fun cerrarSesion() {
        repository.cerrarSesion()
        _usuarioActual.value = null
        _errorAuth.value = ""
    }

    private fun traducirErrorFirebase(e: Throwable): String {
        val msg = e.message.orEmpty()
        return when {
            msg.contains("password is invalid", true) ||
                    msg.contains("INVALID_LOGIN_CREDENTIALS", true) ||
                    msg.contains("no user record", true) ->
                "Boleta o contraseña incorrectos"
            msg.contains("already in use", true) ->
                "Esta boleta ya está registrada"
            msg.contains("at least 6 characters", true) ->
                "La contraseña debe tener al menos 6 caracteres"
            msg.contains("network error", true) ->
                "Sin conexión a internet"
            else -> "Error de autenticación: ${e.localizedMessage ?: "intenta de nuevo"}"
        }
    }
}