package com.example.proyectopmdmgrupal

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

// Objeto para configurar la cabecera en cualquier pantalla.
// Solo hay que llamar a Cabecera.configurar(this, "texto") después del setContentView.
object Cabecera {

    fun configurar(activity: Activity, texto: String) {
        val preferencias = activity.getSharedPreferences("perfil", Activity.MODE_PRIVATE)
        val nombre = preferencias.getString("nombre", "")

        if (nombre.isNullOrBlank()) {
            activity.findViewById<TextView>(R.id.tvSaludo).text = "Hola! USER"
        } else {
            activity.findViewById<TextView>(R.id.tvSaludo).text = "Hola! $nombre"
        }

        val imagenPerfil = activity.findViewById<ImageView>(R.id.ivAvatar)

        // Cargamos la foto guardada
        cargarFoto(activity, imagenPerfil)

        imagenPerfil.setOnClickListener {
            val intent = Intent(activity, Perfil::class.java)
            activity.startActivity(intent)
        }
    }

    fun cargarFoto(activity: Activity, imagen: ImageView) {
        val preferencias = activity.getSharedPreferences("perfil", Activity.MODE_PRIVATE)
        val foto = preferencias.getString("foto", null)

        if (foto != null) {
            imagen.setImageURI(Uri.parse(foto))
        } else {
            imagen.setImageResource(R.drawable.icono_persona)
        }
    }

    fun actualizarNombre(activity: Activity) {
        val preferencias = activity.getSharedPreferences("perfil", Activity.MODE_PRIVATE)
        val nombre = preferencias.getString("nombre", "")

        val texto = if (nombre.isNullOrBlank()) {
            "Hola! USER"
        } else {
            "Hola! $nombre"
        }

        activity.findViewById<TextView>(R.id.tvSaludo).text = texto
    }
}