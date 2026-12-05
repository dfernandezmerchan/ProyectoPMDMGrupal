package com.example.proyectopmdmgrupal

import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class Notificaciones : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notificaciones)

        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        val contenedor = findViewById<LinearLayout>(R.id.contenedorNotificaciones)
        val cardPrueba = findViewById<CardView>(R.id.cardNotificacionPrueba)
        val btnEliminar = findViewById<ImageButton>(R.id.btnEliminarNotificacion)

        // Volver atrás al pulsar la flecha
        btnVolver.setOnClickListener {
            finish()
        }

        // boton x para eliminar la notificacion
        btnEliminar.setOnClickListener {
            contenedor.removeView(cardPrueba)
        }
    }
}

// despues se anadira la funcionalidad de generar nuevas notificaciones a partir de si estas o no
// inscrito en un evento o si se edita uno o te aceptan uno....