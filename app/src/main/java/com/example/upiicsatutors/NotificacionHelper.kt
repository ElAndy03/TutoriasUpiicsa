package com.example.upiicsatutors

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificacionHelper {

    private const val CHANNEL_ID = "canal_nuevos_tutores"
    private const val CHANNEL_NAME = "Nuevos Tutores Registrados"
    private const val NOTIFICATION_ID = 1001
    private const val PREFS_NAME = "notificaciones_tutores_prefs"
    private const val KEY_ACUMULADOS = "tutores_pendientes"

    private var appContext: Context? = null

    private val _tutoresNuevosFlow = MutableStateFlow<List<String>>(emptyList())
    val tutoresNuevosFlow: StateFlow<List<String>> = _tutoresNuevosFlow.asStateFlow()

    fun inicializar(context: Context) {
        appContext = context.applicationContext
        crearCanal(context.applicationContext)
        cargarDesdePrefs(context.applicationContext)
    }

    private fun cargarDesdePrefs(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val guardados = prefs.getStringSet(KEY_ACUMULADOS, emptySet())?.toList() ?: emptyList()
        _tutoresNuevosFlow.value = guardados
    }

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Agrupa los registros de nuevos tutores sin generar spam"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun notificarNuevoTutor(nombreTutor: String, carrera: String) {
        val context = appContext ?: return
        crearCanal(context)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val actuales = prefs.getStringSet(KEY_ACUMULADOS, emptySet())?.toMutableList() ?: mutableListOf()

        val lineaNueva = "$nombreTutor • $carrera"
        if (!actuales.contains(lineaNueva)) {
            actuales.add(lineaNueva)
        }

        prefs.edit().putStringSet(KEY_ACUMULADOS, actuales.toSet()).apply()
        _tutoresNuevosFlow.value = actuales.toList()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permiso != PackageManager.PERMISSION_GRANTED) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val total = actuales.size
        val titulo = if (total == 1) {
            "Nuevo tutor registrado"
        } else {
            "$total nuevos tutores registrados"
        }

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle(titulo)
            .setSummaryText("UPIICSA Tutors")

        actuales.forEach { registro ->
            inboxStyle.addLine(registro)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(actuales.last())
            .setStyle(inboxStyle)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setNumber(total)

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
    }

    fun limpiarNotificacionSistema(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    fun limpiarTodo(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_ACUMULADOS).apply()
        _tutoresNuevosFlow.value = emptyList()
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}