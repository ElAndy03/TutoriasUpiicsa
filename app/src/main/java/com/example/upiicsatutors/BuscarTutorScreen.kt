package com.example.upiicsatutors

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BuscarTutorScreen(
    listaTutores: List<TutorInfo>,
    onSeleccionarTutor: (TutorInfo) -> Unit,
    onIrAMisAsesorias: () -> Unit,
    onIrAMiPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val nuevosTutores by NotificacionHelper.tutoresNuevosFlow.collectAsState()
    var mostrarPanelNotificaciones by remember { mutableStateOf(false) }

    var textoBusqueda by remember { mutableStateOf("") }
    var filtroMateria by remember { mutableStateOf("Todas") }
    var filtroCarrera by remember { mutableStateOf("Todas") }
    var filtroCalificacion by remember { mutableStateOf(0.0f) }

    val opcionesMateria = listOf("Todas", "Cálculo", "Álgebra Lineal", "Física", "Programación", "Bases de Datos", "Redes", "Perfiles")
    val opcionesCarrera = listOf("Todas", "Ing. en Informática", "CPI", "Ing. Industrial", "Administración")
    val opcionesCalif = listOf(0.0f, 4.0f, 4.5f, 5.0f)

    val tutoresFiltrados = listaTutores.filter { tutor ->
        val coincideTexto = textoBusqueda.isBlank() ||
                tutor.nombre.contains(textoBusqueda, ignoreCase = true) ||
                tutor.materias.any { it.contains(textoBusqueda, ignoreCase = true) }

        val coincideMateria = filtroMateria == "Todas" || tutor.materias.contains(filtroMateria)
        val coincideCarrera = filtroCarrera == "Todas" || tutor.carrera == filtroCarrera
        val coincideCalif = tutor.calificacion >= filtroCalificacion

        coincideTexto && coincideMateria && coincideCarrera && coincideCalif
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GuindaIPN)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onCerrarSesion) {
                Text(text = "←", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Buscar Tutor",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clickable { mostrarPanelNotificaciones = true }
                    .padding(4.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Text(
                    text = "🔔",
                    fontSize = 22.sp
                )
                if (nuevosTutores.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = (-2).dp)
                            .size(18.dp)
                            .background(Color(0xFFFFC107), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (nuevosTutores.size > 9) "9+" else nuevosTutores.size.toString(),
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                placeholder = { Text("Buscar en búsqueda...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FiltroDesplegable(
                    titulo = "Materia",
                    valorActual = filtroMateria,
                    opciones = opcionesMateria,
                    modifier = Modifier.weight(1f),
                    onSeleccionar = { filtroMateria = it }
                )
                FiltroDesplegable(
                    titulo = "Carrera",
                    valorActual = filtroCarrera,
                    opciones = opcionesCarrera,
                    modifier = Modifier.weight(1f),
                    onSeleccionar = { filtroCarrera = it }
                )
                FiltroDesplegable(
                    titulo = "Calificación",
                    valorActual = if (filtroCalificacion == 0.0f) "Todas" else "★ $filtroCalificacion+",
                    opciones = listOf("Todas", "★ 4.0+", "★ 4.5+", "★ 5.0"),
                    modifier = Modifier.weight(1f),
                    onSeleccionar = { seleccion ->
                        filtroCalificacion = when (seleccion) {
                            "★ 4.0+" -> 4.0f
                            "★ 4.5+" -> 4.5f
                            "★ 5.0" -> 5.0f
                            else -> 0.0f
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (tutoresFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay mentores disponibles con estos filtros.",
                        color = Color.Gray,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tutoresFiltrados) { tutor ->
                        TarjetaTutorItem(
                            tutor = tutor,
                            onClick = { onSeleccionarTutor(tutor) }
                        )
                    }
                }
            }
        }

        BarraNavegacionInferior(
            pestanaActiva = "inicio",
            onIrInicio = { },
            onIrAsesorias = onIrAMisAsesorias,
            onIrPerfil = onIrAMiPerfil
        )
    }

    if (mostrarPanelNotificaciones) {
        AlertDialog(
            onDismissRequest = { mostrarPanelNotificaciones = false },
            title = {
                Text(
                    text = if (nuevosTutores.isEmpty()) {
                        "Notificaciones"
                    } else {
                        "Nuevos Tutores (${nuevosTutores.size})"
                    },
                    fontWeight = FontWeight.Bold,
                    color = GuindaIPN
                )
            },
            text = {
                if (nuevosTutores.isEmpty()) {
                    Text(
                        text = "No tienes registros nuevos de tutores pendientes por revisar.",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Tutores registrados recientemente:",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        nuevosTutores.forEach { registro ->
                            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🎓 $registro",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (nuevosTutores.isNotEmpty()) {
                    Button(
                        onClick = {
                            NotificacionHelper.limpiarTodo(context)
                            mostrarPanelNotificaciones = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuindaIPN)
                    ) {
                        Text("Marcar como leídas", color = Color.White)
                    }
                } else {
                    Button(
                        onClick = { mostrarPanelNotificaciones = false },
                        colors = ButtonDefaults.buttonColors(containerColor = GuindaIPN)
                    ) {
                        Text("Cerrar", color = Color.White)
                    }
                }
            }
        )
    }
}

@Composable
fun FiltroDesplegable(
    titulo: String,
    valorActual: String,
    opciones: List<String>,
    modifier: Modifier,
    onSeleccionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(text = titulo, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AzulOscuro)
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandido = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = valorActual,
                        fontSize = 12.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "▼", fontSize = 10.sp, color = GuindaIPN)
                }
            }

            DropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                for (opcion in opciones) {
                    DropdownMenuItem(
                        text = { Text(text = opcion, fontSize = 13.sp) },
                        onClick = {
                            onSeleccionar(opcion)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaTutorItem(
    tutor: TutorInfo,
    onClick: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tutor.fotoPerfil != null) {
                Image(
                    bitmap = tutor.fotoPerfil,
                    contentDescription = tutor.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(AzulOscuro, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tutor.nombre.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tutor.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = tutor.materias.joinToString(", "),
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = "★★★★★ ${tutor.calificacion}",
                    fontSize = 13.sp,
                    color = Color(0xFFD4A017),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Disponibilidad: ${tutor.disponibilidad}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(Color(0xFF2E7D32), CircleShape)
            )
        }
    }
}

@Composable
fun BarraNavegacionInferior(
    pestanaActiva: String,
    onIrInicio: () -> Unit,
    onIrAsesorias: () -> Unit,
    onIrPerfil: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onIrInicio) {
                Text(
                    text = "🏠 Inicio",
                    color = if (pestanaActiva == "inicio") GuindaIPN else Color.Gray,
                    fontWeight = if (pestanaActiva == "inicio") FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp
                )
            }
            TextButton(onClick = onIrAsesorias) {
                Text(
                    text = "📅 Asesorías",
                    color = if (pestanaActiva == "asesorias") GuindaIPN else Color.Gray,
                    fontWeight = if (pestanaActiva == "asesorias") FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp
                )
            }
            TextButton(onClick = onIrPerfil) {
                Text(
                    text = "👤 Perfil",
                    color = if (pestanaActiva == "perfil") GuindaIPN else Color.Gray,
                    fontWeight = if (pestanaActiva == "perfil") FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp
                )
            }
        }
    }
}