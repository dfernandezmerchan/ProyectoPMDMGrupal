package com.example.proyectopmdmgrupal

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class Permisos(private val activity: AppCompatActivity) {

    private val canalId = "canal_permisos"

    private val lanzadorPermisos = activity.registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        // Comprobamos si todos los permisos solicitados fueron aceptados (true)
        val todosConcedidos = resultados.values.all { it }

        if (todosConcedidos) {
            mostrarNotificacionPermisosAceptados()
        } else {
            Toast.makeText(activity, "Has denegado algún permiso", Toast.LENGTH_SHORT).show()
        }
    }

    fun verificarYSolicitar() {
        val permisosFaltantes = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13 (API 33) o superior: Notificaciones + Archivos multimedia
            val permisosModernos = listOf(
                Manifest.permission.POST_NOTIFICATIONS,
                Manifest.permission.READ_MEDIA_IMAGES
            )
            for (permiso in permisosModernos) {
                if (ContextCompat.checkSelfPermission(activity, permiso) != PackageManager.PERMISSION_GRANTED) {
                    permisosFaltantes.add(permiso)
                }
            }
        } else {
            // Android 12 o inferior: Lectura / Escritura de almacenamiento tradicional
            if (ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permisosFaltantes.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
                ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permisosFaltantes.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        if (permisosFaltantes.isNotEmpty()) {
            lanzadorPermisos.launch(permisosFaltantes.toTypedArray())
        } else {
            mostrarNotificacionPermisosAceptados()
        }
    }

    private fun mostrarNotificacionPermisosAceptados() {
        val notificationManager =
            activity.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                canalId,
                "Estado de Permisos",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(canal)
        }

        val notificacion = NotificationCompat.Builder(activity, canalId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Permisos aceptados")
            .setContentText("Todos los permisos de la aplicación ya están aceptados.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notificacion)
    }
}

//Insertar Permisos dentro de pagina inicio!

//gestorPermisos.verificarYSolicitar()
//Esto dentro de override fun()...

//private val gestorPermisos = Permisos(this)
//Y esto justo encima del metodo