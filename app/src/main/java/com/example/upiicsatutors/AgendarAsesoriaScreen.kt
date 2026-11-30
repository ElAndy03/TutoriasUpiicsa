package com.example.upiicsatutors

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AgendarAsesoriaScreen(
    tutor: TutorInfo,
    onConfirmarSolicitud: (AsesoriaItem) -> Unit,
    onVolver: () -> Unit
) {
    val materiasDisponibles = if (tutor.materias.isNotEmpty()) tutor.materias else listOf("Cálculo")
    var materiaElegida by remember { mutableStateOf(materiasDisponibles[0]) }
    var expandirMateria by remember { mutableStateOf(false) }

    val horariosTutor = if (tutor.horarios.isNotBlank()) {
        tutor.horarios.split(",").map { it.trim() }
    } else {
        listOf("13:00 - 14:00")
    }
    var horarioElegido by remember { mutableStateOf(horariosTutor[0]) }
    var expandirHorario by remember { mutableStateOf(false) }

    var fecha by remember { mutableStateOf("23 Jun 2026") }

    var pinRelativoX by remember { mutableStateOf(0.76f) }
    var pinRelativoY by remember { mutableStateOf(0.77f) }
    var puntoSeleccionado by remember { mutableStateOf("Edificio 2 - Planta Baja") }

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
            TextButton(onClick = onVolver) {
                Text(text = "←", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Agendar Asesoría",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Elegir Materia",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandirMateria = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = materiaElegida, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(text = "▼", fontSize = 14.sp, color = GuindaIPN)
                    }
                }

                DropdownMenu(
                    expanded = expandirMateria,
                    onDismissRequest = { expandirMateria = false },
                    modifier = Modifier.fillMaxWidth(0.88f)
                ) {
                    for (mat in materiasDisponibles) {
                        DropdownMenuItem(
                            text = { Text(text = mat, fontSize = 15.sp) },
                            onClick = {
                                materiaElegida = mat
                                expandirMateria = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Fecha",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = fecha,
                onValueChange = { fecha = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Horario disponible del tutor",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandirHorario = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = horarioElegido,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(text = "▼", fontSize = 14.sp, color = GuindaIPN)
                    }
                }

                DropdownMenu(
                    expanded = expandirHorario,
                    onDismissRequest = { expandirHorario = false },
                    modifier = Modifier.fillMaxWidth(0.88f)
                ) {
                    for (hor in horariosTutor) {
                        DropdownMenuItem(
                            text = { Text(text = hor, fontSize = 14.sp) },
                            onClick = {
                                horarioElegido = hor
                                expandirHorario = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Punto de reunión (Toca en el mapa donde quieras)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .background(Color(0xFF7CB342))
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val x = (offset.x / size.width).coerceIn(0.08f, 0.92f)
                                    val y = (offset.y / size.height).coerceIn(0.08f, 0.92f)
                                    pinRelativoX = x
                                    pinRelativoY = y
                                    puntoSeleccionado = when {
                                        x < 0.45f && y < 0.45f -> "Edificio de Gobierno"
                                        x >= 0.45f && y < 0.45f -> "Edificio de Pesados"
                                        x < 0.45f && y >= 0.45f -> "Biblioteca UPIICSA"
                                        else -> "Edificio 2 - Planta Baja"
                                    }
                                }
                            }
                    ) {
                        MapaUpiicsaCanvas(
                            pinX = pinRelativoX,
                            pinY = pinRelativoY
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📍 $puntoSeleccionado",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuindaIPN
                        )
                        Text(text = "Ubicación marcada", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val nuevaAsesoria = AsesoriaItem(
                        id = System.currentTimeMillis().toString(),
                        nombreCompanero = tutor.nombre,
                        materia = materiaElegida,
                        fecha = fecha,
                        hora = horarioElegido,
                        puntoReunion = "$puntoSeleccionado - UPIICSA",
                        estado = "PENDIENTE"
                    )
                    onConfirmarSolicitud(nuevaAsesoria)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
            ) {
                Text(
                    text = "Confirmar Solicitud",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MapaUpiicsaCanvas(pinX: Float, pinY: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            color = Color(0xFFBDBDBD),
            topLeft = Offset(w * 0.45f, 0f),
            size = Size(w * 0.1f, h)
        )
        drawRect(
            color = Color(0xFFBDBDBD),
            topLeft = Offset(0f, h * 0.45f),
            size = Size(w, h * 0.12f)
        )

        val colorEdificio = Color(0xFF795548)
        drawRect(color = colorEdificio, topLeft = Offset(w * 0.1f, h * 0.12f), size = Size(w * 0.28f, h * 0.24f))
        drawRect(color = colorEdificio, topLeft = Offset(w * 0.62f, h * 0.12f), size = Size(w * 0.28f, h * 0.24f))
        drawRect(color = colorEdificio, topLeft = Offset(w * 0.1f, h * 0.65f), size = Size(w * 0.28f, h * 0.24f))
        drawRect(color = colorEdificio, topLeft = Offset(w * 0.62f, h * 0.65f), size = Size(w * 0.28f, h * 0.24f))

        val pinOffset = Offset(w * pinX, h * pinY)
        drawCircle(color = Color.White, radius = 24f, center = pinOffset)
        drawCircle(color = Color.Red, radius = 17f, center = pinOffset)
    }
}