package com.example.upiicsatutors

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MiPerfilScreen(
    usuario: UsuarioPerfil,
    onActualizarFoto: (ImageBitmap) -> Unit,
    onConfigurarTutor: () -> Unit,
    onCerrarSesion: () -> Unit,
    onIrInicio: () -> Unit,
    onIrAsesorias: () -> Unit
) {
    val context = LocalContext.current

    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val stream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(stream)
            stream?.close()
            if (bitmap != null) {
                onActualizarFoto(bitmap.asImageBitmap())
            }
        }
    }

    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            onActualizarFoto(bitmap.asImageBitmap())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(GuindaIPN)
                        .padding(top = 18.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = "Mi Perfil",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(92.dp)
                        .background(AzulOscuro, CircleShape)
                        .border(4.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (usuario.fotoPerfil != null) {
                        Image(
                            bitmap = usuario.fotoPerfil,
                            contentDescription = "Foto de perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = usuario.nombre.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { galeriaLauncher.launch("image/*") },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "🖼️ Galería", fontSize = 12.sp, color = AzulOscuro)
                    }
                    OutlinedButton(
                        onClick = { camaraLauncher.launch(null) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "📷 Cámara", fontSize = 12.sp, color = AzulOscuro)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = usuario.nombre,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = if (usuario.esTutor) "Rol: Alumno y Tutor" else "Rol: Alumno Asesorado",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GuindaIPN
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Boleta: ${usuario.boleta}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Carrera: ${usuario.carrera}", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Correo: ${usuario.correo}", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Teléfono: ${usuario.telefono}", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Semestre: ${usuario.semestre}°", fontSize = 14.sp)
                            Text(text = "Promedio: ${usuario.promedio}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (usuario.esTutor) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Materias que imparto:",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulOscuro
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (usuario.materias.isEmpty()) "Sin materias registradas" else usuario.materias.joinToString(", "),
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Mis Horarios:",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulOscuro
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = usuario.horarios.ifBlank { "No definidos" },
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onConfigurarTutor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulOscuro)
                ) {
                    Text(
                        text = if (usuario.esTutor) "Editar mis Materias de Tutor" else "Convertirme en Tutor",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onCerrarSesion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Cerrar Sesión",
                        color = GuindaIPN,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        BarraNavegacionInferior(
            pestanaActiva = "perfil",
            onIrInicio = onIrInicio,
            onIrAsesorias = onIrAsesorias,
            onIrPerfil = { }
        )
    }
}