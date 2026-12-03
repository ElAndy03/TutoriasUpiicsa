package com.example.upiicsatutors.data.repository

import com.example.upiicsatutors.AsesoriaItem
import com.example.upiicsatutors.NotificacionHelper
import com.example.upiicsatutors.TutorInfo
import com.example.upiicsatutors.UsuarioPerfil
import com.example.upiicsatutors.data.local.AlumnoEntity
import com.example.upiicsatutors.data.local.AppDatabase
import com.example.upiicsatutors.data.local.AsesoriaEntity
import com.example.upiicsatutors.data.local.DisponibilidadTutorEntity
import com.example.upiicsatutors.data.local.ResenaEntity
import com.example.upiicsatutors.data.local.TutorMateriaCrossRef
import com.example.upiicsatutors.data.local.UpiicsaTutorsDao
import com.example.upiicsatutors.data.remote.FirebaseDataSource
import com.example.upiicsatutors.data.remote.FirestoreDoc
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class UpiicsaTutorsRepository(
    private val dao: UpiicsaTutorsDao,
    private val remote: FirebaseDataSource = FirebaseDataSource()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _tutores = MutableStateFlow<List<TutorInfo>>(emptyList())
    val tutores: StateFlow<List<TutorInfo>> = _tutores.asStateFlow()

    private val _asesorias = MutableStateFlow<List<AsesoriaItem>>(emptyList())
    val asesorias: StateFlow<List<AsesoriaItem>> = _asesorias.asStateFlow()

    private var regTutores: ListenerRegistration? = null
    private var regAsesorias: ListenerRegistration? = null
    private var regResenas: ListenerRegistration? = null

    private var cacheResenasPorTutor: Map<String, List<String>> = emptyMap()
    private var cacheDocsTutores: List<FirestoreDoc> = emptyList()

    private var boletaSesionActual: String = ""

    private var cacheDocsAsesorias: List<FirestoreDoc> = emptyList()

    private var cargaInicialTutoresLista = false
    private val boletasTutoresConocidos = mutableSetOf<String>()

    // --- AUTENTICACIÓN Y PERFIL ---

    suspend fun registrarUsuario(perfil: UsuarioPerfil, password: String): Result<UsuarioPerfil> = runCatching {
        val boletaLimpia = perfil.boleta.trim()
        val uid = remote.registrarAuthPorBoleta(boletaLimpia, password)
        val semestreInt = perfil.semestre.toIntOrNull() ?: 1
        val promedioDouble = perfil.promedio.toDoubleOrNull() ?: 8.0

        val doc = mapOf(
            "boleta" to boletaLimpia,
            "firebaseUid" to uid,
            "nombre" to perfil.nombre.trim(),
            "apellidos" to "",
            "correoInstitucional" to perfil.correo.trim(),
            "telefono" to perfil.telefono.trim(),
            "carrera" to perfil.carrera.trim(),
            "semestre" to semestreInt,
            "promedio" to promedioDouble,
            "esTutor" to perfil.esTutor,
            "disponible" to true,
            "calificacionPromedio" to 5.0,
            "totalResenas" to 0,
            "materias" to perfil.materias,
            "horarios" to perfil.horarios
        )
        remote.guardarUsuarioFirestore(boletaLimpia, doc)

        val entity = AlumnoEntity(
            boleta = boletaLimpia,
            firebaseUid = uid,
            nombre = perfil.nombre.trim(),
            apellidos = "",
            correoInstitucional = perfil.correo.trim(),
            telefono = perfil.telefono.trim(),
            carrera = perfil.carrera.trim(),
            semestre = semestreInt,
            promedio = promedioDouble,
            esTutor = perfil.esTutor
        )
        dao.upsertAlumno(entity)
        perfil.copy(boleta = boletaLimpia)
    }

    suspend fun iniciarSesion(boleta: String, password: String): Result<UsuarioPerfil> = runCatching {
        val boletaLimpia = boleta.trim()
        val uid = remote.iniciarSesionAuthPorBoleta(boletaLimpia, password)
        val doc = remote.obtenerUsuarioPorBoleta(boletaLimpia)
            ?: remote.obtenerUsuarioPorUid(uid)
            ?: throw IllegalStateException("Perfil no encontrado en la nube")

        val perfil = mapDocToUsuarioPerfil(doc)
        dao.upsertAlumno(mapDocToAlumnoEntity(doc))
        perfil
    }

    suspend fun restaurarSesion(): UsuarioPerfil? {
        val uid = remote.currentUserUid ?: return null
        val local = dao.obtenerAlumnoPorUid(uid)
        val docRemoto = runCatching { remote.obtenerUsuarioPorUid(uid) }.getOrNull()
        return when {
            docRemoto != null -> {
                dao.upsertAlumno(mapDocToAlumnoEntity(docRemoto))
                mapDocToUsuarioPerfil(docRemoto)
            }
            local != null -> UsuarioPerfil(
                boleta = local.boleta,
                nombre = local.nombre,
                correo = local.correoInstitucional,
                telefono = local.telefono,
                carrera = local.carrera,
                semestre = local.semestre.toString(),
                promedio = local.promedio.toString(),
                esTutor = local.esTutor
            )
            else -> null
        }
    }

    fun cerrarSesion() {
        regTutores?.remove()
        regAsesorias?.remove()
        regResenas?.remove()
        boletaSesionActual = ""
        cargaInicialTutoresLista = false
        boletasTutoresConocidos.clear()
        remote.cerrarSesion()
    }

    // --- SINCRONIZACIÓN EN TIEMPO REAL ---

    fun iniciarSincronizacion(boletaActual: String) {
        boletaSesionActual = boletaActual.trim()
        cargaInicialTutoresLista = false
        boletasTutoresConocidos.clear()

        regTutores?.remove()
        regAsesorias?.remove()
        regResenas?.remove()

        regResenas = remote.escucharResenas { docs ->
            scope.launch {
                val entities = docs.mapNotNull { d ->
                    val id = d["idResena"] as? String ?: return@mapNotNull null
                    ResenaEntity(
                        idResena = id,
                        idAsesoria = d["idAsesoria"] as? String ?: "",
                        boletaEvaluador = d["boletaEvaluador"] as? String ?: "",
                        boletaEvaluado = d["boletaEvaluado"] as? String ?: "",
                        puntuacion = (d["puntuacion"] as? Number)?.toInt() ?: 5,
                        comentario = d["comentario"] as? String ?: "",
                        fechaCreacion = (d["fechaCreacion"] as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                }
                if (entities.isNotEmpty()) dao.upsertResenas(entities)

                cacheResenasPorTutor = docs
                    .filter { (it["boletaEvaluado"] as? String)?.isNotBlank() == true }
                    .groupBy { it["boletaEvaluado"] as String }
                    .mapValues { entry ->
                        entry.value.mapNotNull { it["comentario"] as? String }
                    }
                reconstruirListaTutores()
            }
        }

        regTutores = remote.escucharTutores { docs ->
            scope.launch {
                val boletasActuales = docs.mapNotNull { it["boleta"] as? String }
                if (!cargaInicialTutoresLista) {
                    boletasTutoresConocidos.addAll(boletasActuales)
                    cargaInicialTutoresLista = true
                } else {
                    for (doc in docs) {
                        val boletaTutor = doc["boleta"] as? String ?: continue
                        if (!boletasTutoresConocidos.contains(boletaTutor)) {
                            boletasTutoresConocidos.add(boletaTutor)
                            if (boletaTutor != boletaSesionActual) {
                                val nombre = doc["nombre"] as? String ?: "Nuevo Tutor"
                                val carrera = doc["carrera"] as? String ?: "UPIICSA"
                                NotificacionHelper.notificarNuevoTutor(nombre, carrera)
                            }
                        }
                    }
                }

                cacheDocsTutores = docs
                val alumnos = docs.mapNotNull { runCatching { mapDocToAlumnoEntity(it) }.getOrNull() }
                if (alumnos.isNotEmpty()) dao.upsertAlumnos(alumnos)
                reconstruirListaTutores()
            }
        }

        regAsesorias = remote.escucharAsesorias { docs ->
            scope.launch {
                val propias = docs.filter { d ->
                    d["boletaTutor"] == boletaActual || d["boletaTutorado"] == boletaActual
                }
                cacheDocsAsesorias = propias

                val entities = propias.mapNotNull { d ->
                    val id = d["idAsesoria"] as? String ?: return@mapNotNull null
                    AsesoriaEntity(
                        idAsesoria = id,
                        boletaTutor = d["boletaTutor"] as? String ?: "",
                        boletaTutorado = d["boletaTutorado"] as? String ?: "",
                        idMateria = (d["idMateria"] as? Number)?.toInt() ?: 1,
                        fechaTimestamp = (d["fechaTimestamp"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                        hora = d["hora"] as? String ?: "",
                        puntoReunion = d["puntoReunion"] as? String ?: "",
                        estado = d["estado"] as? String ?: "PENDIENTE"
                    )
                }
                if (entities.isNotEmpty()) dao.upsertAsesorias(entities)

                _asesorias.value = propias.mapNotNull { d ->
                    val id = d["idAsesoria"] as? String ?: return@mapNotNull null
                    val esTutorEnEstaCita = d["boletaTutor"] == boletaActual
                    val nombreMostrar = if (esTutorEnEstaCita) {
                        d["nombreTutorado"] as? String ?: "Alumno (${d["boletaTutorado"]})"
                    } else {
                        d["nombreTutor"] as? String ?: "Tutor (${d["boletaTutor"]})"
                    }
                    AsesoriaItem(
                        id = id,
                        nombreCompanero = nombreMostrar,
                        materia = d["materiaNombre"] as? String ?: "Asesoría",
                        fecha = d["fechaTexto"] as? String ?: "",
                        hora = d["hora"] as? String ?: "",
                        puntoReunion = d["puntoReunion"] as? String ?: "",
                        estado = d["estado"] as? String ?: "PENDIENTE",
                        esSoyTutor = esTutorEnEstaCita,
                        calificada = d["calificada"] as? Boolean ?: false
                    )
                }
            }
        }
    }

    private fun reconstruirListaTutores() {
        _tutores.value = cacheDocsTutores
            .filter { d ->
                val boleta = d["boleta"] as? String ?: ""
                boleta.isNotBlank() && boleta != boletaSesionActual
            }
            .mapNotNull { d ->
                val boleta = d["boleta"] as? String ?: return@mapNotNull null
                @Suppress("UNCHECKED_CAST")
                val materias = (d["materias"] as? List<String>) ?: emptyList()
                val disponible = d["disponible"] as? Boolean ?: true
                TutorInfo(
                    boleta = boleta,
                    nombre = d["nombre"] as? String ?: "",
                    carrera = d["carrera"] as? String ?: "",
                    materias = materias,
                    calificacion = (d["calificacionPromedio"] as? Number)?.toFloat() ?: 5.0f,
                    disponibilidad = if (disponible) "Alta" else "No disponible",
                    horarios = d["horarios"] as? String ?: "",
                    resenas = cacheResenasPorTutor[boleta] ?: emptyList()
                )
            }
    }

    // --- ACCIONES DE TUTOR, ASESORÍAS Y RESEÑAS ---

    suspend fun guardarPerfilTutor(
        usuario: UsuarioPerfil,
        materias: List<String>,
        horarios: String
    ): Result<UsuarioPerfil> = runCatching {
        remote.actualizarCamposUsuario(
            usuario.boleta,
            mapOf(
                "esTutor" to true,
                "disponible" to true,
                "materias" to materias,
                "horarios" to horarios
            )
        )

        val catalogo = AppDatabase.catalogoInicialUpiicsa()
        dao.upsertMaterias(catalogo)

        dao.limpiarMateriasDeTutor(usuario.boleta)
        val refs = materias.mapNotNull { nombreMat ->
            val mat = catalogo.find { it.nombre.equals(nombreMat, ignoreCase = true) }
            mat?.let { TutorMateriaCrossRef(usuario.boleta, it.idMateria) }
        }
        if (refs.isNotEmpty()) dao.upsertTutorMaterias(refs)

        dao.limpiarDisponibilidadDeTutor(usuario.boleta)
        val bloques = horarios.split(",").mapNotNull { bloque ->
            val partes = bloque.trim().split(" ")
            if (partes.size >= 4) {
                DisponibilidadTutorEntity(
                    boletaTutor = usuario.boleta,
                    diaSemana = partes[0],
                    horaInicio = partes[1],
                    horaFin = partes[3]
                )
            } else null
        }
        if (bloques.isNotEmpty()) dao.upsertDisponibilidades(bloques)

        usuario.copy(esTutor = true, materias = materias, horarios = horarios)
    }

    suspend fun agendarAsesoria(
        tutor: TutorInfo,
        tutorado: UsuarioPerfil,
        item: AsesoriaItem
    ): Result<Unit> = runCatching {
        require(tutor.boleta != tutorado.boleta) { "No puedes agendar una asesoría contigo mismo" }
        val id = item.id.ifBlank { UUID.randomUUID().toString() }
        val catalogo = AppDatabase.catalogoInicialUpiicsa()
        val idMat = catalogo.find { it.nombre.equals(item.materia, ignoreCase = true) }?.idMateria ?: 1
        val ahora = System.currentTimeMillis()

        val doc = mapOf(
            "idAsesoria" to id,
            "boletaTutor" to tutor.boleta,
            "nombreTutor" to tutor.nombre,
            "boletaTutorado" to tutorado.boleta,
            "nombreTutorado" to tutorado.nombre,
            "idMateria" to idMat,
            "materiaNombre" to item.materia,
            "fechaTexto" to item.fecha,
            "fechaTimestamp" to ahora,
            "hora" to item.hora,
            "puntoReunion" to item.puntoReunion,
            "estado" to item.estado.ifBlank { "PENDIENTE" },
            "calificada" to false
        )
        remote.guardarAsesoriaFirestore(id, doc)

        dao.upsertAsesoria(
            AsesoriaEntity(
                idAsesoria = id,
                boletaTutor = tutor.boleta,
                boletaTutorado = tutorado.boleta,
                idMateria = idMat,
                fechaTimestamp = ahora,
                hora = item.hora,
                puntoReunion = item.puntoReunion,
                estado = item.estado.ifBlank { "PENDIENTE" }
            )
        )
    }

    suspend fun actualizarEstadoAsesoria(idAsesoria: String, nuevoEstado: String): Result<Unit> = runCatching {
        val doc = cacheDocsAsesorias.find { it["idAsesoria"] == idAsesoria }
        val esTutor = doc?.get("boletaTutor") == boletaSesionActual

        if ((nuevoEstado == "CONFIRMADA" || nuevoEstado == "COMPLETADA") && !esTutor) {
            throw IllegalStateException("Solo el tutor asignado puede confirmar o completar la asesoría")
        }
        remote.actualizarEstadoAsesoria(idAsesoria, nuevoEstado)
    }

    suspend fun enviarCalificacion(
        idAsesoria: String,
        nombreTutor: String,
        boletaEvaluador: String,
        estrellas: Int,
        comentario: String
    ): Result<Unit> = runCatching {
        val asesoriaDoc = cacheDocsAsesorias.find { it["idAsesoria"] == idAsesoria }
        if (asesoriaDoc?.get("calificada") as? Boolean == true) {
            throw IllegalStateException("Esta asesoría ya fue calificada anteriormente")
        }

        val tutorDoc = cacheDocsTutores.find {
            (it["nombre"] as? String).equals(nombreTutor, ignoreCase = true)
        }
        val boletaTutor = tutorDoc?.get("boleta") as? String ?: return@runCatching
        val idResena = UUID.randomUUID().toString()
        val ahora = System.currentTimeMillis()

        remote.guardarResenaFirestore(
            idResena,
            mapOf(
                "idResena" to idResena,
                "idAsesoria" to idAsesoria,
                "boletaEvaluador" to boletaEvaluador,
                "boletaEvaluado" to boletaTutor,
                "puntuacion" to estrellas,
                "comentario" to comentario,
                "fechaCreacion" to ahora
            )
        )

        val promActual = (tutorDoc["calificacionPromedio"] as? Number)?.toDouble() ?: 5.0
        val totalActual = (tutorDoc["totalResenas"] as? Number)?.toInt() ?: 0
        val nuevoTotal = totalActual + 1
        val nuevoPromedio = ((promActual * totalActual) + estrellas) / nuevoTotal

        remote.actualizarCamposUsuario(
            boletaTutor,
            mapOf(
                "calificacionPromedio" to (Math.round(nuevoPromedio * 10.0) / 10.0),
                "totalResenas" to nuevoTotal
            )
        )

        // Marca la asesoría como calificada para impedir múltiples reseñas en la misma sesión
        val docActualizado = (asesoriaDoc ?: emptyMap()).toMutableMap().apply {
            put("calificada", true)
        }
        remote.guardarAsesoriaFirestore(idAsesoria, docActualizado)
    }

    // --- MAPPERS ---

    private fun mapDocToAlumnoEntity(d: FirestoreDoc): AlumnoEntity = AlumnoEntity(
        boleta = d["boleta"] as? String ?: "",
        firebaseUid = d["firebaseUid"] as? String ?: "",
        nombre = d["nombre"] as? String ?: "",
        apellidos = d["apellidos"] as? String ?: "",
        correoInstitucional = d["correoInstitucional"] as? String ?: "",
        telefono = d["telefono"] as? String ?: "",
        carrera = d["carrera"] as? String ?: "",
        semestre = (d["semestre"] as? Number)?.toInt() ?: 1,
        promedio = (d["promedio"] as? Number)?.toDouble() ?: 0.0,
        fotoUrl = d["fotoUrl"] as? String,
        esTutor = d["esTutor"] as? Boolean ?: false,
        disponible = d["disponible"] as? Boolean ?: true,
        calificacionPromedio = (d["calificacionPromedio"] as? Number)?.toDouble() ?: 0.0,
        totalResenas = (d["totalResenas"] as? Number)?.toInt() ?: 0
    )

    @Suppress("UNCHECKED_CAST")
    private fun mapDocToUsuarioPerfil(d: FirestoreDoc): UsuarioPerfil = UsuarioPerfil(
        boleta = d["boleta"] as? String ?: "",
        nombre = d["nombre"] as? String ?: "",
        correo = d["correoInstitucional"] as? String ?: "",
        telefono = d["telefono"] as? String ?: "",
        carrera = d["carrera"] as? String ?: "",
        semestre = ((d["semestre"] as? Number)?.toInt() ?: 1).toString(),
        promedio = ((d["promedio"] as? Number)?.toDouble() ?: 8.0).toString(),
        esTutor = d["esTutor"] as? Boolean ?: false,
        materias = (d["materias"] as? List<String>) ?: emptyList(),
        horarios = d["horarios"] as? String ?: ""
    )
}