package com.example.proyectopmdmgrupal

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificacionReceiver : BroadcastReceiver() {

    //ENTRADA de texto y datos
    override fun onReceive(context: Context, intent: Intent) {
        val idEvento = intent.getIntExtra("ID_EVENTO", System.currentTimeMillis().toInt())
        val titulo = intent.getStringExtra("TITULO") ?: "Evento próximo"
        val fecha = intent.getStringExtra("FECHA") ?: ""
        val horario = intent.getStringExtra("HORARIO") ?: ""
        val lugar = intent.getStringExtra("LUGAR") ?: ""

        val canalId = "canal_recordatorios_eventos"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                canalId,
                "Recordatorios de Eventos",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(canal)
        }

        //DISEÑO de notificacion
        val notificacion = NotificationCompat.Builder(context, canalId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("📅 ¡En 2 días: $titulo!")
            .setContentText("El $fecha ($horario) en $lugar")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(idEvento, notificacion)
    }
}