package com.example.upiicsatutors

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MisAsesoriasScreen(
    listaAsesorias: List<AsesoriaItem>,
    onActualizarEstado: (idAsesoria: String, nuevoEstado: String) -> Unit,
    onEnviarCalificacion: (idAsesoria: String, nombreTutor: String, estrellas: Int, comentario: String) -> Unit,
    onIrInicio: () -> Unit,
    onIrPerfil: () -> Unit
) {
    val context = LocalContext.current
    val nuevosTutores by NotificacionHelper.tutoresNuevosFlow.collectAsState()
    var mostrarPanelNotificaciones by remember { mutableStateOf(false) }

    var pestanaSeleccionada by remember { mutableStateOf("Pendientes") }
    var asesoriaACalificar by remember { mutableStateOf<AsesoriaItem?>(null) }
    var estrellasSeleccionadas by remember { mutableStateOf(5) }
    var comentarioResena by remember { mutableStateOf("") }

    val asesoriasFiltradas = listaAsesorias.filter { item ->
        when (pestanaSeleccionada) {
            "Pendientes" -> item.estado == "PENDIENTE"
            "Confirmadas" -> item.estado == "CONFIRMADA"
            else -> item.estado == "COMPLETADA" || item.estado == "CANCELADA"
        }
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
            TextButton(onClick = onIrInicio) {
                Text(text = "←", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Mis Asesorías",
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val pestanas = listOf("Pendientes", "Confirmadas", "Historial")
            for (titulo in pestanas) {
                val activa = pestanaSeleccionada == titulo
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { pestanaSeleccionada = titulo }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = titulo,
                        fontSize = 14.sp,
                        fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal,
                        color = if (activa) GuindaIPN else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(3.dp)
                            .background(if (activa) GuindaIPN else Color.Transparent)
                    )
                }
            }
        }

        HorizontalDivider()

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (asesoriasFiltradas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay asesorías en $pestanaSeleccionada.",
                        color = Color.Gray,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(asesoriasFiltradas, key = { it.id }) { asesoria ->
                        TarjetaAsesoriaItem(
                            asesoria = asesoria,
                            onCancelar = {
                                onActualizarEstado(asesoria.id, "CANCELADA")
                            },
                            onConfirmar = {
                                onActualizarEstado(asesoria.id, "CONFIRMADA")
                            },
                            onCompletar = {
                                onActualizarEstado(asesoria.id, "COMPLETADA")
                            },
                            onCalificar = {
                                if (!asesoria.calificada) {
                                    asesoriaACalificar = asesoria
                                    estrellasSeleccionadas = 5
                                    comentarioResena = ""
                                }
                            }
                        )
                    }
                }
            }
        }

        BarraNavegacionInferior(
            pestanaActiva = "asesorias",
            onIrInicio = onIrInicio,
            onIrAsesorias = { },
            onIrPerfil = onIrPerfil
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
                            onIrInicio()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuindaIPN)
                    ) {
                        Text("Ver tutores y limpiar", color = Color.White)
                    }
                } else {
                    Button(
                        onClick = { mostrarPanelNotificaciones = false },
                        colors = ButtonDefaults.buttonColors(containerColor = GuindaIPN)
                    ) {
                        Text("Cerrar", color = Color.White)
                    }
                }
            },
            dismissButton = {
                if (nuevosTutores.isNotEmpty()) {
                    TextButton(onClick = {
                        NotificacionHelper.limpiarTodo(context)
                        mostrarPanelNotificaciones = false
                    }) {
                        Text("Marcar leídas", color = Color.Gray)
                    }
                }
            }
        )
    }

    val itemCalificar = asesoriaACalificar
    if (itemCalificar != null) {
        AlertDialog(
            onDismissRequest = { asesoriaACalificar = null },
            title = {
                Text(
                    text = "Califica a tu Tutor",
                    fontWeight = FontWeight.Bold,
                    color = AzulOscuro
                )
            },
            text = {
                Column {
                    Text(text = "Tutor: ${itemCalificar.nombreCompanero}", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Calificación (1 al 5):", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (nota in 1..5) {
                            TextButton(onClick = { estrellasSeleccionadas = nota }) {
                                Text(
                                    text = if (nota <= estrellasSeleccionadas) "★" else "☆",
                                    fontSize = 24.sp,
                                    color = Color(0xFFD4A017)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = comentarioResena,
                        onValueChange = { comentarioResena = it },
                        label = { Text("Comentario") },
                        placeholder = { Text("Excelente explicando...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val textoFinal = if (comentarioResena.isBlank()) "Excelente tutor" else comentarioResena
                        onEnviarCalificacion(
                            itemCalificar.id,
                            itemCalificar.nombreCompanero,
                            estrellasSeleccionadas,
                            textoFinal
                        )
                        asesoriaACalificar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
                ) {
                    Text("Enviar Calificación", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { asesoriaACalificar = null }) {
                    Text("Omitir", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun TarjetaAsesoriaItem(
    asesoria: AsesoriaItem,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
    onCompletar: () -> Unit,
    onCalificar: () -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = asesoria.nombreCompanero,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (asesoria.esSoyTutor) "Impartes" else "Solicitaste",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (asesoria.esSoyTutor) GuindaIPN else AzulOscuro
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Materia: ${asesoria.materia}", fontSize = 13.sp, color = Color.DarkGray)
            Text(text = "Fecha: ${asesoria.fecha}", fontSize = 13.sp, color = Color.DarkGray)
            Text(text = "Hora: ${asesoria.hora}", fontSize = 13.sp, color = Color.DarkGray)
            Text(text = "Punto de reunión: ${asesoria.puntoReunion}", fontSize = 13.sp, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(12.dp))

            when (asesoria.estado) {
                "PENDIENTE" -> {
                    if (asesoria.esSoyTutor) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCancelar,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "Rechazar", fontSize = 12.sp, color = Color.DarkGray)
                            }
                            Button(
                                onClick = onConfirmar,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GuindaIPN)
                            ) {
                                Text(text = "Confirmar", fontSize = 12.sp, color = Color.White)
                            }
                        }
                    } else {
                        Text(
                            text = "⏳ Esperando confirmación del tutor",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFB26A00)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onCancelar,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "Cancelar solicitud", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }

                "CONFIRMADA" -> {
                    if (asesoria.esSoyTutor) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCancelar,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "Cancelar", fontSize = 12.sp, color = Color.DarkGray)
                            }
                            Button(
                                onClick = onCompletar,
                                modifier = Modifier.weight(1.3f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
                            ) {
                                Text(text = "Marcar como Completada", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    } else {
                        Text(
                            text = "✅ Sesión confirmada por el tutor",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onCancelar,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "Cancelar cita", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }

                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estado: ${asesoria.estado}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (asesoria.estado == "COMPLETADA") Color(0xFF2E7D32) else Color.Red
                        )
                        if (asesoria.estado == "COMPLETADA" && !asesoria.esSoyTutor) {
                            if (asesoria.calificada) {
                                Text(
                                    text = "✓ Reseña enviada",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF2E7D32)
                                )
                            } else {
                                Button(
                                    onClick = onCalificar,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
                                ) {
                                    Text(text = "Calificar Tutor", fontSize = 12.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}