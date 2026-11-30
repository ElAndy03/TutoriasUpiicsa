package com.example.upiicsatutors

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegistroTutorScreen(
    boleta: String,
    onGuardarTutor: (materiasSeleccionadas: List<String>, horarios: String) -> Unit,
    onVolver: () -> Unit
) {
    val listaMateriasDisponibles = listOf(
        "Cálculo",
        "Física",
        "Álgebra Lineal",
        "Perfiles",
        "Programación",
        "Bases de Datos",
        "Redes"
    )

    var materiasElegidas by remember { mutableStateOf(listOf<String>()) }
    var horarios by remember { mutableStateOf("") }
    var expandirLista by remember { mutableStateOf(true) }
    var mensajeError by remember { mutableStateOf("") }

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
                text = "Registro Tutor",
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
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Boleta registrada: $boleta",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulOscuro
                    )
                    Text(
                        text = "Correo institucional vinculado",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Horarios disponibles",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = horarios,
                onValueChange = { horarios = it },
                placeholder = { Text("Ej. Lunes y Miércoles 14:00 - 16:00") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Seleccionar materias a impartir",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandirLista = !expandirLista }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (materiasElegidas.isEmpty()) {
                                "Selecciona..."
                            } else {
                                "${materiasElegidas.size} materia(s) seleccionada(s)"
                            },
                            fontSize = 14.sp,
                            color = if (materiasElegidas.isEmpty()) Color.Gray else Color.Black
                        )
                        Text(
                            text = if (expandirLista) "▲" else "▼",
                            fontSize = 14.sp,
                            color = GuindaIPN
                        )
                    }

                    if (expandirLista) {
                        HorizontalDivider()
                        for (materia in listaMateriasDisponibles) {
                            val estaSeleccionada = materiasElegidas.contains(materia)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        materiasElegidas = if (estaSeleccionada) {
                                            materiasElegidas - materia
                                        } else {
                                            materiasElegidas + materia
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = estaSeleccionada,
                                    onCheckedChange = { checked ->
                                        materiasElegidas = if (checked) {
                                            materiasElegidas + materia
                                        } else {
                                            materiasElegidas - materia
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = GuindaIPN)
                                )
                                Text(text = materia, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }

            if (mensajeError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = mensajeError, color = Color.Red, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (materiasElegidas.isEmpty()) {
                        mensajeError = "Selecciona al menos una materia para impartir"
                    } else if (horarios.isBlank()) {
                        mensajeError = "Escribe tus horarios disponibles"
                    } else {
                        mensajeError = ""
                        onGuardarTutor(materiasElegidas, horarios)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
            ) {
                Text(
                    text = "Registrar",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}