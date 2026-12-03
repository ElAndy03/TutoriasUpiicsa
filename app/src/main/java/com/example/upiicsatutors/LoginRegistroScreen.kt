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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GuindaIPN = Color(0xFF6C1D45)
val AzulOscuro = Color(0xFF0F243E)

@Composable
fun LoginRegistroScreen(
    cargando: Boolean = false,
    errorExterno: String = "",
    onLogin: (boleta: String, password: String) -> Unit = { _, _ -> },
    onRegistro: (usuario: UsuarioPerfil, password: String) -> Unit = { _, _ -> },
    onLimpiarError: () -> Unit = {}
) {
    var modoRegistro by remember { mutableStateOf(false) }

    var boleta by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var carrera by remember { mutableStateOf(CatalogoUpiicsa.carrerasOficiales.first()) }
    var expandirCarreras by remember { mutableStateOf(false) }
    var semestre by remember { mutableStateOf("") }
    var promedio by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var quiereSerTutor by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(GuindaIPN)
                .padding(vertical = 24.dp, horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SMEI - UPIICSA",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (modoRegistro) "Registro de Estudiante" else "Iniciar Sesión",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 15.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = boleta,
                onValueChange = { boleta = it },
                label = { Text("Número de Boleta") },
                placeholder = { Text("Ej. 2024601713") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (modoRegistro) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre Completo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo Institucional") },
                    placeholder = { Text("usuario@alumno.ipn.mx") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono / WhatsApp") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Carrera (UPIICSA)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulOscuro,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandirCarreras = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = carrera, fontSize = 14.sp, color = Color.Black)
                            Text(text = "▼", fontSize = 12.sp, color = GuindaIPN)
                        }
                    }
                    DropdownMenu(
                        expanded = expandirCarreras,
                        onDismissRequest = { expandirCarreras = false }
                    ) {
                        CatalogoUpiicsa.carrerasOficiales.forEach { opcionCarrera ->
                            DropdownMenuItem(
                                text = { Text(text = opcionCarrera, fontSize = 14.sp) },
                                onClick = {
                                    carrera = opcionCarrera
                                    expandirCarreras = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = semestre,
                        onValueChange = { semestre = it },
                        label = { Text("Semestre (1-12)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = promedio,
                        onValueChange = { promedio = it },
                        label = { Text("Promedio") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña (mín. 6 caracteres)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (modoRegistro) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = quiereSerTutor,
                        onCheckedChange = { quiereSerTutor = it },
                        colors = CheckboxDefaults.colors(checkedColor = GuindaIPN)
                    )
                    Text(
                        text = "Quiero registrarme también como Tutor",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            val errorMostrar = mensajeError.ifBlank { errorExterno }
            if (errorMostrar.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMostrar, color = Color.Red, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                enabled = !cargando,
                onClick = {
                    onLimpiarError()
                    if (boleta.isBlank() || password.isBlank()) {
                        mensajeError = "Ingresa tu boleta y contraseña"
                    } else if (password.length < 6) {
                        mensajeError = "La contraseña debe tener al menos 6 caracteres"
                    } else if (modoRegistro && nombre.isBlank()) {
                        mensajeError = "Ingresa tu nombre completo"
                    } else {
                        mensajeError = ""
                        if (modoRegistro) {
                            val usuario = UsuarioPerfil(
                                boleta = boleta.trim(),
                                nombre = nombre.trim(),
                                correo = if (correo.isBlank()) "${boleta.trim()}@alumno.ipn.mx" else correo.trim(),
                                telefono = if (telefono.isBlank()) "No registrado" else telefono.trim(),
                                carrera = carrera,
                                semestre = if (semestre.isBlank()) "5" else semestre.trim(),
                                promedio = if (promedio.isBlank()) "9.0" else promedio.trim(),
                                esTutor = quiereSerTutor
                            )
                            onRegistro(usuario, password)
                        } else {
                            onLogin(boleta.trim(), password)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
            ) {
                Text(
                    text = when {
                        cargando -> "Conectando..."
                        modoRegistro -> "Registrarme"
                        else -> "Entrar"
                    },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    modoRegistro = !modoRegistro
                    mensajeError = ""
                    onLimpiarError()
                }
            ) {
                Text(
                    text = if (modoRegistro) "¿Ya tienes cuenta? Inicia sesión aquí" else "¿No tienes cuenta? Regístrate aquí",
                    color = GuindaIPN,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}