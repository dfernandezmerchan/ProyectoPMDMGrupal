package com.example.proyectopmdmgrupal

import android.app.Activity
import android.content.Intent
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

// Objeto para configurar la cabecera en cualquier pantalla.
// Solo hay que llamar a Cabecera.configurar(this, "texto") después del setContentView.
object Cabecera {

    fun configurar(activity: Activity, texto: String) {
        // Pongo el texto que me pasan
        activity.findViewById<TextView>(R.id.tvSaludo).text = texto

        // Al pulsar el avatar de momento solo enseño un aviso.
        // Más adelante abrirá la pantalla de perfil.
        activity.findViewById<ImageView>(R.id.ivAvatar).setOnClickListener {
            if (activity !is Perfil) {
                val intent = Intent(activity, Perfil::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                activity.startActivity(intent)
            }
        }
    }
}